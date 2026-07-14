package christianzoeller.dev.matane.backend.feature.serializer

import christianzoeller.dev.matane.backend.model.domain.KanjiMeaning
import christianzoeller.dev.matane.backend.model.domain.KanjiReadingMeaningGroup
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder

@Serializable
private data class KanjiReadingMeaningGroupSurrogate(
    val meanings: List<KanjiMeaningSurrogate>,
    val onyomi: List<String>,
    val kunyomi: List<String>
) {
    constructor(kanjiReadingMeaningGroup: KanjiReadingMeaningGroup) : this(
        meanings = kanjiReadingMeaningGroup.meanings.map { kanjiMeaning ->
            KanjiMeaningSurrogate(kanjiMeaning)
        },
        onyomi = kanjiReadingMeaningGroup.onyomi,
        kunyomi = kanjiReadingMeaningGroup.kunyomi
    )

    fun toKanjiReadingMeaningGroup(): KanjiReadingMeaningGroup {
        return KanjiReadingMeaningGroup(
            meanings = meanings.map { it.toKanjiMeaning() },
            onyomi = onyomi,
            kunyomi = kunyomi
        )
    }
}

@Serializable
private data class KanjiMeaningSurrogate(
    val meaning: String,
    val iso639LanguageCode: String
) {
    constructor(kanjiMeaning: KanjiMeaning) : this(
        meaning = kanjiMeaning.meaning,
        iso639LanguageCode = kanjiMeaning.iso639LanguageCode
    )

    fun toKanjiMeaning(): KanjiMeaning {
        return KanjiMeaning(
            meaning = meaning,
            iso639LanguageCode = iso639LanguageCode
        )
    }
}

object KanjiReadingMeaningGroupSerializer : KSerializer<KanjiReadingMeaningGroup> {
    override val descriptor: SerialDescriptor = KanjiReadingMeaningGroupSurrogate
        .serializer()
        .descriptor

    override fun serialize(encoder: Encoder, value: KanjiReadingMeaningGroup) {
        val surrogate = KanjiReadingMeaningGroupSurrogate(value)

        encoder.encodeSerializableValue(
            serializer = KanjiReadingMeaningGroupSurrogate.serializer(),
            value = surrogate
        )
    }

    override fun deserialize(decoder: Decoder): KanjiReadingMeaningGroup {
        val surrogate = decoder.decodeSerializableValue(
            deserializer = KanjiReadingMeaningGroupSurrogate.serializer()
        )

        return surrogate.toKanjiReadingMeaningGroup()
    }
}
