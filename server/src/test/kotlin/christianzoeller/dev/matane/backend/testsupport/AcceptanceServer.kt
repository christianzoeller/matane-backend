package christianzoeller.dev.matane.backend.testsupport

import christianzoeller.dev.matane.backend.module
import io.ktor.server.application.Application
import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.runBlocking
import java.nio.file.Files
import java.nio.file.Path

fun main(args: Array<String>) {
    val readinessFile = Path.of(args.single())
    DictionaryDataSeeder.seed()

    val host = "127.0.0.1"
    val server = embeddedServer(Netty, port = 0, host = host, module = Application::module)
        .start(wait = false)
    runBlocking {
        val port = server.engine.resolvedConnectors().single().port
        Files.writeString(readinessFile, "http://$host:$port\n")
        awaitCancellation()
    }
}
