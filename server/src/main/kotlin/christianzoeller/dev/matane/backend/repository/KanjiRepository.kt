package christianzoeller.dev.matane.backend.repository

import christianzoeller.dev.matane.backend.model.domain.Kanji

interface KanjiRepository {
    /**
     * Attempts to retrieve a kanji by its [literal].
     *
     * @return A result containing the [Kanji] with the given [literal] if it
     * was found, null if no such kanji exists, or an [Exception] containing
     * information about an internal failure.
     */
    suspend fun getKanjiByLiteral(literal: String): Result<Kanji?>

    /**
     * Attempts to retrieve a subset of kanji taught in school.
     *
     * The results are given in ascending order: [Kanji] taught in first grade
     * come first, and within the first grade kanji, those with the smallest
     * amount of strokes come first.
     *
     * @param amount The amount of [Kanji] the resulting list is supposed to
     * have.
     * @param offset The offset from which to start retrieving kanji. Defaults
     * to 0, which represents the start of the list.
     *
     * @return A result containing a list of kanji with the desired [amount] or
     * less if the [offset] is close to the end of the list, or an [Exception]
     * containing information about an internal failure.
     */
    suspend fun getKanjiTaughtInSchool(
        amount: Int,
        offset: Int = 0,
    ): Result<List<Kanji>>

    /**
     * Attempts to retrieve the number of all kanji taught in school.
     *
     * @return A result containing the amount if it could be determined, or an
     * [Exception] containing information about an internal failure.
     */
    suspend fun getNumberOfKanjiTaughtInSchool(): Result<Int>

    suspend fun getJinmeiyouKanji(amount: Int, offset: Int = 0): Result<List<Kanji>>

    suspend fun getNumberOfJinmeiyouKanji(): Result<Int>

    suspend fun getMostFrequentKanji(amount: Int, offset: Int = 0): Result<List<Kanji>>

    suspend fun getNumberOfMostFrequentKanji(): Result<Int>
}
