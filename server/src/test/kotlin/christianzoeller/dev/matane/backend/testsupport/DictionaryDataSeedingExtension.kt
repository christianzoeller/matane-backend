package christianzoeller.dev.matane.backend.testsupport

import christianzoeller.dev.matane.backend.repository.KanjiImportRepositoryImpl
import christianzoeller.dev.matane.backend.repository.VocabularyImportRepositoryImpl
import christianzoeller.dev.matane.backend.testsupport.DictionaryDataSeedingExtension.Companion.seeded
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
        private const val JMDICT_SEED_RESOURCE = "/fixtures/jmdict-seed.xml"
        private const val KANJIDIC_SEED_RESOURCE = "/fixtures/kanjidic-seed.xml"

        val seeded: Unit by lazy { seed() }

        private fun seed() {
            val jmdictXml = DictionaryDataSeedingExtension::class.java
                .getResourceAsStream(JMDICT_SEED_RESOURCE)
                ?: error("Missing seed fixture on the test classpath: $JMDICT_SEED_RESOURCE")

            val kanjidicXml = DictionaryDataSeedingExtension::class.java
                .getResourceAsStream(KANJIDIC_SEED_RESOURCE)
                ?: error("Missing seed fixture on the test classpath: $KANJIDIC_SEED_RESOURCE")

            jmdictXml.use { stream ->
                VocabularyImportRepositoryImpl().importFromJmdict(stream).getOrThrow()
            }

            kanjidicXml.use { stream ->
                KanjiImportRepositoryImpl().importFromKanjidic(stream).getOrThrow()
            }
        }
    }
}
