package com.example.r34browser

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide

class PostAdapter(private val onClick: (Post) -> Unit) : RecyclerView.Adapter<PostAdapter.PostViewHolder>() {
    private var posts = mutableListOf<Post>()

    fun submitList(newPosts: List<Post>) {
        posts = newPosts.toMutableList()
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PostViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_post, parent, false)
        return PostViewHolder(view)
    }

    override fun onBindViewHolder(holder: PostViewHolder, position: Int) {
        val post = posts[position]
        holder.scoreText.text = "★ ${post.score}"

        val urlToLoad = if (post.sampleUrl.isNotEmpty()) post.sampleUrl else post.fileUrl

        Glide.with(holder.itemView.context)
            .load(urlToLoad)
            .placeholder(android.R.drawable.progress_horizontal)
            .into(holder.imageView)

        holder.itemView.setOnClickListener { onClick(post) }
    }

    override fun getItemCount() = posts.size

    class PostViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val imageView: ImageView = view.findViewById(R.id.postImage)
        val scoreText: TextView = view.findViewById(R.id.postScore)
    }
}