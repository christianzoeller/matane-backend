package christianzoeller.dev.matane.backend.testsupport

import christianzoeller.dev.matane.backend.repository.KanjiImportRepositoryImpl
import org.junit.jupiter.api.extension.BeforeAllCallback
import org.junit.jupiter.api.extension.ExtensionContext

/**
 * Populates the shared in-memory dictionary database with a small, fixed set of
 * KANJIDIC2 data so that tests can query real records without arranging any data
 * of their own.
 *
 * The extension is registered globally through JUnit's extension auto-detection
 * (see `src/test/resources/junit-platform.properties` and the corresponding
 * `META-INF/services` file), so no test has to opt in. Seeding happens exactly
 * once per JVM: [DictionaryDatabaseProvider][christianzoeller.dev.matane.backend.datasource.DictionaryDatabaseProvider]
 * exposes a single process-wide database, and the [seeded] guard collapses the
 * per-class [beforeAll] invocations into one import.
 */
class DictionaryDataSeedingExtension : BeforeAllCallback {
    override fun beforeAll(context: ExtensionContext) {
        seeded
    }

    private companion object {
        private const val SEED_RESOURCE = "/fixtures/kanjidic-seed.xml"

        val seeded: Unit by lazy { seed() }

        private fun seed() {
            val xml = DictionaryDataSeedingExtension::class.java
                .getResourceAsStream(SEED_RESOURCE)
                ?: error("Missing seed fixture on the test classpath: $SEED_RESOURCE")

            xml.use { stream ->
                KanjiImportRepositoryImpl().importFromKanjidic(stream).getOrThrow()
            }
        }
    }
}
