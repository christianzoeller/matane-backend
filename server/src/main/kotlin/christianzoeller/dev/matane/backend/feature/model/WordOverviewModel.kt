package christianzoeller.dev.matane.backend.feature.model

import kotlinx.serialization.Serializable

@Serializable
internal data class WordOverviewModel(
    /**
     * The sequence number of this word in the context of JMdict. Serves as an
     * unique ID.
     */
    val jmdictSequenceNumber: Long,

    /**
     * The actual word. Note that this might be only the first version of the
     * word in case there are multiple versions.
     */
    val word: String,

    /**
     * Other versions of the word. Might be missing in case there none.
     */
    val otherVersions: List<String>? = null,

    /**
     * The readings of the word. Might be missing in case the word has no kanji
     * element and is written in kana only.
     */
    val readings: List<String>? = null,

    /**
     * The meanings of the word in the user's preferred language or the
     *  fallback language.
     */
    val meanings: List<String>,

    /**
     *  A relative priority of the word. For example, if the word is part of a
     * list of words ordered by the JLPT level, this could be the JLPT level.
     */
    val priority: String? = null
)
