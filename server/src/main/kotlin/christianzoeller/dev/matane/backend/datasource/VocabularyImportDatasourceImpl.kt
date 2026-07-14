package christianzoeller.dev.matane.backend.datasource

import christianzoeller.dev.matane.backend.model.domain.Word
import christianzoeller.dev.matane.backend.model.domain.WordField
import christianzoeller.dev.matane.backend.model.domain.WordFrequency
import christianzoeller.dev.matane.backend.model.domain.WordFrequencyInNewsGroup
import christianzoeller.dev.matane.backend.model.domain.WordKanjiElement
import christianzoeller.dev.matane.backend.model.domain.WordMeaningGroup
import christianzoeller.dev.matane.backend.model.domain.WordReadingElement
import java.io.InputStream
import javax.xml.stream.XMLInputFactory
import javax.xml.stream.XMLStreamConstants
import javax.xml.stream.XMLStreamReader

/**
 * Default [VocabularyImportDatasource] that parses JMDICT XML with a streaming
 * StAX reader and persists the result in the shared [DictionaryDatabaseProvider].
 */
class VocabularyImportDatasourceImpl : VocabularyImportDatasource {
    private val database = DictionaryDatabaseProvider.database

    override fun importFromJmdict(xmlContent: InputStream) {
        val words = parse(xmlContent)
        database.transaction {
            words.forEach(::store)
        }
    }

    private fun store(word: Word) {
        val queries = database.vocabularyQueries
        queries.insertWord(jmdictSequenceNumber = word.jmdictSequenceNumber)
        word.kanjiElements.forEachIndexed { index, element ->
            queries.insertKanjiElement(
                wordJmdictSequenceNumber = word.jmdictSequenceNumber,
                elementIndex = index.toLong(),
                word = element.word
            )
            element.frequencies.forEachIndexed { frequencyIndex, frequency ->
                queries.insertKanjiElementFrequency(
                    wordJmdictSequenceNumber = word.jmdictSequenceNumber,
                    elementIndex = index.toLong(),
                    frequencyIndex = frequencyIndex.toLong(),
                    frequencyType = frequencyType(frequency),
                    frequencyGroup = frequencyGroup(frequency)
                )
            }
        }
        word.readingElements.forEachIndexed { index, element ->
            queries.insertReadingElement(
                wordJmdictSequenceNumber = word.jmdictSequenceNumber,
                elementIndex = index.toLong(),
                reading = element.reading,
                restrictedToKanjiElement = element.restrictedToKanjiElement,
                isIllegalReadingForKanjiElement =
                    if (element.isIllegalReadingForKanjiElement) 1L else 0L
            )
            element.frequencies.forEachIndexed { frequencyIndex, frequency ->
                queries.insertReadingElementFrequency(
                    wordJmdictSequenceNumber = word.jmdictSequenceNumber,
                    elementIndex = index.toLong(),
                    frequencyIndex = frequencyIndex.toLong(),
                    frequencyType = frequencyType(frequency),
                    frequencyGroup = frequencyGroup(frequency)
                )
            }
        }
        word.meaningGroups.forEachIndexed { index, group ->
            queries.insertMeaningGroup(
                wordJmdictSequenceNumber = word.jmdictSequenceNumber,
                groupIndex = index.toLong(),
                meanings = group.meanings,
                iso639LanguageCode = group.iso639LanguageCode,
                fieldName = group.field?.name,
                restrictedToKanjiElement = group.restrictedToKanjiElement,
                restrictedToReadingElement = group.restrictedToReadingElement
            )
        }
    }

    private fun frequencyType(frequency: WordFrequency): String = when (frequency) {
        is WordFrequency.News -> FREQUENCY_NEWS
        is WordFrequency.TenThousandWordsCollection -> FREQUENCY_TEN_THOUSAND
        is WordFrequency.UnlistedCommonWord -> FREQUENCY_UNLISTED_COMMON
        is WordFrequency.CommonLoanword -> FREQUENCY_COMMON_LOANWORD
        WordFrequency.Uncategorized -> FREQUENCY_UNCATEGORIZED
    }

    private fun frequencyGroup(frequency: WordFrequency): Long? = when (frequency) {
        is WordFrequency.News -> frequency.group.group.toLong()
        WordFrequency.TenThousandWordsCollection.FirstGroup -> FREQUENCY_GROUP_FIRST
        WordFrequency.TenThousandWordsCollection.SecondGroup -> FREQUENCY_GROUP_SECOND
        WordFrequency.UnlistedCommonWord.FirstGroup -> FREQUENCY_GROUP_FIRST
        WordFrequency.UnlistedCommonWord.SecondGroup -> FREQUENCY_GROUP_SECOND
        WordFrequency.CommonLoanword.FirstGroup -> FREQUENCY_GROUP_FIRST
        WordFrequency.CommonLoanword.SecondGroup -> FREQUENCY_GROUP_SECOND
        WordFrequency.Uncategorized -> null
    }

