package com.example.r34browser

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.inputmethod.EditorInfo
import android.widget.AutoCompleteTextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class MainActivity : AppCompatActivity() {
    private val TAG = "R34_DEBUG"
    private val myUserId = "6030883"
    private val myApiKey = "002aad279efffa9497a0c61c502d92aca0a3de9e90b46de5aea223392384e4f591d604e8e95a13c6f51d78ba87643a2124e8cda079e6b08cb1b6e8f8b9ab346d"

    private lateinit var api: R34Api
    private lateinit var postAdapter: PostAdapter
    private val activeTags = mutableListOf<String>()
    private val allPosts = mutableListOf<Post>()
    private var currentPage = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(TAG, "MainActivity: onCreate started")
        try {
            setContentView(R.layout.activity_main)
            setupRetrofit()

            val searchField = findViewById<AutoCompleteTextView>(R.id.searchField)
            val tagsGroup = findViewById<ChipGroup>(R.id.selectedTagsGroup)
            val rv = findViewById<RecyclerView>(R.id.postsRecyclerView)

            postAdapter = PostAdapter { post ->
                Log.d(TAG, "MainActivity: Post clicked, ID: ${post.id}")
                val intent = Intent(this, DetailActivity::class.java).apply {
                    putExtra("file_url", post.fileUrl)
                    putExtra("tags", post.tags)
                }
                startActivity(intent)
            }

            rv.layoutManager = LinearLayoutManager(this)
            rv.adapter = postAdapter

            searchField.setOnEditorActionListener { _, actionId, _ ->
                if (actionId == EditorInfo.IME_ACTION_DONE || actionId == EditorInfo.IME_ACTION_UNSPECIFIED) {
                    val tag = searchField.text.toString().trim()
                    Log.d(TAG, "MainActivity: New tag entered: $tag")
                    if (tag.isNotEmpty() && !activeTags.contains(tag)) {
                        addTagToSearch(tag, tagsGroup)
                        searchField.setText("")
                    }
                    true
                } else false
            }
            Log.d(TAG, "MainActivity: UI initialized successfully")
        } catch (e: Exception) {
            Log.e(TAG, "MainActivity CRASH in onCreate: ${e.message}")
            e.printStackTrace()
        }
    }

    private fun addTagToSearch(tag: String, group: ChipGroup) {
        activeTags.add(tag)
        try {
            val chip = Chip(this).apply {
                text = tag
                isCloseIconVisible = true
                setTextColor(android.graphics.Color.WHITE)
                setCloseIconTintResource(android.R.color.white)
                setChipBackgroundColorResource(android.R.color.darker_gray)
                setOnCloseIconClickListener {
                    activeTags.remove(tag)
                    group.removeView(this)
                    startNewSearch()
                }
            }
            group.addView(chip)
            startNewSearch()
        } catch (e: Exception) {
            Log.e(TAG, "MainActivity: Error adding chip: ${e.message}")
        }
    }

    private fun startNewSearch() {
        Log.d(TAG, "MainActivity: Starting new search with tags: $activeTags")
        allPosts.clear()
        currentPage = 0
        performSearch()
    }

    private fun performSearch() {
        val query = activeTags.joinToString(" ") + " sort:score:desc"
        lifecycleScope.launch {
            try {
                Log.d(TAG, "MainActivity: API Request: tags=$query, page=$currentPage")
                val posts = withContext(Dispatchers.IO) {
                    api.getPosts(tags = query, pid = currentPage, apiKey = myApiKey, userId = myUserId)
                }
                Log.d(TAG, "MainActivity: API Response: ${posts.size} posts found")
                allPosts.addAll(posts)
                postAdapter.submitList(allPosts.toList())
            } catch (e: Exception) {
                Log.e(TAG, "MainActivity: API Error: ${e.message}")
            }
        }
    }

    private fun setupRetrofit() {
        api = Retrofit.Builder().baseUrl("https://api.rule34.xxx/")
            .addConverterFactory(GsonConverterFactory.create())
            .build().create(R34Api::class.java)
    }
}