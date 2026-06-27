package christianzoeller.dev.matane.backend.repository

import christianzoeller.dev.matane.backend.datasource.GreetingDatasource
import christianzoeller.dev.matane.backend.model.domain.Greeting

/**
 * Default [GreetingRepository] delegating to a [GreetingDatasource].
 */
class GreetingRepositoryImpl(
    private val datasource: GreetingDatasource
) : GreetingRepository {
    override fun getGreeting(name: String): Greeting =
        datasource.fetchGreeting(name)
}
