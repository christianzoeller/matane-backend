package christianzoeller.dev.matane.backend.feature.service

import christianzoeller.dev.matane.backend.repository.GreetingRepository

/**
 * Service producing greetings for the presentation layer, sourcing greetings
 * from a [GreetingRepository].
 */
class GreetingService(
    private val repository: GreetingRepository
) {
    fun greet(name: String): String =
        repository.getGreeting(name).message
}
