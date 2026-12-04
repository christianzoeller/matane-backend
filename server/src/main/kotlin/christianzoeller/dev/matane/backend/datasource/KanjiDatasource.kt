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

    /**
     * Returns at most [amount] of the kanji taught in school, starting at
     * [offset].
     *
     * The kanji are ordered by the grade they are taught in, and within a
     * grade by their stroke count.
     */
    fun getKanjiTaughtInSchool(amount: Int, offset: Int): List<Kanji>

    /**
     * Returns the number of all kanji taught in school.
     */
    fun getNumberOfKanjiTaughtInSchool(): Int

    fun getJinmeiyouKanji(amount: Int, offset: Int): List<Kanji>

    fun getNumberOfJinmeiyouKanji(): Int

    fun getMostFrequentKanji(amount: Int, offset: Int): List<Kanji>

    fun getNumberOfMostFrequentKanji(): Int
}
