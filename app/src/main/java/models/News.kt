package models

data class News(
    val _id: String,
    val title: String,
    val description: String,
    val url: String,
    val image: String,
    val publishedAt: String,
    val language: String,
    val createdAt: String?,
    val source: String
)

