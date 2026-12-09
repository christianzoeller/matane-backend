package christianzoeller.dev.matane.backend.datasource

import app.cash.sqldelight.ColumnAdapter
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import christianzoeller.dev.matane.backend.db.DictionaryDatabase
import christianzoeller.dev.matane.backend.db.Kanji
import christianzoeller.dev.matane.backend.db.Radical
import christianzoeller.dev.matane.backend.db.ReadingMeaningGroup
import christianzoeller.dev.matane.backend.db.WordMeaningGroup
import christianzoeller.dev.matane.backend.model.domain.KanjiMeaning
import kotlinx.serialization.json.Json

/**
 * Encodes readings and kanji literals as newline-separated strings.
 */
private val stringListAdapter = object : ColumnAdapter<List<String>, String> {
    override fun decode(databaseValue: String): List<String> =
        if (databaseValue.isEmpty()) emptyList() else databaseValue.split("\n")

    override fun encode(value: List<String>): String = value.joinToString("\n")
}

// JMdict glosses can contain embedded newlines.
private val wordMeaningListAdapter = object : ColumnAdapter<List<String>, String> {
    override fun decode(databaseValue: String): List<String> = Json.decodeFromString(databaseValue)

    override fun encode(value: List<String>): String = Json.encodeToString(value)
}

/**
 * Encodes a list of kanji meanings as a newline-separated string, with each
 * entry storing its language code and text separated by a tab. Meanings never
 * contain newlines or tabs, so this round-trips losslessly.
 */
private val kanjiMeaningListAdapter = object : ColumnAdapter<List<KanjiMeaning>, String> {
    override fun decode(databaseValue: String): List<KanjiMeaning> =
        if (databaseValue.isEmpty()) {
            emptyList()
        } else {
            databaseValue.split("\n").map { entry ->
                val (languageCode, meaning) = entry.split("\t", limit = 2)
                KanjiMeaning(meaning = meaning, iso639LanguageCode = languageCode)
            }
        }

    override fun encode(value: List<KanjiMeaning>): String =
        value.joinToString("\n") { "${it.iso639LanguageCode}\t${it.meaning}" }
}

/**
 * Provides access to a single, process-wide [DictionaryDatabase].
 *
 * The database is currently backed by an in-memory SQLite instance so that it
 * can be used in tests without any external setup. Sharing a single instance
 * ensures that data written through one data source is visible to others.
 */
object DictionaryDatabaseProvider {
    val database: DictionaryDatabase by lazy {
        // Note: JdbcSqliteDriver.IN_MEMORY ("jdbc:sqlite:") routes to a
        // per-thread connection manager, where each thread gets its own,
        // separate in-memory database. The explicit ":memory:" URL instead
        // selects a single shared connection, so all threads see the same data.
        val driver = JdbcSqliteDriver("jdbc:sqlite::memory:")
        // SQLite does not enforce foreign keys unless asked to per connection.
        driver.execute(identifier = null, sql = "PRAGMA foreign_keys = ON", parameters = 0)
        DictionaryDatabase.Schema.create(driver)
        DictionaryDatabase(
            driver = driver,
            kanjiAdapter = Kanji.Adapter(
                nanoriAdapter = stringListAdapter
            ),
            readingMeaningGroupAdapter = ReadingMeaningGroup.Adapter(
                meaningsAdapter = kanjiMeaningListAdapter,
                onyomiAdapter = stringListAdapter,
                kunyomiAdapter = stringListAdapter
            ),
            wordMeaningGroupAdapter = WordMeaningGroup.Adapter(
                meaningsAdapter = wordMeaningListAdapter
            ),
            radicalAdapter = Radical.Adapter(
                kanjiLiteralsAdapter = stringListAdapter
            )
        )
    }
}
