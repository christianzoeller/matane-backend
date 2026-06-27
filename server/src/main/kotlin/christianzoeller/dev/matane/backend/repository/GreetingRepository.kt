package christianzoeller.dev.matane.backend.repository

import christianzoeller.dev.matane.backend.model.domain.Greeting

/**
 * Gateway to greeting data, shielding the rest of the application from the
 * underlying data sources.
 */
interface GreetingRepository {
    fun getGreeting(name: String): Greeting
}
