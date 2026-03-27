package com.example.r34browser

import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.Query

interface R34Api {
    @Headers("User-Agent: Mozilla/5.0 (Windows NT 10.0; Win64; x64) Chrome/122.0.0.0 Safari/537.36")
    @GET("index.php?page=dapi&s=post&q=index&json=1")
    suspend fun getPosts(
        @Query("tags") tags: String,
        @Query("pid") pid: Int, // Теперь имя совпадает с тем, что мы шлем
        @Query("limit") limit: Int = 40,
        @Query("api_key") apiKey: String,
        @Query("user_id") userId: String
    ): List<Post>
}