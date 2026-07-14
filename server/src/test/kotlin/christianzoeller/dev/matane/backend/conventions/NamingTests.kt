package christianzoeller.dev.matane.backend.conventions

import christianzoeller.dev.matane.backend.conventions.extensions.defaultScope
import com.lemonappdev.konsist.api.Konsist
import com.lemonappdev.konsist.api.ext.list.withPackage
import com.lemonappdev.konsist.api.verify.assertTrue
import kotlin.test.Test

class NamingTests {
    @Test
    fun `services have correct suffix`() {
        Konsist.defaultScope()
            .classes()
            .withPackage(Packages.SERVICE)
            .assertTrue { it.name.endsWith(NamingConventions.SERVICE_SUFFIX) }
    }

    @Test
    fun `repositories have correct suffix`() {
        Konsist.defaultScope()
            .interfaces()
            .withPackage(Packages.REPOSITORY)
            .assertTrue { it.name.endsWith(NamingConventions.REPOSITORY_SUFFIX) }
    }

    @Test
    fun `repository implementations have correct suffix`() {
        Konsist.defaultScope()
            .classes()
            .withPackage(Packages.REPOSITORY)
            .assertTrue { it.name.endsWith(NamingConventions.REPOSITORY_IMPL_SUFFIX) }
    }

    @Test
    fun `datasources have correct suffix`() {
        Konsist.defaultScope()
            .interfaces()
            .withPackage(Packages.DATASOURCE)
            .assertTrue { it.name.endsWith(NamingConventions.DATASOURCE_SUFFIX) }
    }

    @Test
    fun `datasource implementations have correct suffix`() {
        Konsist.defaultScope()
            .classes()
            .withPackage(Packages.DATASOURCE)
            .assertTrue { it.name.endsWith(NamingConventions.DATASOURCE_IMPL_SUFFIX) }
    }

    @Test
    fun `API models have correct suffix`() {
        Konsist.defaultScope()
            .classes()
            .withPackage(Packages.API_MODEL)
            .assertTrue {
                it.name.endsWith(NamingConventions.API_MODEL_REQUEST_SUFFIX) ||
                        it.name.endsWith(NamingConventions.API_MODEL_RESPONSE_SUFFIX) ||
                        it.name.endsWith(NamingConventions.API_MODEL_CONTAINED_TYPE_SUFFIX)
            }
    }
}