    private fun parse(xmlContent: InputStream): List<Word> {
        val factory = XMLInputFactory.newInstance().apply {
            // Unlike KANJIDIC2, JMDICT relies on its internal DTD to define the
            // entity references used within <sense> elements, so DTD support
            // must stay enabled. External entity resolution is neither needed
            // nor desirable and is therefore disabled.
            setProperty(XMLInputFactory.SUPPORT_DTD, true)
            setProperty(XMLInputFactory.IS_SUPPORTING_EXTERNAL_ENTITIES, false)
            // Field information is encoded as DTD entity references (e.g.
            // "&agric;"). Keeping the references unresolved lets the parser
            // surface the entity name, which is the stable field identifier,
            // rather than its human-readable expansion.
            setProperty(XMLInputFactory.IS_REPLACING_ENTITY_REFERENCES, false)
        }

        val reader = factory.createXMLStreamReader(xmlContent)
        return try {
            buildList {
                while (reader.hasNext()) {
                    if (reader.next() == XMLStreamConstants.START_ELEMENT &&
                        reader.localName == "entry"
                    ) {
                        add(parseEntry(reader))
                    }
                }
            }
        } finally {
            reader.close()
        }
    }

    private fun parseEntry(reader: XMLStreamReader): Word {
        var sequenceNumber = 0L
        val kanjiElements = mutableListOf<WordKanjiElement>()
        val readingElements = mutableListOf<WordReadingElement>()
        val meaningGroups = mutableListOf<WordMeaningGroup>()

        while (reader.hasNext()) {
            when (reader.next()) {
                XMLStreamConstants.START_ELEMENT -> when (reader.localName) {
                    "ent_seq" -> sequenceNumber = reader.elementText.trim().toLong()
                    "k_ele" -> kanjiElements.add(parseKanjiElement(reader))
                    "r_ele" -> readingElements.add(parseReadingElement(reader))
                    "sense" -> meaningGroups.add(parseSense(reader))
                }

                XMLStreamConstants.END_ELEMENT ->
                    if (reader.localName == "entry") {
                        return Word(
                            jmdictSequenceNumber = sequenceNumber,
                            kanjiElements = kanjiElements,
                            readingElements = readingElements,
                            meaningGroups = meaningGroups
                        )
                    }
            }
        }

        error("Unterminated <entry> element")
    }

    private fun parseSense(reader: XMLStreamReader): WordMeaningGroup {
        val meanings = mutableListOf<String>()
        var languageCode = DEFAULT_GLOSS_LANGUAGE
        var field: WordField? = null
        var restrictedToKanjiElement: String? = null
        var restrictedToReadingElement: String? = null

        while (reader.hasNext()) {
            when (reader.next()) {
                XMLStreamConstants.START_ELEMENT -> when (reader.localName) {
                    "gloss" -> {
                        languageCode = reader.getAttributeValue(XML_NAMESPACE, "lang")
                            ?: DEFAULT_GLOSS_LANGUAGE
                        meanings.add(reader.elementText.trim())
                    }

                    "field" -> field = parseField(reader)
                    "stagk" ->
                        if (restrictedToKanjiElement == null) {
                            restrictedToKanjiElement = reader.elementText
                        }

                    "stagr" ->
                        if (restrictedToReadingElement == null) {
                            restrictedToReadingElement = reader.elementText
                        }
                }

                XMLStreamConstants.END_ELEMENT ->
                    if (reader.localName == "sense") {
                        return WordMeaningGroup(
                            meanings = meanings,
                            iso639LanguageCode = languageCode,
                            field = field,
                            restrictedToKanjiElement = restrictedToKanjiElement,
                            restrictedToReadingElement = restrictedToReadingElement
                        )
                    }
            }
        }

        error("Unterminated <sense> element")
    }

    private fun parseField(reader: XMLStreamReader): WordField {
        var entityCode: String? = null
        val literal = StringBuilder()

        while (reader.hasNext()) {
            when (reader.next()) {
                XMLStreamConstants.ENTITY_REFERENCE -> entityCode = reader.localName
                XMLStreamConstants.CHARACTERS -> literal.append(reader.text)
                XMLStreamConstants.END_ELEMENT ->
                    if (reader.localName == "field") {
                        val code = entityCode ?: literal.toString().trim()
                        return fieldByJmdictCode[code]
                            ?: error("Unknown field '$code'")
                    }
            }
        }

        error("Unterminated <field> element")
    }

