package com.cici.intagram.model

data class Post(
    val id: Int = (0..1000000).random(),
    val username: String,
    val caption: String,
    val avatarResId: Int,
    val postImageResId: Int,
)