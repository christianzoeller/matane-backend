package christianzoeller.dev.matane.backend.datasource

import christianzoeller.dev.matane.backend.model.domain.WordFrequency

/**
 * Discriminator values used to persist a [WordFrequency] in the
 * `frequencyType` columns.
 */
internal const val FREQUENCY_NEWS = "news"
internal const val FREQUENCY_TEN_THOUSAND = "tenThousand"
internal const val FREQUENCY_UNLISTED_COMMON = "unlistedCommon"
internal const val FREQUENCY_COMMON_LOANWORD = "commonLoanword"
internal const val FREQUENCY_UNCATEGORIZED = "uncategorized"

/**
 * Values used to persist which of the two groups a two-group [WordFrequency]
 * belongs to in the `frequencyGroup` columns.
 */
internal const val FREQUENCY_GROUP_FIRST = 1L
internal const val FREQUENCY_GROUP_SECOND = 2L
