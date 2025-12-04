package com.swiftshare.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Delete
import kotlinx.coroutines.flow.Flow

@Dao
interface TransferHistoryDao {
    @Query("SELECT * FROM transfer_history ORDER BY timestamp DESC")
    fun getAllTransfers(): Flow<List<TransferHistory>>
    
    @Query("SELECT * FROM transfer_history WHERE id = :id")
    suspend fun getTransferById(id: Long): TransferHistory?
    
    @Insert
    suspend fun insertTransfer(transfer: TransferHistory): Long
    
    @Delete
    suspend fun deleteTransfer(transfer: TransferHistory)
    
    @Query("DELETE FROM transfer_history")
    suspend fun clearAll()
    
    @Query("SELECT * FROM transfer_history WHERE isSent = :isSent ORDER BY timestamp DESC")
    fun getTransfersByType(isSent: Boolean): Flow<List<TransferHistory>>
}
