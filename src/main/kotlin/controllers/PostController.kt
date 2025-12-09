package com.sharovkin.controllers

import com.sharovkin.db.PostEntity
import com.sharovkin.db.postEntityToModel
import com.sharovkin.db.suspendTransaction
import com.sharovkin.models.Post

class PostController {
    suspend fun allPosts(): List<Post> = suspendTransaction {
        PostEntity
            .all()
            .map(::postEntityToModel)
    }
}
