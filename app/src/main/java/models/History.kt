package models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "history")
data class History(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: Int,
    val url: String,
    val title: String?,
    val time: Long
)
