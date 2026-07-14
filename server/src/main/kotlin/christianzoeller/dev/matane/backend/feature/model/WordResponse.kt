package christianzoeller.dev.matane.backend.feature.model

import christianzoeller.dev.matane.backend.model.domain.WordMeaningGroup
import kotlinx.serialization.Contextual
import kotlinx.serialization.Serializable

@Serializable
internal data class WordResponse(
    val jmdictSequenceNumber: Long,
    val kanjiElements: List<String>? = null,
    val readingElements: List<WordReadingElementModel>,
    val meaningGroups: List<@Contextual WordMeaningGroup>,
    val commonWord: Boolean = false
)

@Serializable
internal data class WordReadingElementModel(
    val reading: String,
    val restrictedToKanjiElement: String? = null,
    val isIllegalReadingForKanjiElement: Boolean = false
)
