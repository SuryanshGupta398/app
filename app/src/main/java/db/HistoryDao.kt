// db/HistoryDao.kt
package db

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import models.History

@Dao
interface HistoryDao {
    @Insert
    suspend fun insert(history: History)

    // Fetch only the logged-in user's history
    @Query("SELECT * FROM history WHERE userId = :userId ORDER BY time DESC")
    fun getHistoryByUserId(userId: Int): LiveData<List<History>>

    // Delete history for a specific user
    @Query("DELETE FROM history WHERE userId = :userId")
    suspend fun delete(userId: Int)

    // ✅ Delete a single history item
    @Query("DELETE FROM history WHERE id = :historyId")
    suspend fun deleteById(historyId: Int)
}
