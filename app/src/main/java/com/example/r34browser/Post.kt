package com.example.r34browser

import com.google.gson.annotations.SerializedName

data class Post(
    @SerializedName("id") val id: Int,
    @SerializedName("preview_url") val previewUrl: String,
    @SerializedName("sample_url") val sampleUrl: String,
    @SerializedName("file_url") val fileUrl: String,
    @SerializedName("score") val score: Int,
    @SerializedName("tags") val tags: String
)