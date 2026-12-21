package ec


interface Quest {
    fun part1(input: String): Answer
    fun part2(input: String): Answer
    fun part3(input: String): Answer
}

enum class Part(val number: Int) {
    One(1),
    Two(2),
    Three(3);

    companion object {
        fun of(text: String): Part? = entries.firstOrNull { "${it.number}" == text }
    }
}

sealed interface Answer {
    data class Num(val value: Long) : Answer {
        override fun toString() = "$value"
    }

    data class Text(val value: String) : Answer {
        override fun toString() = value
    }
}

fun Answer(value: Int): Answer = Answer.Num(value.toLong())
fun Answer(value: Long): Answer = Answer.Num(value)
fun Answer(value: String): Answer = Answer.Text(value)


fun String.trimmedLines(): List<String> = trim().lineSequence().toList()

fun String.blocks(): List<String> = trim().split(Regex("""\R\s*\R"""))

fun String.ints(): List<Int> = NUMBER.findAll(this).map { it.value.toInt() }.toList()

fun String.longs(): List<Long> = NUMBER.findAll(this).map { it.value.toLong() }.toList()

private val NUMBER = Regex("""-?\d+""")
