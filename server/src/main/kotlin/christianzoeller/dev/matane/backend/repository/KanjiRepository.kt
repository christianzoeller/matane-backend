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
}