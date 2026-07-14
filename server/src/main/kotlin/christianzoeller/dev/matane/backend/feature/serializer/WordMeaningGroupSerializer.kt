package christianzoeller.dev.matane.backend.feature.serializer

import christianzoeller.dev.matane.backend.model.domain.WordField
import christianzoeller.dev.matane.backend.model.domain.WordMeaningGroup
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder

@Serializable
private data class WordMeaningGroupSurrogate(
    val meanings: List<String>,
    val iso639LanguageCode: String,
    val field: String?,
    val restrictedToKanjiElement: String?,
    val restrictedToReadingElement: String?
) {
    constructor(wordMeaningGroup: WordMeaningGroup) : this(
        meanings = wordMeaningGroup.meanings,
        iso639LanguageCode = wordMeaningGroup.iso639LanguageCode,
        field = wordMeaningGroup.field?.name?.lowercase(),
        restrictedToKanjiElement = wordMeaningGroup.restrictedToKanjiElement,
        restrictedToReadingElement = wordMeaningGroup.restrictedToReadingElement
    )

    fun toWordMeaningGroup(): WordMeaningGroup {
        return WordMeaningGroup(
            meanings = meanings,
            iso639LanguageCode = iso639LanguageCode,
            field = WordField.entries.find { it.name.lowercase() == field },
            restrictedToKanjiElement = restrictedToKanjiElement,
            restrictedToReadingElement = restrictedToReadingElement
        )
    }
}

object WordMeaningGroupSerializer : KSerializer<WordMeaningGroup> {
    override val descriptor: SerialDescriptor = WordMeaningGroupSurrogate
        .serializer()
        .descriptor

    override fun serialize(encoder: Encoder, value: WordMeaningGroup) {
        val surrogate = WordMeaningGroupSurrogate(value)

        encoder.encodeSerializableValue(
            serializer = WordMeaningGroupSurrogate.serializer(),
            value = surrogate
        )
    }

    override fun deserialize(decoder: Decoder): WordMeaningGroup {
        val surrogate = decoder.decodeSerializableValue(
            deserializer = WordMeaningGroupSurrogate.serializer()
        )

        return surrogate.toWordMeaningGroup()
    }
}
