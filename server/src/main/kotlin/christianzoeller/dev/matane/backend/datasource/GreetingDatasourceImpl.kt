package christianzoeller.dev.matane.backend.datasource

import christianzoeller.dev.matane.backend.model.domain.Greeting

/**
 * Default [GreetingDatasource] backed by an in-memory greeting template.
 */
class GreetingDatasourceImpl : GreetingDatasource {
    override fun fetchGreeting(name: String): Greeting =
        Greeting("Hello, $name!")
}
