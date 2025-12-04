package com.swiftshare.domain

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import java.io.*
import java.net.InetSocketAddress
import java.net.ServerSocket
import java.net.Socket
import javax.crypto.SecretKey

sealed class TransferState {
    object Idle : TransferState()
    object Connecting : TransferState()
    data class Transferring(val progress: Float, val speed: Double) : TransferState()
    data class Success(val fileName: String, val fileSize: Long) : TransferState()
    data class Error(val message: String) : TransferState()
}

data class TransferMetadata(
    val fileName: String,
    val fileSize: Long,
    val mimeType: String,
    val iv: ByteArray
)

class TransferManager(
    private val encryptionManager: EncryptionManager
) {
    companion object {
        private const val SOCKET_PORT = 8988
        private const val BUFFER_SIZE = 8192
        private const val SOCKET_TIMEOUT = 30000 // 30 seconds
    }
    
    /**
     * Send file to receiver (as client)
     */
    fun sendFile(
        hostAddress: String,
        file: File,
        secretKey: SecretKey
    ): Flow<TransferState> = flow {
        emit(TransferState.Connecting)
        
        try {
            // Encrypt the file first
            val encryptedFile = File(file.parent, "${file.name}.encrypted")
            val iv = encryptionManager.encryptFile(file, encryptedFile, secretKey)
            
            val socket = Socket()
            socket.connect(InetSocketAddress(hostAddress, SOCKET_PORT), SOCKET_TIMEOUT)
            socket.soTimeout = SOCKET_TIMEOUT
            
            val outputStream = DataOutputStream(socket.getOutputStream())
            val inputStream = DataInputStream(socket.getInputStream())
            
            // Send metadata
            val metadata = TransferMetadata(
                fileName = file.name,
                fileSize = encryptedFile.length(),
                mimeType = "application/octet-stream",
                iv = iv
            )
            
            outputStream.writeUTF(metadata.fileName)
            outputStream.writeLong(metadata.fileSize)
            outputStream.writeUTF(metadata.mimeType)
            outputStream.writeInt(metadata.iv.size)
            outputStream.write(metadata.iv)
            outputStream.flush()
            
            // Send encrypted file
            val fileInputStream = FileInputStream(encryptedFile)
            val buffer = ByteArray(BUFFER_SIZE)
            var totalSent = 0L
            val startTime = System.currentTimeMillis()
            
            var bytesRead: Int
            while (fileInputStream.read(buffer).also { bytesRead = it } != -1) {
                outputStream.write(buffer, 0, bytesRead)
                totalSent += bytesRead
                
                val progress = totalSent.toFloat() / metadata.fileSize
                val elapsedSeconds = (System.currentTimeMillis() - startTime) / 1000.0
                val speed = if (elapsedSeconds > 0) {
                    (totalSent / (1024.0 * 1024.0)) / elapsedSeconds
                } else {
                    0.0
                }
                
                emit(TransferState.Transferring(progress, speed))
            }
            
            outputStream.flush()
            fileInputStream.close()
            
            // Wait for acknowledgment
            val ack = inputStream.readBoolean()
            
            socket.close()
            encryptedFile.delete()
            
            if (ack) {
                emit(TransferState.Success(file.name, file.length()))
            } else {
                emit(TransferState.Error("Transfer not acknowledged"))
            }
            
        } catch (e: Exception) {
            emit(TransferState.Error(e.message ?: "Unknown error"))
        }
    }.flowOn(Dispatchers.IO)
    
    /**
     * Receive file (as server)
     */
    fun receiveFile(
        outputDirectory: File,
        secretKey: SecretKey
    ): Flow<TransferState> = flow {
        emit(TransferState.Connecting)
        
        try {
            val serverSocket = ServerSocket(SOCKET_PORT)
            serverSocket.soTimeout = SOCKET_TIMEOUT
            
            val socket = serverSocket.accept()
            socket.soTimeout = SOCKET_TIMEOUT
            
            val inputStream = DataInputStream(socket.getInputStream())
            val outputStream = DataOutputStream(socket.getOutputStream())
            
            // Receive metadata
            val fileName = inputStream.readUTF()
            val fileSize = inputStream.readLong()
            val mimeType = inputStream.readUTF()
            val ivSize = inputStream.readInt()
            val iv = ByteArray(ivSize)
            inputStream.readFully(iv)
            
            // Receive encrypted file
            val encryptedFile = File(outputDirectory, "$fileName.encrypted")
            val fileOutputStream = FileOutputStream(encryptedFile)
            
            val buffer = ByteArray(BUFFER_SIZE)
            var totalReceived = 0L
            val startTime = System.currentTimeMillis()
            
            var bytesRead: Int
            while (totalReceived < fileSize) {
                bytesRead = inputStream.read(
                    buffer,
                    0,
                    minOf(BUFFER_SIZE.toLong(), fileSize - totalReceived).toInt()
                )
                if (bytesRead == -1) break
                
                fileOutputStream.write(buffer, 0, bytesRead)
                totalReceived += bytesRead
                
                val progress = totalReceived.toFloat() / fileSize
                val elapsedSeconds = (System.currentTimeMillis() - startTime) / 1000.0
                val speed = if (elapsedSeconds > 0) {
                    (totalReceived / (1024.0 * 1024.0)) / elapsedSeconds
                } else {
                    0.0
                }
                
                emit(TransferState.Transferring(progress, speed))
            }
            
            fileOutputStream.flush()
            fileOutputStream.close()
            
            // Decrypt the file
            val decryptedFile = File(outputDirectory, fileName)
            encryptionManager.decryptFile(encryptedFile, decryptedFile, secretKey, iv)
            encryptedFile.delete()
            
            // Send acknowledgment
            outputStream.writeBoolean(true)
            outputStream.flush()
            
            socket.close()
            serverSocket.close()
            
            emit(TransferState.Success(fileName, fileSize))
            
        } catch (e: Exception) {
            emit(TransferState.Error(e.message ?: "Unknown error"))
        }
    }.flowOn(Dispatchers.IO)
    
    /**
     * Calculate estimated time remaining
     */
    fun getEstimatedTimeRemaining(
        bytesTransferred: Long,
        totalBytes: Long,
        speedMBps: Double
    ): String {
        val remainingBytes = totalBytes - bytesTransferred
        val remainingMB = remainingBytes / (1024.0 * 1024.0)
        
        return if (speedMBps > 0) {
            val seconds = (remainingMB / speedMBps).toInt()
            when {
                seconds < 60 -> "$seconds seconds"
                seconds < 3600 -> "${seconds / 60} minutes"
                else -> "${seconds / 3600} hours"
            }
        } else {
            "Calculating..."
        }
    }
}
