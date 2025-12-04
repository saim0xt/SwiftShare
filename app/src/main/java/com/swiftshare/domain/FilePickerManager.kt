package com.swiftshare.domain

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import android.webkit.MimeTypeMap
import java.io.File

data class FileInfo(
    val uri: Uri,
    val name: String,
    val size: Long,
    val mimeType: String?,
    val extension: String?
)

class FilePickerManager(private val context: Context) {
    
    /**
     * Get file information from URI
     */
    fun getFileInfo(uri: Uri): FileInfo? {
        return try {
            val cursor = context.contentResolver.query(uri, null, null, null, null)
            cursor?.use {
                if (it.moveToFirst()) {
                    val nameIndex = it.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    val sizeIndex = it.getColumnIndex(OpenableColumns.SIZE)
                    
                    val name = if (nameIndex != -1) it.getString(nameIndex) else "unknown"
                    val size = if (sizeIndex != -1) it.getLong(sizeIndex) else 0L
                    
                    val mimeType = context.contentResolver.getType(uri)
                    val extension = getFileExtension(name)
                    
                    FileInfo(uri, name, size, mimeType, extension)
                } else {
                    null
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
    
    /**
     * Get multiple file infos from URI list
     */
    fun getFilesInfo(uris: List<Uri>): List<FileInfo> {
        return uris.mapNotNull { getFileInfo(it) }
    }
    
    /**
     * Copy file from URI to cache directory
     */
    fun copyFileToCache(uri: Uri, fileName: String): File? {
        return try {
            val cacheFile = File(context.cacheDir, fileName)
            context.contentResolver.openInputStream(uri)?.use { input ->
                cacheFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
            cacheFile
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
    
    /**
     * Format file size to human-readable format
     */
    fun formatFileSize(bytes: Long): String {
        val kb = 1024.0
        val mb = kb * 1024
        val gb = mb * 1024
        
        return when {
            bytes >= gb -> String.format("%.2f GB", bytes / gb)
            bytes >= mb -> String.format("%.2f MB", bytes / mb)
            bytes >= kb -> String.format("%.2f KB", bytes / kb)
            else -> "$bytes B"
        }
    }
    
    /**
     * Get file extension from filename
     */
    private fun getFileExtension(fileName: String): String? {
        val lastDot = fileName.lastIndexOf('.')
        return if (lastDot != -1 && lastDot < fileName.length - 1) {
            fileName.substring(lastDot + 1).toLowerCase()
        } else {
            null
        }
    }
    
    /**
     * Get MIME type from extension
     */
    fun getMimeType(extension: String?): String {
        return extension?.let { 
            MimeTypeMap.getSingleton().getMimeTypeFromExtension(it) 
        } ?: "application/octet-stream"
    }
    
    /**
     * Check if file is an image
     */
    fun isImageFile(mimeType: String?): Boolean {
        return mimeType?.startsWith("image/") == true
    }
    
    /**
     * Check if file is a video
     */
    fun isVideoFile(mimeType: String?): Boolean {
        return mimeType?.startsWith("video/") == true
    }
    
    /**
     * Check if file is audio
     */
    fun isAudioFile(mimeType: String?): Boolean {
        return mimeType?.startsWith("audio/") == true
    }
}
