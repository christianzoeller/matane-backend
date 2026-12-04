package christianzoeller.dev.matane.backend.feature.model

import kotlinx.serialization.Serializable

@Serializable
internal data class KanjiContainingRadicalsResponse(
    val radicals: List<String>,
    val kanji: List<String>
)