    private fun parseKanjiElement(reader: XMLStreamReader): WordKanjiElement {
        var keb = ""
        val priorities = mutableListOf<String>()

        while (reader.hasNext()) {
            when (reader.next()) {
                XMLStreamConstants.START_ELEMENT -> when (reader.localName) {
                    "keb" -> keb = reader.elementText
                    "ke_pri" -> priorities.add(reader.elementText)
                }

                XMLStreamConstants.END_ELEMENT ->
                    if (reader.localName == "k_ele") {
                        return WordKanjiElement(
                            word = keb,
                            frequencies = frequenciesFromPriorities(priorities)
                        )
                    }
            }
        }

        error("Unterminated <k_ele> element")
    }

    private fun parseReadingElement(reader: XMLStreamReader): WordReadingElement {
        var reb = ""
        val priorities = mutableListOf<String>()
        var restrictedToKanjiElement: String? = null
        var isIllegalReadingForKanjiElement = false

        while (reader.hasNext()) {
            when (reader.next()) {
                XMLStreamConstants.START_ELEMENT -> when (reader.localName) {
                    "reb" -> reb = reader.elementText
                    "re_pri" -> priorities.add(reader.elementText)
                    "re_restr" ->
                        if (restrictedToKanjiElement == null) {
                            restrictedToKanjiElement = reader.elementText
                        }
                    // <re_nokanji> marks a reading that cannot be regarded as a
                    // true reading of the kanji element.
                    "re_nokanji" -> isIllegalReadingForKanjiElement = true
                }

                XMLStreamConstants.END_ELEMENT ->
                    if (reader.localName == "r_ele") {
                        return WordReadingElement(
                            reading = reb,
                            frequencies = frequenciesFromPriorities(priorities),
                            restrictedToKanjiElement = restrictedToKanjiElement,
                            isIllegalReadingForKanjiElement = isIllegalReadingForKanjiElement
                        )
                    }
            }
        }

        error("Unterminated <r_ele> element")
    }

    private fun frequenciesFromPriorities(priorities: List<String>): List<WordFrequency> =
        priorities.mapNotNull(::frequencyFromPriorityCode)

    private fun frequencyFromPriorityCode(code: String): WordFrequency? = when {
        code == "ichi1" -> WordFrequency.TenThousandWordsCollection.FirstGroup
        code == "ichi2" -> WordFrequency.TenThousandWordsCollection.SecondGroup
        code == "spec1" -> WordFrequency.UnlistedCommonWord.FirstGroup
        code == "spec2" -> WordFrequency.UnlistedCommonWord.SecondGroup
        code == "gai1" -> WordFrequency.CommonLoanword.FirstGroup
        code == "gai2" -> WordFrequency.CommonLoanword.SecondGroup
        // news1/news2 merely flag membership in the wordfreq file; the actual
        // ranking is carried by the companion nfxx code, so they contribute no
        // frequency of their own.
        code == "news1" || code == "news2" -> null
        code.startsWith("nf") -> WordFrequency.News(
            WordFrequencyInNewsGroup(
                code.drop(2).toIntOrNull()
                    ?: error("Invalid news frequency code '$code'")
            )
        )

        else -> error("Unknown priority code '$code'")
    }
}

private const val XML_NAMESPACE = "http://www.w3.org/XML/1998/namespace"

// JMDICT defaults the gloss language to English when the xml:lang attribute is
// absent, expressed here with its ISO 639-2/B code.
private const val DEFAULT_GLOSS_LANGUAGE = "eng"

// The DTD entity codes JMDICT uses within <field>, in the same order as the
// [WordField] entries they map to.
private val jmdictFieldCodes = listOf(
    "agric", "anat", "archeol", "archit", "art", "astron", "audvid", "aviat",
    "baseb", "biochem", "biol", "bot", "boxing", "Buddh", "bus", "cards",
    "chem", "chmyth", "Christn", "civeng", "cloth", "comp", "cryst", "dent",
    "ecol", "econ", "elec", "electr", "embryo", "engr", "ent", "figskt",
    "film", "finc", "fish", "food", "gardn", "genet", "geogr", "geol", "geom",
    "go", "golf", "gramm", "grmyth", "hanaf", "horse", "internet", "jpmyth",
    "kabuki", "law", "ling", "logic", "MA", "mahj", "manga", "math", "mech",
    "med", "met", "mil", "min", "mining", "motor", "music", "noh", "ornith",
    "paleo", "pathol", "pharm", "phil", "photo", "physics", "physiol",
    "politics", "print", "prowres", "psy", "psyanal", "psych", "rail",
    "rommyth", "Shinto", "shogi", "ski", "sports", "stat", "stockm", "sumo",
    "surg", "telec", "tradem", "tv", "vet", "vidg", "zool"
)

private val fieldByJmdictCode: Map<String, WordField> = jmdictFieldCodes
    .also { require(it.size == WordField.entries.size) }
    .zip(WordField.entries)
    .toMap()
