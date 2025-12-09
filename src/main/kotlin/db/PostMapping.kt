package com.sharovkin.db

import com.sharovkin.models.Post
import org.jetbrains.exposed.dao.IntEntity
import org.jetbrains.exposed.dao.IntEntityClass
import org.jetbrains.exposed.dao.id.EntityID
import org.jetbrains.exposed.dao.id.IntIdTable
import org.jetbrains.exposed.sql.javatime.datetime

object PostTable : IntIdTable("post") {
    val author = reference("author_username", UserTable.username)
    val content = text("content")
    val createdAt = datetime("created_at")
    val updatedAt = datetime("updated_at").nullable()
}

class PostEntity(id: EntityID<Int>) : IntEntity(id) {
    companion object : IntEntityClass<PostEntity>(PostTable)
    var author by UserEntity referencedOn PostTable.author
    var content by PostTable.content
    var createdAt by PostTable.createdAt
    var updatedAt by PostTable.updatedAt
}

fun postEntityToModel(entity: PostEntity) = Post(
    entity.id.value,
    userEntityToModel(entity.author),
    entity.content,
    entity.createdAt,
    entity.updatedAt
)
