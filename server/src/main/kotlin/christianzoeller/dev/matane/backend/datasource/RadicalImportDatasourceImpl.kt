package christianzoeller.dev.matane.backend.datasource

import java.io.InputStream

class RadicalImportDatasourceImpl : RadicalImportDatasource {
    private val database = DictionaryDatabaseProvider.database

    // Some radicals have no dedicated character in JIS X 0208 and are
    // represented by a kanji containing them instead. The KRADFILE header maps
    // those substitutes to the actual radical, so we keep the mapping around to
    // apply it while parsing the RADKFILE.
    private var radicalSubstitutions: Map<String, String> = emptyMap()

    // Lines mapping a substitute to a radical look like "# 邦 U+2ECF".
    private val substitutionRegex = Regex("""^#\s+(\S+)\s+U\+([0-9A-Fa-f]+)\s*$""")
    private val whitespaceRegex = Regex("""\s+""")

    // Lines belonging to a radical hold nothing but the kanji themselves, so
    // anything else means the section structure is not what we expect - most
    // likely a radical header that lost its leading '$'.
    private val kanjiLineRegex = Regex("""^[^\p{ASCII}]+$""")

    override fun importFromKradfile(fileContent: InputStream) {
        radicalSubstitutions = parseRadicalSubstitutions(fileContent)
    }

    override fun importFromRadkfile(fileContent: InputStream) {
        fileContent.bufferedReader().useLines { lines ->
            database.transaction {
                var literal: String? = null
                var strokeCount = 0
                val kanjiLiterals = mutableListOf<String>()

                fun storeCurrentRadical() {
                    val currentLiteral = literal ?: return
                    require(kanjiLiterals.isNotEmpty()) {
                        "Radical '$currentLiteral' is not associated with any kanji"
                    }
                    database.radicalQueries.insertRadical(
                        literal = currentLiteral,
                        strokeCount = strokeCount.toLong(),
                        numberOfKanji = kanjiLiterals.size.toLong(),
                        kanjiLiterals = kanjiLiterals.toList()
                    )
                    kanjiLiterals.clear()
                }

                lines.forEach { line ->
                    when {
                        line.isBlank() || line.startsWith("#") -> Unit
                        line.startsWith("$") -> {
                            storeCurrentRadical()
                            val tokens = line.removePrefix("$").trim().split(whitespaceRegex)
                            val parsedLiteral = tokens[0]
                            require(parsedLiteral.isNotEmpty()) {
                                "Radical header '$line' is missing a literal"
                            }
                            literal = radicalSubstitutions[parsedLiteral] ?: parsedLiteral
                            strokeCount = requireNotNull(
                                tokens.getOrNull(1)?.toIntOrNull()?.takeIf { it > 0 }
                            ) {
                                "Radical '$parsedLiteral' is missing a valid stroke count"
                            }
                        }

                        else -> {
                            val trimmedLine = line.trim()
                            requireNotNull(literal) {
                                "Kanji line '$trimmedLine' does not belong to any radical"
                            }
                            require(kanjiLineRegex.matches(trimmedLine)) {
                                "Kanji line '$trimmedLine' contains unexpected characters"
                            }
                            kanjiLiterals.addAll(trimmedLine.map(Char::toString))
                        }
                    }
                }
                storeCurrentRadical()
            }
        }
    }

    private fun parseRadicalSubstitutions(fileContent: InputStream): Map<String, String> =
        fileContent.bufferedReader().useLines { lines ->
            lines.mapNotNull { line ->
                substitutionRegex.matchEntire(line)?.let { match ->
                    val substitute = match.groupValues[1]
                    val codePoint = match.groupValues[2].toInt(radix = 16)
                    substitute to String(Character.toChars(codePoint))
                }
            }.toMap()
        }
}
