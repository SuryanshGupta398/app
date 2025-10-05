package network

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {
    private const val BASE_URL = "https://fastapi-app-jbug.onrender.com/" // Render URL

    val instance: ApiService by lazy {
        // 1️⃣ Create OkHttpClient with longer timeouts
        val okHttpClient = OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)  // connection timeout
            .readTimeout(30, TimeUnit.SECONDS)     // read timeout
            .writeTimeout(30, TimeUnit.SECONDS)    // write timeout
            .build()

        // 2️⃣ Build Retrofit with the custom client
        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)                  // use custom client here
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        // 3️⃣ Create ApiService
        retrofit.create(ApiService::class.java)
    }
}
