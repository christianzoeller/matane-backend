package christianzoeller.dev.matane.backend.model.domain

@JvmInline
value class WordFrequencyInNewsGroup(val group: Int) {
    init {
        require(group in 1..48)
    }
}