package christianzoeller.dev.matane.backend.conventions

import com.lemonappdev.konsist.api.architecture.Layer

/**
 * Defines the packages in this project.
 *
 * The project follows the layered architecture recommended by Google for
 * mobile apps, replacing "view models" with "services" and "screens" with
 * "routes" in the feature layer. The domain layer is assumed to be
 * unnecessary.
 *
 * Moreover, the data layer is explicitly split into repositories and data
 * sources, with the model definitions living even below the data sources.
 */
object Packages {
    /**
     * The base package of this project.
     */
    const val BASE = "christianzoeller.dev.matane.backend"

    /**
     * Contains definitions of models, separated into domain models, database
     * entities and API models.
     */
    const val MODEL = "$BASE.model.."

    /**
     * Contains domain models, aggregates and transformations on domain models.
     */
    const val DOMAIN_MODEL = "$BASE.model.domain.."

    /**
     * Contains database entities and other models that may be needed for
     * persisting data.
     */
    const val DATABASE_MODEL = "$BASE.model.persistent.."

    /**
     * Contains API models.
     */
    const val API_MODEL = "$BASE.model.api.."

    /**
     * Contains repositories used as gateway to the data layer.
     */
    const val REPOSITORY = "$BASE.repository.."

    /**
     * Contains data sources, granting access to APIs, databases etc.
     */
    const val DATASOURCE = "$BASE.datasource.."

    /**
     * Contains the presentation layer of the server.
     */
    const val FEATURE = "$BASE.feature.."

    /**
     * Contains services that either transform data provided by repositories
     * for sending that data over an API, or use data provided by a request to
     * get data to respond with from a repository.
     */
    const val SERVICE = "$BASE.feature.service.."

    /**
     * Contains the routes or endpoints provided by the server.
     */
    const val ROUTE = "$BASE.feature.route.."

    /**
     * Contains configurations, the entry point of the application etc.
     */
    const val APP = "$BASE.app.."
}

/**
 * Represent the architectural layers that this project consists of.
 *
 * Layers are a set of [Packages].
 */
object Layers {
    val model = Layer("Model", Packages.MODEL)
    val datasource = Layer("Datasource", Packages.DATASOURCE)
    val repository = Layer("Repository", Packages.REPOSITORY)
    val feature = Layer("Feature", Packages.FEATURE)
    val service = Layer("Service", Packages.SERVICE)
    val route = Layer("Route", Packages.ROUTE)
    val app = Layer("App", Packages.APP)
}

/**
 * Naming conventions used in the project.
 *
 * For making it as easy as possible to write tests, repositories and
 * datasources must always define an interface and an implementation.
 *
 * Since services are only used trivially in routes, they do not need to offer
 * the same amount of testability like repositories and datasources do.
 */
object NamingConventions {
    const val SERVICE_SUFFIX = "Service"
    const val REPOSITORY_SUFFIX = "Repository"
    const val REPOSITORY_IMPL_SUFFIX = "RepositoryImpl"
    const val DATASOURCE_SUFFIX = "Datasource"
    const val DATASOURCE_IMPL_SUFFIX = "DatasourceImpl"
    const val API_MODEL_REQUEST_SUFFIX = "Request"
    const val API_MODEL_RESPONSE_SUFFIX = "Response"
}
