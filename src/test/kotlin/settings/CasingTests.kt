package settings

import org.junit.Assert
import org.junit.Test

const val CAMEL_CASE_STRING = "hiThisIsYourCoolString"
const val PASCAL_CASE_STRING = "HiThisIsYourCoolString"
const val SNAKE_CASE_STRING = "hi_this_is_your_cool_string"
const val KEBAB_CASE_STRING = "hi-this-is-your-cool-string"

val CASE_TESTS: Map<Casing, String> = mapOf(
    Pair(Casing.CAMEL_CASE, CAMEL_CASE_STRING),
    Pair(Casing.PASCAL_CASE, PASCAL_CASE_STRING),
    Pair(Casing.SNAKE_CASE, SNAKE_CASE_STRING),
    Pair(Casing.KEBAB_CASE, KEBAB_CASE_STRING)
)

class CasingTests {
    fun doCasingTest(casing: Casing, expectedOutput: String) {
        CASE_TESTS.forEach {
            val actual = casing.applyCasing(it.value)
            Assert.assertEquals("Expected $SNAKE_CASE_STRING but got $actual for casing ${it.key}->$casing", expectedOutput, actual)
        }
    }

    @Test
    fun normalizeTest() {
        CASE_TESTS.forEach {
            val actual = Casing.normalizeToSnakeCase(it.value)
            Assert.assertEquals("Expected $SNAKE_CASE_STRING but got $actual for casing ${it.key}", SNAKE_CASE_STRING, actual)
        }
    }

    @Test
    fun toCamelCaseTest() = doCasingTest(Casing.CAMEL_CASE, CAMEL_CASE_STRING)

    @Test
    fun toPascalCaseTest() = doCasingTest(Casing.PASCAL_CASE, PASCAL_CASE_STRING)

    @Test
    fun toSnakeCaseTest() = doCasingTest(Casing.SNAKE_CASE, SNAKE_CASE_STRING)

    @Test
    fun toKebabCaseTest() = doCasingTest(Casing.KEBAB_CASE, KEBAB_CASE_STRING)
}