package christianzoeller.dev.matane.backend.repository

import christianzoeller.dev.matane.backend.model.domain.Word

interface VocabularyRepository {
    suspend fun searchWords(query: String): Result<List<Word>>

    /**
     * Attempts to retrieve a word by its [jmdictSequenceNumber].
     *
     * @return A result containing the [Word] with the given
     * [jmdictSequenceNumber] if it was found, null if no such word exists, or
     * an [Exception] containing information about an internal failure.
     */
    suspend fun getWordByJmdictSequenceNumber(
        jmdictSequenceNumber: Long
    ): Result<Word?>
}
