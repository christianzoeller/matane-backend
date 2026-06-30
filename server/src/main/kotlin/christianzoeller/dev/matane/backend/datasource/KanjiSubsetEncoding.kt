package christianzoeller.dev.matane.backend.datasource

import christianzoeller.dev.matane.backend.model.domain.KanjiSubset

/**
 * Discriminator values used to persist a [KanjiSubset] in the
 * `kanji.subsetType` column.
 */
internal const val SUBSET_KYOUIKU = "kyouiku"
internal const val SUBSET_JOUYOU = "jouyou"
internal const val SUBSET_JINMEIYOU = "jinmeiyou"
internal const val SUBSET_UNCATEGORIZED = "uncategorized"
