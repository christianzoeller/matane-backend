package christianzoeller.dev.matane.backend.conventions.extensions

import com.lemonappdev.konsist.api.Konsist

fun Konsist.defaultScope() =
    this.scopeFromProduction()
        .slice { file -> !file.path.contains(".idea") }