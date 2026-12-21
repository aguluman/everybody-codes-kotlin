package ec.y2025

import ec.Answer
import ec.Quest
import ec.trimmedLines

class Quest12 : Quest {

    override fun part1(input: String): Answer {
        val clearing = Clearing.parse(input)
        return Answer(clearing.burned(from = setOf(clearing.topLeft)).size)
    }

    override fun part2(input: String): Answer {
        val clearing = Clearing.parse(input)
        return Answer(clearing.burned(from = setOf(clearing.topLeft, clearing.bottomRight)).size)
    }

    override fun part3(input: String): Answer {
        val clearing = Clearing.parse(input)
        val destroyed = mutableSetOf<Barrel>()
        repeat(FIREBALLS) { destroyed += clearing.bestStrike(standing = { it !in destroyed }) }
        return Answer(destroyed.size)
    }

    private companion object {
        const val FIREBALLS = 3
    }

    private data class Barrel(val row: Int, val column: Int) {
        fun neighbours(): List<Barrel> =
            listOf(Barrel(row - 1, column), Barrel(row + 1, column), Barrel(row, column - 1), Barrel(row, column + 1))
    }

    private class Clearing private constructor(private val sizes: List<String>) {

        operator fun contains(barrel: Barrel): Boolean =
            barrel.row in sizes.indices && barrel.column in sizes[barrel.row].indices

        private fun size(barrel: Barrel): Char = sizes[barrel.row][barrel.column]

        val topLeft = Barrel(0, 0)
        val bottomRight: Barrel get() = Barrel(sizes.lastIndex, sizes.first().lastIndex)

        fun barrels(): Sequence<Barrel> =
            sizes.indices.asSequence().flatMap { row -> sizes[row].indices.map { Barrel(row, it) } }

        fun bestStrike(standing: (Barrel) -> Boolean): Set<Barrel> {
            var best = emptySet<Barrel>()
            val tried = mutableSetOf<Barrel>()
            for (barrel in barrels()) {
                if (!standing(barrel) || barrel in tried) continue
                val strike = burned(from = setOf(barrel), standing = standing)
                tried += strike
                if (strike.size > best.size) best = strike
            }
            return best
        }

        fun burned(from: Set<Barrel>, standing: (Barrel) -> Boolean = { true }): Set<Barrel> {
            val burned = from.toMutableSet()
            val burning = ArrayDeque(from)
            while (burning.isNotEmpty()) {
                val barrel = burning.removeFirst()
                for (next in barrel.neighbours()) {
                    if (next in this && standing(next) && size(next) <= size(barrel) && burned.add(next)) {
                        burning.addLast(next)
                    }
                }
            }
            return burned
        }

        companion object {
            fun parse(input: String): Clearing {
                val rows = input.trimmedLines().map(String::trim)
                require(rows.first().isNotEmpty()) { "a clearing needs at least one barrel" }
                require(rows.all { it.length == rows.first().length }) {
                    "every row must be ${rows.first().length} barrels wide"
                }
                rows.forEachIndexed { row, line ->
                    line.firstOrNull { it !in '0'..'9' }?.let {
                        throw IllegalArgumentException("barrel sizes are 0 to 9, got '$it' in row $row")
                    }
                }
                return Clearing(rows)
            }
        }
    }
}