package christianzoeller.dev.matane.backend

import christianzoeller.dev.matane.backend.app.configureKanji
import christianzoeller.dev.matane.backend.app.configureRadical
import christianzoeller.dev.matane.backend.app.configureSerialization
import christianzoeller.dev.matane.backend.app.configureVocabulary
import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*

fun main() {
    embeddedServer(Netty, port = 8080, host = "0.0.0.0", module = Application::module)
        .start(wait = true)
}

fun Application.module() {
    configureSerialization()
    configureKanji()
    configureRadical()
    configureVocabulary()
}