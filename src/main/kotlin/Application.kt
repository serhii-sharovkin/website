package com.sharovkin

import io.ktor.server.application.*

fun main(args: Array<String>) {
    io.ktor.server.netty.EngineMain.main(args)
}

fun Application.module() {
    configureAuthentication()
    configureDatabases()
    configureRouting()
    configureSerialization()
}
