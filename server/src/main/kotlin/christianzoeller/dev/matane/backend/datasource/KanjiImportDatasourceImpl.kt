package christianzoeller.dev.matane.backend.datasource

import christianzoeller.dev.matane.backend.model.domain.Kanji
import christianzoeller.dev.matane.backend.model.domain.KanjiMeaning
import christianzoeller.dev.matane.backend.model.domain.KanjiReadingMeaningGroup
import christianzoeller.dev.matane.backend.model.domain.KanjiSubset
import christianzoeller.dev.matane.backend.model.domain.KyouikuGrade
import java.io.InputStream
import javax.xml.stream.XMLInputFactory
import javax.xml.stream.XMLStreamConstants
import javax.xml.stream.XMLStreamReader

/**
 * Default [KanjiImportDatasource] that parses KANJIDIC2 XML with a streaming
 * StAX reader and persists the result in the shared [DictionaryDatabaseProvider].
 */
class KanjiImportDatasourceImpl : KanjiImportDatasource {
    private val database = DictionaryDatabaseProvider.database

    override fun importFromKanjidic(xmlContent: InputStream) {
        val kanji = parse(xmlContent)
        database.transaction {
            kanji.forEach(::store)
        }
    }

    private fun store(kanji: Kanji) {
        val queries = database.kanjiQueries
        queries.insertKanji(
            literal = kanji.literal,
            subsetType = subsetType(kanji.subset),
            kyouikuGrade = kyouikuGrade(kanji.subset),
            jinmeiyouIsJouyouVariant = jinmeiyouFlag(kanji.subset),
            nanori = kanji.nanori,
            strokeCount = kanji.strokeCount.toLong(),
            frequencyRanking = kanji.frequencyRanking?.toLong()
        )
        kanji.groups.forEachIndexed { index, group ->
            queries.insertReadingMeaningGroup(
                kanjiLiteral = kanji.literal,
                groupIndex = index.toLong(),
                meanings = group.meanings,
                onyomi = group.onyomi,
                kunyomi = group.kunyomi
            )
        }
    }

    private fun subsetType(subset: KanjiSubset): String = when (subset) {
        is KanjiSubset.Kyouiku -> SUBSET_KYOUIKU
        KanjiSubset.Jouyou -> SUBSET_JOUYOU
        is KanjiSubset.Jinmeiyou -> SUBSET_JINMEIYOU
        KanjiSubset.Uncategorized -> SUBSET_UNCATEGORIZED
    }

    private fun kyouikuGrade(subset: KanjiSubset): Long? =
        (subset as? KanjiSubset.Kyouiku)?.taughtInGrade?.grade?.toLong()

    private fun jinmeiyouFlag(subset: KanjiSubset): Long? =
        (subset as? KanjiSubset.Jinmeiyou)?.let { if (it.isJouyouKanjiVariant) 1L else 0L }

    private fun parse(xmlContent: InputStream): List<Kanji> {
        val factory = XMLInputFactory.newInstance().apply {
            // The KANJIDIC2 file declares a DTD we neither need nor want to
            // validate against; disabling it also avoids any external entity
            // resolution.
            setProperty(XMLInputFactory.SUPPORT_DTD, false)
            setProperty(XMLInputFactory.IS_SUPPORTING_EXTERNAL_ENTITIES, false)
        }

        val reader = factory.createXMLStreamReader(xmlContent)
        return try {
            buildList {
                while (reader.hasNext()) {
                    if (reader.next() == XMLStreamConstants.START_ELEMENT &&
                        reader.localName == "character"
                    ) {
                        add(parseCharacter(reader))
                    }
                }
            }
        } finally {
            reader.close()
        }
    }

    private fun parseCharacter(reader: XMLStreamReader): Kanji {
        var literal = ""
        var grade: Int? = null
        var strokeCount: Int? = null
        var frequencyRanking: Int? = null
        val groups = mutableListOf<KanjiReadingMeaningGroup>()
        val nanori = mutableListOf<String>()

        while (reader.hasNext()) {
            when (reader.next()) {
                XMLStreamConstants.START_ELEMENT -> when (reader.localName) {
                    "literal" -> literal = reader.elementText
                    "grade" -> grade = reader.elementText.trim().toIntOrNull()
                    // KANJIDIC2 may list several <stroke_count> elements; the
                    // first is the accepted count and the rest are common
                    // miscounts, so we keep only the first.
                    "stroke_count" -> if (strokeCount == null) {
                        strokeCount = reader.elementText.trim().toIntOrNull()
                    }
                    "freq" -> frequencyRanking = requireNotNull(reader.elementText.trim().toIntOrNull()) {
                        "Invalid <freq> in <character> element '$literal'"
                    }
                    "rmgroup" -> groups.add(parseReadingMeaningGroup(reader))
                    // <nanori> elements are direct children of <reading_meaning>,
                    // siblings of <rmgroup>, so they surface here rather than
                    // inside parseReadingMeaningGroup.
                    "nanori" -> nanori.add(reader.elementText)
                }

                XMLStreamConstants.END_ELEMENT ->
                    if (reader.localName == "character") {
                        require(literal.isNotBlank()) {
                            "<character> element is missing a <literal>"
                        }
                        require(groups.isNotEmpty()) {
                            "<character> element '$literal' is missing reading/meaning data"
                        }
                        val resolvedStrokeCount = requireNotNull(strokeCount) {
                            "<character> element '$literal' is missing a <stroke_count>"
                        }
                        return Kanji(
                            literal = literal,
                            subset = subsetFromGrade(grade),
                            groups = groups,
                            nanori = nanori,
                            strokeCount = resolvedStrokeCount,
                            frequencyRanking = frequencyRanking
                        )
                    }
            }
        }

        error("Unterminated <character> element")
    }

    private fun parseReadingMeaningGroup(reader: XMLStreamReader): KanjiReadingMeaningGroup {
        val meanings = mutableListOf<KanjiMeaning>()
        val onyomi = mutableListOf<String>()
        val kunyomi = mutableListOf<String>()

        while (reader.hasNext()) {
            when (reader.next()) {
                XMLStreamConstants.START_ELEMENT -> when (reader.localName) {
                    "reading" -> {
                        val type = reader.getAttributeValue(null, "r_type")
                        val reading = reader.elementText
                        when (type) {
                            "ja_on" -> onyomi.add(reading)
                            "ja_kun" -> kunyomi.add(reading)
                        }
                    }

                    "meaning" -> {
                        // Meanings without an m_lang attribute are English.
                        val language = reader.getAttributeValue(null, "m_lang") ?: "en"
                        val meaning = reader.elementText
                        meanings.add(
                            KanjiMeaning(meaning = meaning, iso639LanguageCode = language)
                        )
                    }
                }

                XMLStreamConstants.END_ELEMENT ->
                    if (reader.localName == "rmgroup") {
                        return KanjiReadingMeaningGroup(
                            meanings = meanings,
                            onyomi = onyomi,
                            kunyomi = kunyomi
                        )
                    }
            }
        }

        error("Unterminated <rmgroup> element")
    }

    private fun subsetFromGrade(grade: Int?): KanjiSubset = when (grade) {
        in 1..6 -> KanjiSubset.Kyouiku(KyouikuGrade(grade!!))
        8 -> KanjiSubset.Jouyou
        9 -> KanjiSubset.Jinmeiyou(isJouyouKanjiVariant = false)
        10 -> KanjiSubset.Jinmeiyou(isJouyouKanjiVariant = true)
        else -> KanjiSubset.Uncategorized
    }
}
