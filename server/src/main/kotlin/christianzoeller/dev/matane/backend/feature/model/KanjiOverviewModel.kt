package christianzoeller.dev.matane.backend.feature.model

import kotlinx.serialization.Serializable

@Serializable
internal data class KanjiOverviewModel(
    /**
     * The literal of the kanji.
     */
    val literal: String,

    /**
     * The meanings of the kanji in the user's preferred language or the
     * fallback language.
     */
    val meanings: List<String>,

    /**
     * The onyomi readings of the kanji. Might be missing, but then [kunyomi]
     * should be available.
     */
    val onyomi: List<String>? = null,

    /**
     * The kunyomi readings of the kanji. Might be missing, but then [onyomi]
     * should be available.
     */
    val kunyomi: List<String>? = null,

    /**
     * A context-specific label for the kanji. For example, if the kanji is
     * given in a list of most frequent kanji, it could be the kanji's ranking.
     * Should be localized for the user's preferred language.
     */
    val context: String? = null
)
