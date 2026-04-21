package com.sharovkin

import com.sharovkin.controllers.UserController
import com.sharovkin.models.Role
import com.sharovkin.models.User
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.html.*
import io.ktor.server.http.content.staticResources
import io.ktor.server.request.receiveParameters
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.server.sessions.*
import kotlinx.html.*

fun Application.configureRouting() {
    val userController = UserController()
    routing {
        authenticate("auth-session", "auth-form") {
            post("/login") {
                var session = call.sessions.get<UserSession>()
                if (session == null) {
                    val username = call.principal<UserIdPrincipal>()?.name
                    if (username == null) {
                        call.respondRedirect("/login")
                    } else {
                        session = UserSession(username)
                        call.sessions.set(session)
                        redirectUser(call, userController.isUserApproved(session.name), login = true, home = true, waitingRoom = true)
                    }
                } else {
                    redirectUser(call, userController.isUserApproved(session.name), login = true, home = true, waitingRoom = true)
                }
            }
        }
        get("/") {
            val session = call.sessions.get<UserSession>()
            if (session == null) {
                call.respondRedirect("/login")
            } else {
                val user = userController.findUserByUsername(session.name)
                val approved = user?.approved
                if (approved == null || !approved) {
                    redirectUser(call, approved, login = true, home = false, waitingRoom = true)
                } else {
                    call.respondHtml {
                        body {
                            h1 {
                                text("Hello, ${user.name}! You are ${if (user.role == Role.Admin) "an administrator" else "approved"}.")
                            }
                            p {
                                button {
                                    type = ButtonType.button
                                    onClick = "window.location.href='/${if (user.role == Role.Admin) "unapproved-users" else "static/rick.gif"}'"
                                    +if (user.role == Role.Admin) "Unapproved users" else "Surprise"
                                }
                                +" "
                                button {
                                    type = ButtonType.button
                                    onClick = "window.location.href='/logout'"
                                    +"Log out"
                                }
                            }
                        }
                    }
                }
            }
        }
        get("/login") {
            val session = call.sessions.get<UserSession>()
            if (session == null) {
                call.respondHtml {
                    body {
                        form(
                            action = "/login",
                            encType = FormEncType.applicationXWwwFormUrlEncoded,
                            method = FormMethod.post
                        ) {
                            p {
                                +"Username: "
                                textInput(name = "username")
                            }
                            p {
                                +"Password: "
                                passwordInput(name = "password")
                            }
                            p {
                                submitInput() { value = "Log in" }
                                +" "
                                a {
                                    href = "/register"
                                    +"Register"
                                }
                            }
                        }
                    }
                }
            } else {
                redirectUser(call, userController.isUserApproved(session.name), login = true, home = true, waitingRoom = true)
            }
        }
        get("/logout") {
            if (call.sessions.get<UserSession>() == null) {
                call.respondRedirect("/login")
            } else {
                call.sessions.clear<UserSession>()
                call.respondRedirect("/login")
            }
        }
        get("/register") {
            val session = call.sessions.get<UserSession>()
            if (session == null) {
                call.respondHtml {
                    body {
                        form(
                            action = "/register",
                            encType = FormEncType.applicationXWwwFormUrlEncoded,
                            method = FormMethod.post
                        ) {
                            p {
                                +"Username: "
                                textInput(name = "username")
                            }
                            p {
                                +"Password: "
                                passwordInput(name = "password")
                            }
                            p {
                                +"Name: "
                                textInput(name = "name")
                            }
                            p {
                                +"Role: "
                                select {
                                    name = "role"
                                    for (role in Role.entries) {
                                        option {
                                            value = role.name
                                            +role.name
                                        }
                                    }
                                }
                            }
                            p {
                                submitInput() { value = "Register" }
                                +" "
                                a {
                                    href = "/login"
                                    +"Log in"
                                }
                            }
                        }
                    }
                }
            } else {
                redirectUser(call, userController.isUserApproved(session.name), login = true, home = true, waitingRoom = true)
            }
        }
        get("/unapproved-users") {
            val session = call.sessions.get<UserSession>()
            if (session == null) {
                call.respondRedirect("/login")
            } else {
                val user = userController.findUserByUsername(session.name)
                val approved = user?.approved
                if (approved == null || !approved || user.role != Role.Admin) {
                    redirectUser(call, approved, login = true, home = true, waitingRoom = true)
                } else {
                    val unapprovedUsers = userController.findUnapprovedUsers()
                    call.respondHtml {
                        head {
                            style {
                                unsafe {
                                    +"""
                                    table, td, th {
                                        border: 1px solid black;
                                        border-collapse: collapse;
                                    }
                                    td, th {
                                        padding: 10px;
                                    }
                                    """.trimIndent()
                                }
                            }
                        }
                        body {
                            p {
                                button {
                                    type = ButtonType.button
                                    onClick = "window.location.href='/'"
                                    +"Back"
                                }
                            }
                            table {
                                thead {
                                    tr {
                                        th { +"Username" }
                                        th { +"Name" }
                                        th { +"Action" }
                                    }
                                }
                                tbody {
                                    unapprovedUsers.forEach { user ->
                                        tr {
                                            td { +user.username }
                                            td { +user.name }
                                            td {
                                                button {
                                                    type = ButtonType.button
                                                    onClick = "window.location.href='/user/${user.id}/approve'"
                                                    +"Approve"
                                                }
                                                +" "
                                                button {
                                                    type = ButtonType.button
                                                    onClick = "window.location.href='/user/${user.id}/ban'"
                                                    +"Ban"
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        get("/user/{id}/approve") {
            val session = call.sessions.get<UserSession>()
            if (session == null) {
                call.respondRedirect("/login")
            } else {
                val user = userController.findUserByUsername(session.name)
                val approved = user?.approved
                if (approved == null || !approved || user.role != Role.Admin) {
                    redirectUser(call, approved, login = true, home = true, waitingRoom = true)
                } else {
                    val id = call.parameters["id"]?.toInt()
                    userController.approveUser(id)
                    call.respondRedirect("/unapproved-users");
                }
            }
        }
        get("/user/{id}/ban") {
            val session = call.sessions.get<UserSession>()
            if (session == null) {
                call.respondRedirect("/login")
            } else {
                val user = userController.findUserByUsername(session.name)
                val approved = user?.approved
                if (approved == null || !approved || user.role != Role.Admin) {
                    redirectUser(call, approved, login = true, home = true, waitingRoom = true)
                } else {
                    val id = call.parameters["id"]?.toInt()
                    userController.banUser(id)
                    call.respondRedirect("/unapproved-users");
                }
            }
        }
        get("/waiting-room") {
            val session = call.sessions.get<UserSession>()
            if (session == null) {
                call.respondRedirect("/login")
            } else {
                val user = userController.findUserByUsername(session.name)
                val approved = user?.approved
                if (approved == null || approved) {
                    redirectUser(call, approved, login = true, home = true, waitingRoom = false)
                } else {
                    call.respondHtml {
                        body {
                            h1 {
                                text("Welcome, ${user.name}! Wait until an administrator approves you.")
                            }
                            p {
                                button {
                                    type = ButtonType.button
                                    onClick = "window.location.href='/logout'"
                                    +"Log out"
                                }
                            }
                        }
                    }
                }
            }
        }
        post("/register") {
            val session = call.sessions.get<UserSession>()
            if (session == null) {
                val parameters = call.receiveParameters()
                val username = parameters["username"].toString().trim().lowercase()
                val password = parameters["password"].toString()
                val name = parameters["name"].toString().trim()
                val role = parameters["role"].toString()
                if (username.isBlank() || userController.findUserByUsername(username) != null || password.length < 8 || name.isBlank()) {
                    call.respondRedirect("/register")
                } else {
                    userController.createUser(User(0, username, password, name, Role.valueOf(role)))
                    UserIdPrincipal(username)
                    call.sessions.set(UserSession(username))
                    call.respondRedirect("/waiting-room")
                }
            } else {
                redirectUser(call, userController.isUserApproved(session.name), login = true, home = true, waitingRoom = true)
            }
        }
        staticResources("/static", "images")
    }
}

suspend fun redirectUser(call: RoutingCall, approved: Boolean?, login: Boolean, home: Boolean, waitingRoom: Boolean) {
    if (approved == null && login) {
        call.sessions.clear<UserSession>()
        call.respondRedirect("/login")
    } else if (approved == true && home) {
        call.respondRedirect("/")
    } else if (approved == false && waitingRoom) {
        call.respondRedirect("/waiting-room")
    }
}