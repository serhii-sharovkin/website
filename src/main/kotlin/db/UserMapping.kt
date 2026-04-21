package com.sharovkin.db

import com.sharovkin.models.Role
import com.sharovkin.models.User
import org.jetbrains.exposed.dao.IntEntity
import org.jetbrains.exposed.dao.IntEntityClass
import org.jetbrains.exposed.dao.id.EntityID
import org.jetbrains.exposed.dao.id.IntIdTable

object UserTable : IntIdTable("user_table") {
    val username = varchar("username", 50)
    val password = varchar("password", 60)
    val name = varchar("name", 50)
    val role = varchar("role", 50)
    val approved = bool("approved")
    val banned = bool("banned")
}

class UserEntity(id: EntityID<Int>) : IntEntity(id) {
    companion object : IntEntityClass<UserEntity>(UserTable)
    var username by UserTable.username
    var password by UserTable.password
    var name by UserTable.name
    var role by UserTable.role
    var approved by UserTable.approved
    var banned by UserTable.banned
}

fun userEntityToModel(entity: UserEntity) = User(
    entity.id.value,
    entity.username,
    entity.password,
    entity.name,
    Role.valueOf(entity.role),
    entity.approved,
    entity.banned
)
