package com.cici.intagram

import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.cici.intagram.adapter.PostAdapter
import com.cici.intagram.adapter.StoryAdapter
import com.cici.intagram.model.Story
import com.cici.intagram.ui.AddPostFragment
import com.cici.intagram.ui.EditPostFragment
import com.cici.intagram.viewmodel.PostViewModel
import com.google.android.material.floatingactionbutton.FloatingActionButton

class MainActivity : AppCompatActivity() {

    private lateinit var recyclerStories: RecyclerView
    private lateinit var recyclerPosts: RecyclerView
    private lateinit var fabAddPost: FloatingActionButton

    private val postViewModel: PostViewModel by viewModels()

    private lateinit var postAdapter: PostAdapter
    private lateinit var storyAdapter: StoryAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Hubungkan View dari XML
        recyclerStories = findViewById(R.id.recycler_view_stories)
        recyclerPosts = findViewById(R.id.recycler_view_posts)
        fabAddPost = findViewById(R.id.fab_add_post)

        // Setup RecyclerView
        setupStoryRecyclerView()
        setupPostRecyclerView()

        // Tombol tambah postingan
        fabAddPost.setOnClickListener {
            AddPostFragment().show(supportFragmentManager, "AddPostDialog")
        }
    }

    /** ---------------------------
     *  Bagian STORY (Horizontal)
     *  --------------------------- */
    private fun setupStoryRecyclerView() {
        val sampleStories = listOf(
            Story("intan_dwi", R.drawable.story1),
            Story("minda_04", R.drawable.story2),
            Story("rubi_comm", R.drawable.story3),
            Story("rizka", R.drawable.story4),
            Story("amelia", R.drawable.story5),
            Story("yorsyd", R.drawable.story6)
        )

        storyAdapter = StoryAdapter(sampleStories)
        recyclerStories.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        recyclerStories.adapter = storyAdapter
    }

    /** ---------------------------
     *  Bagian POST (Vertical)
     *  --------------------------- */
    private fun setupPostRecyclerView() {
        postAdapter = PostAdapter(
            posts = mutableListOf(),
            onEditClick = { post ->
                postViewModel.startEditing(post)
                EditPostFragment().show(supportFragmentManager, "EditPostDialog")
            },
            onDeleteClick = { post ->
                postViewModel.deletePost(post)
                Toast.makeText(this, "Hapus ${post.username}", Toast.LENGTH_SHORT).show()
            }
        )

        recyclerPosts.layoutManager = LinearLayoutManager(this)
        recyclerPosts.adapter = postAdapter

        postViewModel.posts.observe(this, Observer { posts ->
            posts?.let { postAdapter.updatePosts(it) }
        })
    }
}
