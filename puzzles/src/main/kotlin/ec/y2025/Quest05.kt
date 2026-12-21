package ec.y2025

import ec.Answer
import ec.Quest
import ec.trimmedLines

class Quest05 : Quest {

    override fun part1(input: String): Answer = Answer(
        Sword.parse(
            input.trimmedLines().single()
        ).fishbone.quality
    )

    override fun part2(input: String): Answer {
        val qualities = input.trimmedLines().map { Sword.parse(it).fishbone.quality }
        return Answer(qualities.max() - qualities.min())
    }

    override fun part3(input: String): Answer {
        val sorted = input.trimmedLines()
            .map(Sword::parse)
            .sortedWith(Sword.BEST_FIRST)
        return Answer(sorted.withIndex().sumOf { [i, sword] -> (i + 1) * sword.id })
    }

    private class Sword private constructor(val id: Long, numbers: List<Long>) {

        val fishbone: Fishbone = Fishbone.build(numbers)

        companion object {
            private val WORST_FIRST: Comparator<Sword> =
                compareBy<Sword> { it.fishbone.quality }
                    .then { a, b -> Fishbone.compareLevels(a.fishbone, b.fishbone) }
                    .thenBy { it.id }

            val BEST_FIRST: Comparator<Sword> = WORST_FIRST.reversed()

            fun parse(line: String): Sword {
                val id = line.substringBefore(':', missingDelimiterValue = "").trim().toLongOrNull()
                require(id != null) { "expected 'id:numbers', got '$line'" }
                val numbers = line.substringAfter(':').split(',').map { token ->
                    token.trim().toLongOrNull()?.takeIf { it >= 0 }
                        ?: throw IllegalArgumentException("bad number: '$token'")
                }
                return Sword(id, numbers)
            }
        }
    }

    private class Fishbone private constructor(val segments: List<Segment>) {

        class Segment(val left: Long?, val spine: Long, val right: Long?) {
            fun accepts(n: Long): Boolean = (n < spine && left == null) || (n > spine && right == null)
            fun with(n: Long): Segment = if (n < spine) Segment(n, spine, right) else Segment(left, spine, n)

            val level: Long get() = listOfNotNull(left, spine, right).joinToString("").toLong()
        }

        val quality: Long get() = segments.joinToString("") { "${it.spine}" }.toLong()

        val levels: List<Long> = segments.map(Segment::level)

        companion object {
            fun build(numbers: List<Long>): Fishbone {
                require(numbers.isNotEmpty()) { "a sword needs at least one number" }
                val segments = mutableListOf<Segment>()
                for (n in numbers) {
                    val at = segments.indexOfFirst { it.accepts(n) }
                    if (at < 0) segments += Segment(null, n, null) else segments[at] = segments[at].with(n)
                }
                return Fishbone(segments)
            }

            fun compareLevels(a: Fishbone, b: Fishbone): Int =
                a.levels.zip(b.levels).firstNotNullOfOrNull { [x, y] -> x.compareTo(y).takeIf { it != 0 } } ?: 0
        }
    }
}