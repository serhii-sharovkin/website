package com.sharovkin.models

import kotlinx.serialization.Serializable

enum class Role {
    Reader, Author, Editor, Admin
}

@Serializable
data class User(
    val id: Int,
    val username: String,
    val password: String,
    val name: String,
    val role: Role,
    val approved: Boolean = false,
    val banned: Boolean = false
)
