package network


import models.NewsResponse
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.POST
import models.RegisterResponse
import models.User
import retrofit2.http.GET
import retrofit2.http.Query

interface ApiService {
    @POST("users/register")
    fun registerUser(@Body user: User): Call<RegisterResponse>

    @GET("news/")
    fun getNews(
        @Query("language") language: String = "en",
        @Query("limit") limit: Int = 20
    ): Call<NewsResponse>

    @GET("news/all")
    fun fetchAllNews(): Call<NewsResponse>
}
