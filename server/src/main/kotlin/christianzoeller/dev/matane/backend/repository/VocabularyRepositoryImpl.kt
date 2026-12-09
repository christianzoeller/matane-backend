package christianzoeller.dev.matane.backend.repository

import christianzoeller.dev.matane.backend.datasource.VocabularyDatasource
import christianzoeller.dev.matane.backend.datasource.VocabularyDatasourceImpl
import christianzoeller.dev.matane.backend.model.domain.Word

class VocabularyRepositoryImpl(
    private val datasource: VocabularyDatasource = VocabularyDatasourceImpl()
) : VocabularyRepository {
    override suspend fun searchWords(query: String): Result<List<Word>> =
        runCatching { datasource.searchWords(query) }

    override suspend fun getWordByJmdictSequenceNumber(
        jmdictSequenceNumber: Long
    ): Result<Word?> =
        runCatching { datasource.getWordByJmdictSequenceNumber(jmdictSequenceNumber) }
}
