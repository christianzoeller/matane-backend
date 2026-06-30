package christianzoeller.dev.matane.backend.model.domain

@JvmInline
value class KyouikuGrade(val grade: Int) {
    init {
        require(grade in 1..6)
    }
}