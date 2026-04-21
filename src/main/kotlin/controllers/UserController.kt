package com.sharovkin.controllers

import com.sharovkin.db.suspendTransaction
import com.sharovkin.db.UserEntity
import com.sharovkin.db.userEntityToModel
import com.sharovkin.db.UserTable
import com.sharovkin.models.User
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.and
import org.jetbrains.exposed.sql.deleteWhere
import org.jetbrains.exposed.sql.update
import org.mindrot.jbcrypt.BCrypt

class UserController {
    suspend fun approveUser(id: Int?): Boolean = suspendTransaction {
        val rowsUpdated = UserTable.update({ UserTable.id eq id }) {
            it[approved] = true
        }
        rowsUpdated == 1
    }

    suspend fun banUser(id: Int?): Boolean = suspendTransaction {
        val rowsUpdated = UserTable.update({ UserTable.id eq id }) {
            it[banned] = true
        }
        rowsUpdated == 1
    }

    suspend fun createUser(user: User): Unit = suspendTransaction {
        UserEntity.new {
            username = user.username
            password = BCrypt.hashpw(user.password, BCrypt.gensalt())
            name = user.name
            role = user.role.toString()
            approved = user.approved
            banned = user.banned
        }
    }

    suspend fun deleteUser(id: Int?): Boolean = suspendTransaction {
        val rowsDeleted = UserTable.deleteWhere { UserTable.id eq id }
        rowsDeleted == 1
    }

    suspend fun findUnapprovedUsers(): List<User> = suspendTransaction {
        UserEntity
            .find { (UserTable.approved eq false) and (UserTable.banned eq false) }
            .map(::userEntityToModel)
    }

    suspend fun findUserByCredentials(username: String, password: String): User? = suspendTransaction {
        val users = UserEntity
            .all()
            .map(::userEntityToModel)
        users.find { it.username == username && BCrypt.checkpw(password, it.password) && !it.banned }
    }

    suspend fun findUserByUsername(username: String): User? = suspendTransaction {
        UserEntity
            .find { UserTable.username eq username }
            .limit(1)
            .map(::userEntityToModel)
            .firstOrNull()
    }

    suspend fun isUserApproved(username: String): Boolean? {
        return findUserByUsername(username)?.approved
    }
}
