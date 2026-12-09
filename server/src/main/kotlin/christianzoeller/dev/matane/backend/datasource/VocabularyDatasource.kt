package christianzoeller.dev.matane.backend.datasource

import christianzoeller.dev.matane.backend.model.domain.Word

interface VocabularyDatasource {
    fun searchWords(query: String): List<Word>

    fun getWordByJmdictSequenceNumber(
        jmdictSequenceNumber: Long
    ): Word?
}
