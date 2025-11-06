package com.cici.intagram.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.cici.intagram.R
import com.cici.intagram.model.Post

class PostViewModel : ViewModel() {

    private val _posts = MutableLiveData<MutableList<Post>>()
    val posts: LiveData<MutableList<Post>> = _posts

    private val _editingPost = MutableLiveData<Post?>()
    val editingPost: LiveData<Post?> = _editingPost

    init {
        loadSamplePosts()
    }

    private fun loadSamplePosts() {
        val samplePosts = mutableListOf(
            Post(
                username = "intan_dwi",
                avatarResId = R.drawable.story1,
                postImageResId = R.drawable.post_pantai,
                caption = "Liburan ke pantai 🌊"
            ),
            Post(
                username = "minda_04",
                avatarResId = R.drawable.story2,
                postImageResId = R.drawable.post_senang,
                caption = "Hari yang menyenangkan! ☀️"
            ),
            Post(
                username = "rubi_comm",
                avatarResId = R.drawable.story3,
                postImageResId = R.drawable.post_edukasi,
                caption = "Edukasi anak SD 💚"
            )
        )
        _posts.value = samplePosts
    }

    fun addPost(username: String, caption: String, imageResId: Int?) {
        val newPost = Post(
            username = username,
            avatarResId = R.drawable.story1, // default avatar
            postImageResId = imageResId ?: R.drawable.post_pantai,
            caption = caption
        )

        val currentList = _posts.value ?: mutableListOf()
        currentList.add(0, newPost)
        _posts.value = currentList
    }

    fun startEditing(post: Post) {
        _editingPost.value = post
    }

    fun updatePost(updatedPost: Post) {
        val currentList = _posts.value ?: return
        val index = currentList.indexOfFirst { it.id == updatedPost.id }
        if (index != -1) {
            currentList[index] = updatedPost
            _posts.value = currentList
        }
    }

    fun deletePost(postToDelete: Post) {
        val currentList = _posts.value ?: return
        currentList.removeAll { it.id == postToDelete.id }
        _posts.value = currentList
    }
}
