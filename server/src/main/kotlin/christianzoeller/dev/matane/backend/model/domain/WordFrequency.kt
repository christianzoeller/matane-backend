package christianzoeller.dev.matane.backend.model.domain

sealed interface WordFrequency {
    data class News(val group: WordFrequencyInNewsGroup) : WordFrequency

    enum class TenThousandWordsCollection : WordFrequency {
        FirstGroup,
        SecondGroup
    }

    enum class UnlistedCommonWord : WordFrequency {
        FirstGroup,
        SecondGroup
    }

    enum class CommonLoanword : WordFrequency {
        FirstGroup,
        SecondGroup
    }

    object Uncategorized : WordFrequency
}