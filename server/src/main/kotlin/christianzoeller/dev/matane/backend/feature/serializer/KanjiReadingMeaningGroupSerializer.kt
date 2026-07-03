package christianzoeller.dev.matane.backend.feature.serializer

import christianzoeller.dev.matane.backend.model.domain.KanjiReadingMeaningGroup
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder

@Serializable
private data class KanjiReadingMeaningGroupSurrogate(
    val meanings: List<String>,
    val onyomi: List<String>,
    val kunyomi: List<String>
)

object KanjiReadingMeaningGroupSerializer : KSerializer<KanjiReadingMeaningGroup> {
    override val descriptor: SerialDescriptor = KanjiReadingMeaningGroupSurrogate
        .serializer()
        .descriptor

    override fun serialize(encoder: Encoder, value: KanjiReadingMeaningGroup) {
        val surrogate = KanjiReadingMeaningGroupSurrogate(
            meanings = value.meanings,
            onyomi = value.onyomi,
            kunyomi = value.kunyomi
        )

        encoder.encodeSerializableValue(
            serializer = KanjiReadingMeaningGroupSurrogate.serializer(),
            value = surrogate
        )
    }

    override fun deserialize(decoder: Decoder): KanjiReadingMeaningGroup {
        val surrogate = decoder.decodeSerializableValue(
            deserializer = KanjiReadingMeaningGroupSurrogate.serializer()
        )

        return KanjiReadingMeaningGroup(
            meanings = surrogate.meanings,
            onyomi = surrogate.onyomi,
            kunyomi = surrogate.kunyomi
        )
    }
}