package christianzoeller.dev.matane.backend.conventions

import com.lemonappdev.konsist.api.Konsist
import com.lemonappdev.konsist.api.architecture.KoArchitectureCreator.assertArchitecture
import kotlin.test.Test

class ArchitectureTest {
    @Test
    fun `feature layer depends on repository layer`() {
        Konsist
            .scopeFromProject()
            .assertArchitecture {
                Layers.feature.dependsOn(
                    layer = Layers.repository,
                    strict = true
                )
            }
    }

    @Test
    fun `feature layer does not depend on app or datasource layer`() {
        Konsist
            .scopeFromProject()
            .assertArchitecture {
                Layers.feature.doesNotDependOn(Layers.app)
                Layers.feature.doesNotDependOn(Layers.datasource)
            }
    }

    @Test
    fun `route layer depends on service layer`() {
        Konsist
            .scopeFromProject()
            .assertArchitecture {
                Layers.route.dependsOn(
                    layer = Layers.service,
                    strict = true
                )
            }
    }

    @Test
    fun `route layer does not depend on repository, datasource or app layer`() {
        Konsist
            .scopeFromProject()
            .assertArchitecture {
                Layers.route.doesNotDependOn(Layers.app)
                Layers.route.doesNotDependOn(Layers.repository)
                Layers.route.doesNotDependOn(Layers.datasource)
            }
    }

    @Test
    fun `service layer depends on repository layer`() {
        Konsist
            .scopeFromProject()
            .assertArchitecture {
                Layers.service.dependsOn(
                    layer = Layers.repository,
                    strict = true
                )
            }
    }

    @Test
    fun `service layer does not depend on app, route or datasource layer`() {
        Konsist
            .scopeFromProject()
            .assertArchitecture {
                Layers.service.doesNotDependOn(Layers.app)
                Layers.service.doesNotDependOn(Layers.route)
                Layers.service.doesNotDependOn(Layers.datasource)
            }
    }

    @Test
    fun `repository layer depends on datasource layer`() {
        Konsist
            .scopeFromProject()
            .assertArchitecture {
                Layers.repository.dependsOn(
                    layer = Layers.datasource,
                    strict = true
                )
            }
    }

    @Test
    fun `repository layer does not depend on app or feature layer`() {
        Konsist
            .scopeFromProject()
            .assertArchitecture {
                Layers.repository.doesNotDependOn(Layers.app)
                Layers.repository.doesNotDependOn(Layers.feature)
            }
    }

    @Test
    fun `datasource layer depends only on model layer`() {
        Konsist
            .scopeFromProject()
            .assertArchitecture {
                Layers.datasource.dependsOn(
                    layer = Layers.model,
                    strict = true
                )
            }
    }

    @Test
    fun `datasource layer does not depend on app, feature or repository layer`() {
        Konsist
            .scopeFromProject()
            .assertArchitecture {
                Layers.datasource.doesNotDependOn(Layers.app)
                Layers.datasource.doesNotDependOn(Layers.feature)
                Layers.datasource.doesNotDependOn(Layers.repository)
            }
    }

    @Test
    fun `model layer depends on nothing`() {
        Konsist
            .scopeFromProject()
            .assertArchitecture {
                Layers.model.dependsOnNothing()
            }
    }
}