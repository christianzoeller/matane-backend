package christianzoeller.dev.matane.backend.feature.model

import kotlinx.serialization.Serializable

@Serializable
internal data class SearchResultsResponse(
    val searchTerm: String,
    val words: List<WordOverviewModel>,
    val kanjiContainedInSearch: List<KanjiOverviewModel>? = null
)
