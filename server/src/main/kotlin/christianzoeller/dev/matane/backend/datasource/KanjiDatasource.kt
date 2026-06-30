package christianzoeller.dev.matane.backend.datasource

import christianzoeller.dev.matane.backend.model.domain.Kanji

/**
 * Data source granting read access to stored kanji.
 */
interface KanjiDatasource {
    /**
     * Returns the [Kanji] with the given [literal], or null if no such kanji
     * has been stored.
     */
    fun getKanjiByLiteral(literal: String): Kanji?
}
