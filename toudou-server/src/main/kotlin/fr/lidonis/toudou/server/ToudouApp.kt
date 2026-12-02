package fr.lidonis.toudou.server

import fr.lidonis.toudou.Label
import fr.lidonis.toudou.Toudous
import io.ktor.serialization.gson.gson
import io.ktor.server.application.Application
import io.ktor.server.application.call
import io.ktor.server.application.install
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.routing

fun main(args: Array<String>): Unit = io.ktor.server.netty.EngineMain.main(args)

fun Application.module() {
    install(ContentNegotiation) {
        gson()
    }
    routing {
        get("/") {
            call.respond(Toudous().all)
        }
        post("/") {
            val newToudouRequest = call.receive<NewToudouRequest>()
            val toudou = Toudous().add(Label(newToudouRequest.label))
            call.respond(toudou)
        }
    }
}

data class NewToudouRequest(val label: String)