package christianzoeller.dev.matane.backend.datasource

import christianzoeller.dev.matane.backend.model.domain.Word

interface VocabularyDatasource {
    fun getWordByJmdictSequenceNumber(
        jmdictSequenceNumber: Long
    ): Word?
}