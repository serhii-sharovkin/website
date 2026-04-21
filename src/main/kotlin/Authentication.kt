package com.sharovkin

import com.sharovkin.controllers.UserController
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.response.*
import io.ktor.server.sessions.*
import kotlinx.serialization.*

@Serializable
data class UserSession(val name: String)

fun Application.configureAuthentication() {
    val userController = UserController()
    install(Authentication) {
        form("auth-form") {
            userParamName = "username"
            passwordParamName = "password"
            validate { credentials ->
                if (userController.findUserByCredentials(credentials.name, credentials.password) != null) {
                    UserIdPrincipal(credentials.name)
                } else {
                    null
                }
            }
            challenge {
                call.respondRedirect("/login")
            }
        }
        session<UserSession>("auth-session") {
            validate { session ->
                if (userController.findUserByUsername(session.name) != null) { // change
                    session
                } else {
                    null
                }
            }
            challenge {
                call.respondRedirect("/login")
            }
        }
    }
    install(Sessions) {
        cookie<UserSession>("user_session", SessionStorageMemory()) {
            cookie.path = "/"
            cookie.maxAgeInSeconds = 60 * 60
        }
    }
}
