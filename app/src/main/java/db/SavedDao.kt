package db

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import models.SavedNews

@Dao
interface SavedDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(saved: SavedNews)

    @Query("SELECT * FROM saved_news WHERE userId = :userId ORDER BY time DESC")
    fun getSavedByUserId(userId: Int): LiveData<List<SavedNews>>

    // ✅ Delete all saved items for a user
    @Query("DELETE FROM saved_news WHERE userId = :userId")
    suspend fun deleteByUserId(userId: Int)

    // ✅ Delete a single saved item
    @Query("DELETE FROM saved_news WHERE id = :savedId")
    suspend fun deleteById(savedId: Int)
}
