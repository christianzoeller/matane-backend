package christianzoeller.dev.matane.backend.repository

import christianzoeller.dev.matane.backend.datasource.KanjiDatasource
import christianzoeller.dev.matane.backend.datasource.KanjiDatasourceImpl
import christianzoeller.dev.matane.backend.model.domain.Kanji

class KanjiRepositoryImpl(
    private val datasource: KanjiDatasource = KanjiDatasourceImpl()
) : KanjiRepository {
    override suspend fun getKanjiByLiteral(literal: String): Result<Kanji?> =
        runCatching { datasource.getKanjiByLiteral(literal) }

    override suspend fun getKanjiTaughtInSchool(
        amount: Int,
        offset: Int
    ): Result<List<Kanji>> =
        runCatching { datasource.getKanjiTaughtInSchool(amount, offset) }

    override suspend fun getNumberOfKanjiTaughtInSchool(): Result<Int> =
        runCatching { datasource.getNumberOfKanjiTaughtInSchool() }

    override suspend fun getJinmeiyouKanji(amount: Int, offset: Int): Result<List<Kanji>> =
        runCatching { datasource.getJinmeiyouKanji(amount, offset) }

    override suspend fun getNumberOfJinmeiyouKanji(): Result<Int> =
        runCatching { datasource.getNumberOfJinmeiyouKanji() }

    override suspend fun getMostFrequentKanji(amount: Int, offset: Int): Result<List<Kanji>> =
        runCatching { datasource.getMostFrequentKanji(amount, offset) }

    override suspend fun getNumberOfMostFrequentKanji(): Result<Int> =
        runCatching { datasource.getNumberOfMostFrequentKanji() }
}
