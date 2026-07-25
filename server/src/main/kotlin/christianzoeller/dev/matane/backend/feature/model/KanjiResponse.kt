package christianzoeller.dev.matane.backend.feature.model

import christianzoeller.dev.matane.backend.model.domain.KanjiReadingMeaningGroup
import kotlinx.serialization.Contextual
import kotlinx.serialization.Serializable

@Serializable
internal data class KanjiResponse(
    val literal: String,
    val strokeCount: Int,
    val taughtInGrade: Int? = null,
    val isJouyou: Boolean = false,
    val isJinmeiyou: Boolean = false,
    val isJouyouVariant: Boolean = false,
    val groups: List<@Contextual KanjiReadingMeaningGroup>,
    val nanori: List<String>? = null
)
