package com.example.r34browser

import com.google.gson.annotations.SerializedName

// Модель для нового легкого JSON-ответа
data class AutocompleteTag(
    @SerializedName("value") val value: String,
    @SerializedName("label") val label: String
)

// Наша локальная модель (цифры количества тут нет, так что ставим 0)
data class TagSuggestion(
    val name: String,
    val count: Int = 0
)