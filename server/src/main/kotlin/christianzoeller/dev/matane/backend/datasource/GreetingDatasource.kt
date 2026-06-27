package christianzoeller.dev.matane.backend.datasource

import christianzoeller.dev.matane.backend.model.domain.Greeting

/**
 * Data source granting access to greetings.
 */
interface GreetingDatasource {
    fun fetchGreeting(name: String): Greeting
}
