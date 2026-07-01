package christianzoeller.dev.matane.backend.conventions

import christianzoeller.dev.matane.backend.conventions.extensions.defaultScope
import com.lemonappdev.konsist.api.Konsist
import com.lemonappdev.konsist.api.architecture.KoArchitectureCreator.assertArchitecture
import com.lemonappdev.konsist.api.ext.list.withPackage
import com.lemonappdev.konsist.api.verify.assertTrue
import kotlin.test.Test

class ArchitectureTests {
    // region Dependencies between layers
    @Test
    fun `feature layer depends on repository layer`() {
        Konsist
            .defaultScope()
            .assertArchitecture {
                Layers.feature.dependsOn(Layers.repository)
            }
    }

    @Test
    fun `feature layer does not depend on app or datasource layer`() {
        Konsist
            .defaultScope()
            .assertArchitecture {
                Layers.feature.doesNotDependOn(Layers.app)
                Layers.feature.doesNotDependOn(Layers.datasource)
            }
    }

    @Test
    fun `route layer depends on service layer`() {
        Konsist
            .defaultScope()
            .assertArchitecture {
                Layers.route.dependsOn(Layers.service)
            }
    }

    @Test
    fun `route layer does not depend on repository, datasource or app layer`() {
        Konsist
            .defaultScope()
            .assertArchitecture {
                Layers.route.doesNotDependOn(Layers.app)
                Layers.route.doesNotDependOn(Layers.repository)
                Layers.route.doesNotDependOn(Layers.datasource)
            }
    }

    @Test
    fun `service layer depends on repository layer`() {
        Konsist
            .defaultScope()
            .assertArchitecture {
                Layers.service.dependsOn(Layers.repository)
            }
    }

    @Test
    fun `service layer does not depend on app, route or datasource layer`() {
        Konsist
            .defaultScope()
            .assertArchitecture {
                Layers.service.doesNotDependOn(Layers.app)
                Layers.service.doesNotDependOn(Layers.route)
                Layers.service.doesNotDependOn(Layers.datasource)
            }
    }

    @Test
    fun `repository layer depends on datasource layer`() {
        Konsist
            .defaultScope()
            .assertArchitecture {
                Layers.repository.dependsOn(Layers.datasource)
            }
    }

    @Test
    fun `repository layer does not depend on app or feature layer`() {
        Konsist
            .defaultScope()
            .assertArchitecture {
                Layers.repository.doesNotDependOn(Layers.app)
                Layers.repository.doesNotDependOn(Layers.feature)
            }
    }

    @Test
    fun `datasource layer depends only on model layer`() {
        Konsist
            .defaultScope()
            .assertArchitecture {
                Layers.datasource.dependsOn(Layers.model)
            }
    }

    @Test
    fun `datasource layer does not depend on app, feature or repository layer`() {
        Konsist
            .defaultScope()
            .assertArchitecture {
                Layers.datasource.doesNotDependOn(Layers.app)
                Layers.datasource.doesNotDependOn(Layers.feature)
                Layers.datasource.doesNotDependOn(Layers.repository)
            }
    }

    @Test
    fun `model layer depends on nothing`() {
        Konsist
            .defaultScope()
            .assertArchitecture {
                Layers.model.dependsOnNothing()
            }
    }
    // endregion

    // region Correctness within layers
    // region Feature
    @Test
    fun `classes in service package do not implement interfaces`() {
        Konsist.defaultScope()
            .classes()
            .withPackage(Packages.SERVICE)
            .assertTrue { service ->
                service.parentInterfaces().isEmpty()
            }
    }

    // TODO: Remove comment below once obsolete
    // This is currently not necessary, but done in preparation for splitting
    // the project into multiple modules.
    @Test
    fun `API models are marked as internal or private`() {
        Konsist.defaultScope()
            .classesAndInterfaces()
            .withPackage(Packages.API_MODEL)
            .assertTrue { apiModel ->
                apiModel.hasInternalModifier ||
                        apiModel.hasPrivateModifier
            }
    }
    // endregion

    // region Repository
    @Test
    fun `classes in repository package implement an interface of same name`() {
        Konsist.defaultScope()
            .classes()
            .withPackage(Packages.REPOSITORY)
            .assertTrue { repositoryImplementation ->
                val repositoryBaseName = repositoryImplementation
                    .name
                    .replace(
                        oldValue = NamingConventions.REPOSITORY_IMPL_SUFFIX,
                        newValue = ""
                    )
                val repositoryName = "$repositoryBaseName${NamingConventions.REPOSITORY_SUFFIX}"

                repositoryImplementation.hasParentInterface { repository ->
                    repository.name == repositoryName
                }
            }
    }

    @Test
    fun `repository implementations only have one direct parent`() {
        Konsist.defaultScope()
            .classes()
            .withPackage(Packages.REPOSITORY)
            .assertTrue { repositoryImplementation ->
                repositoryImplementation.parents().size == 1
            }
    }

    @Test
    fun `repository implementations' public API only contains overrides`() {
        Konsist.defaultScope()
            .classes()
            .withPackage(Packages.REPOSITORY)
            .assertTrue { repositoryImplementation ->
                val functionsCorrect = repositoryImplementation.hasAllFunctions { function ->
                    function.hasOverrideModifier || function.hasPrivateModifier
                }

                val propertiesCorrect = repositoryImplementation.hasAllProperties { property ->
                    property.hasOverrideModifier || property.hasPrivateModifier
                }

                functionsCorrect && propertiesCorrect
            }
    }
    // endregion

    // region Datasource
    @Test
    fun `classes in datasource package implement an interface of same name`() {
        Konsist.defaultScope()
            .classes()
            .withPackage(Packages.DATASOURCE)
            .assertTrue { datasourceImplementation ->
                val datasourceBaseName = datasourceImplementation
                    .name
                    .replace(
                        oldValue = NamingConventions.DATASOURCE_IMPL_SUFFIX,
                        newValue = ""
                    )
                val datasourceSuffix = "$datasourceBaseName${NamingConventions.DATASOURCE_SUFFIX}"

                datasourceImplementation.hasParentInterface { datasource ->
                    datasource.name == datasourceSuffix
                }
            }
    }

    @Test
    fun `datasource implementations only have one direct parent`() {
        Konsist.defaultScope()
            .classes()
            .withPackage(Packages.DATASOURCE)
            .assertTrue { datasourceImplementation ->
                datasourceImplementation.parents().size == 1
            }
    }

    @Test
    fun `datasource implementations' public API only contains overrides`() {
        Konsist.defaultScope()
            .classes()
            .withPackage(Packages.DATASOURCE)
            .assertTrue { datasourceImplementation ->
                val functionsCorrect = datasourceImplementation.hasAllFunctions { function ->
                    function.hasOverrideModifier || function.hasPrivateModifier
                }

                val propertiesCorrect = datasourceImplementation.hasAllProperties { property ->
                    property.hasOverrideModifier || property.hasPrivateModifier
                }

                functionsCorrect && propertiesCorrect
            }
    }
    // endregion
    // endregion
}