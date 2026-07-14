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
)

object WordMeaningGroupSerializer : KSerializer<WordMeaningGroup> {
    override val descriptor: SerialDescriptor = WordMeaningGroupSurrogate
        .serializer()
        .descriptor

    override fun serialize(encoder: Encoder, value: WordMeaningGroup) {
        val surrogate = WordMeaningGroupSurrogate(
            meanings = value.meanings,
            iso639LanguageCode = value.iso639LanguageCode,
            field = value.field?.name?.lowercase(),
            restrictedToKanjiElement = value.restrictedToKanjiElement,
            restrictedToReadingElement = value.restrictedToReadingElement
        )

        encoder.encodeSerializableValue(
            serializer = WordMeaningGroupSurrogate.serializer(),
            value = surrogate
        )
    }

    override fun deserialize(decoder: Decoder): WordMeaningGroup {
        val surrogate = decoder.decodeSerializableValue(
            deserializer = WordMeaningGroupSurrogate.serializer()
        )

        return WordMeaningGroup(
            meanings = surrogate.meanings,
            iso639LanguageCode = surrogate.iso639LanguageCode,
            field = WordField.entries.find { it.name.lowercase() == surrogate.field },
            restrictedToKanjiElement = surrogate.restrictedToKanjiElement,
            restrictedToReadingElement = surrogate.restrictedToReadingElement
        )
    }
}
