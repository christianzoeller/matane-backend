package christianzoeller.dev.matane.backend.testsupport

import christianzoeller.dev.matane.backend.repository.KanjiImportRepositoryImpl
import christianzoeller.dev.matane.backend.repository.RadicalImportRepositoryImpl
import christianzoeller.dev.matane.backend.repository.VocabularyImportRepositoryImpl

internal object DictionaryDataSeeder {
    private val seeded by lazy {
        val vocabularyImportRepository = VocabularyImportRepositoryImpl()
        val kanjiImportRepository = KanjiImportRepositoryImpl()
        val radicalImportRepository = RadicalImportRepositoryImpl()

        fixture("jmdict-seed.xml").use {
            vocabularyImportRepository.importFromJmdict(it).getOrThrow()
        }
        fixture("kanjidic-seed.xml").use {
            kanjiImportRepository.importFromKanjidic(it).getOrThrow()
        }
        fixture("kradfile2-utf8.txt").use {
            radicalImportRepository.importFromKradfile(it).getOrThrow()
        }
        fixture("radkfile2-utf8.txt").use {
            radicalImportRepository.importFromRadkfile(it).getOrThrow()
        }
    }

    fun seed(): Unit = seeded

    private fun fixture(name: String) =
        DictionaryDataSeeder::class.java.getResourceAsStream("/fixtures/$name")
            ?: error("Missing seed fixture on the test classpath: $name")
}
