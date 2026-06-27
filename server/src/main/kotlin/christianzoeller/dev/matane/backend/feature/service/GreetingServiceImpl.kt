package christianzoeller.dev.matane.backend.feature.service

import christianzoeller.dev.matane.backend.repository.GreetingRepository

/**
 * Default [GreetingService] sourcing greetings from a [GreetingRepository].
 */
class GreetingServiceImpl(
    private val repository: GreetingRepository
) : GreetingService {
    override fun greet(name: String): String =
        repository.getGreeting(name).message
}
