package settings

enum class Casing(val caseName: String, val nameWithCasing: String, private val casingApplier: (String) -> String) {
    CAMEL_CASE("Camel Case", "camelCase", { input ->
        val res = StringBuilder(input.length)

        var shouldSkipNext = false
        input.forEachIndexed { index, char ->
            if (shouldSkipNext) {
                shouldSkipNext = false
            } else if (char == '_') {
                if (index < input.length) {
                    res.append(input[index + 1].uppercase())
                    shouldSkipNext = true
                }
            } else {
                res.append(char)
            }
        }

        res.toString()
    }),
    SNAKE_CASE("Snake Case", "snake_case", { it }),
    KEBAB_CASE("Kebak Case", "kebab-case", { it.replace("_", "-") }),
    PASCAL_CASE("Pascal Case", "PascalCase", {
        val camelCaseRes = CAMEL_CASE.applyCasingRaw(it)
        camelCaseRes.first().uppercase() + camelCaseRes.slice(1..<camelCaseRes.length)
    });

    companion object {
        fun normalizeToSnakeCase(input: String): String {
            val res = StringBuilder(input.length)
            input.forEachIndexed { index, char ->
                if (char == '-') {
                    res.append("_")
                } else if (char.isUpperCase()) {
                    if (index > 0)
                        res.append("_")

                    res.append(char.lowercase())
                } else {
                    res.append(char)
                }
            }

            return res.toString()
        }
    }

    override fun toString(): String = this.nameWithCasing

    fun applyCasing(input: String): String =
        this.casingApplier(normalizeToSnakeCase(input))

    fun applyCasingRaw(input: String) = this.casingApplier(input)
}