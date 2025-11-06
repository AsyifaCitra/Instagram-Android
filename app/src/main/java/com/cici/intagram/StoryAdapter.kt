package com.cici.intagram.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.cici.intagram.R
import com.cici.intagram.model.Story

class StoryAdapter(private val stories: List<Story>) :
    RecyclerView.Adapter<StoryAdapter.StoryViewHolder>() {

    class StoryViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val storyImage: ImageView = itemView.findViewById(R.id.img_story)
        val storyUsername: TextView = itemView.findViewById(R.id.tv_story_username)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): StoryViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_story, parent, false)
        return StoryViewHolder(view)
    }

    override fun onBindViewHolder(holder: StoryViewHolder, position: Int) {
        val story = stories[position]

        holder.storyUsername.text = story.username

        // Menampilkan gambar dari drawable lokal
        Glide.with(holder.itemView.context)
            .load(story.imageResId)
            .circleCrop()
            .placeholder(R.drawable.default_avatar)
            .into(holder.storyImage)
    }

    override fun getItemCount() = stories.size
}
