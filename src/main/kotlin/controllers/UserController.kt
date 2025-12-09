package com.sharovkin.controllers

import com.sharovkin.db.suspendTransaction
import com.sharovkin.db.UserEntity
import com.sharovkin.db.userEntityToModel
import com.sharovkin.db.UserTable
import com.sharovkin.models.User
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.deleteWhere
import org.mindrot.jbcrypt.BCrypt

class UserController {
    suspend fun createUser(user: User): Unit = suspendTransaction {
        UserEntity.new {
            username = user.username
            password = BCrypt.hashpw(user.password, BCrypt.gensalt())
            name = user.name
            role = user.role.toString()
            approved = user.approved
        }
    }

    suspend fun deleteUser(username: String): Boolean = suspendTransaction {
        val rowsDeleted = UserTable.deleteWhere { UserTable.username eq username }
        rowsDeleted == 1
    }

    suspend fun findUnapprovedUsers(): List<User> = suspendTransaction {
        UserEntity
            .find { UserTable.approved eq false }
            .map(::userEntityToModel)
    }

    suspend fun findUserByCredentials(username: String, password: String): User? = suspendTransaction {
        val users = UserEntity
            .all()
            .map(::userEntityToModel)
        users.find { it.username == username && BCrypt.checkpw(password, it.password) }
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

    /*override suspend fun allTasks(): List<Task> = suspendTransaction {
        TaskDAO.all().map(::daoToModel)
    }

    override suspend fun tasksByPriority(priority: Priority): List<Task> = suspendTransaction {
        TaskDAO
            .find { (TaskTable.priority eq priority.toString()) }
            .map(::daoToModel)
    }

    override suspend fun taskByName(name: String): Task? = suspendTransaction {
        TaskDAO
            .find { (TaskTable.name eq name) }
            .limit(1)
            .map(::daoToModel)
            .firstOrNull()
    }

    override suspend fun addTask(task: Task): Unit = suspendTransaction {
        TaskDAO.new {
            name = task.name
            description = task.description
            priority = task.priority.toString()
        }
    }

    override suspend fun removeTask(name: String): Boolean = suspendTransaction {
        val rowsDeleted = TaskTable.deleteWhere {
            TaskTable.name eq name
        }
        rowsDeleted == 1
    }*/
}
