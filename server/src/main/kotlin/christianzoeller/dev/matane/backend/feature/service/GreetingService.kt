package christianzoeller.dev.matane.backend.feature.service

/**
 * Service producing greetings for the presentation layer.
 */
interface GreetingService {
    fun greet(name: String): String
}
