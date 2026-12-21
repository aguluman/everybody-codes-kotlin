package ec.y2025

import ec.Answer
import ec.Quest
import ec.trimmedLines

class Quest11 : Quest {

    override fun part1(input: String): Answer = Answer(checksumAfter(input, rounds = 10))

    override fun part2(input: String): Answer = Answer(roundsToBalance(input))

    override fun part3(input: String): Answer = Answer(roundsToBalance(input))

    internal fun checksumAfter(input: String, rounds: Int): Long {
        require(rounds >= 0) { "a flight cannot have $rounds rounds" }
        val start = Flock.parse(input)
        return (sequenceOf(start) + start.rounds()).take(rounds + 1).last().checksum
    }

    internal fun roundsToBalance(input: String): Long = Flock.parse(input).roundsToBalance()

    internal fun simulatedRounds(input: String): Long = Flock.parse(input).rounds().count().toLong()

    private enum class Phase(private val forward: Boolean) {
        Spread(forward = true),

        Settle(forward = false);

        fun round(birds: List<Long>): List<Long> {
            val after = birds.toMutableList()
            for (column in 0..<after.lastIndex) {
                val [from, to] = if (forward) column to column + 1 else column + 1 to column
                if (after[from] > after[to]) {
                    after[from]--
                    after[to]++
                }
            }
            return after
        }

        fun rounds(from: List<Long>): Sequence<List<Long>> =
            generateSequence(from) { before -> round(before).takeIf { it != before } }.drop(1)
    }

    @ConsistentCopyVisibility
    private data class Flock private constructor(private val birds: List<Long>) {

        val checksum: Long get() = birds.withIndex().sumOf { [column, count] -> (column + 1L) * count }

        fun rounds(): Sequence<Flock> = sequence {
            var current = birds
            for (phase in Phase.entries) {
                for (after in phase.rounds(current)) {
                    current = after
                    yield(Flock(after))
                }
            }
        }

        fun roundsToBalance(): Long {
            var sorted = birds
            var spread = 0L
            for (after in Phase.Spread.rounds(birds)) {
                sorted = after
                spread++
            }
            val mean = sorted.sum() / sorted.size
            val settle = sorted.sumOf { (mean - it).coerceAtLeast(0) }
            return spread + settle
        }

        companion object {
            fun parse(input: String): Flock {
                val birds = input.trimmedLines().map { line ->
                    line.trim().toLongOrNull()?.takeIf { it >= 0 }
                        ?: throw IllegalArgumentException("expected a count of ducks, got '$line'")
                }
                require(birds.isNotEmpty()) { "a flock needs at least one column" }
                require(birds.sum() % birds.size == 0L) {
                    "${birds.sum()} ducks cannot be shared evenly across ${birds.size} columns"
                }
                return Flock(birds)
            }
        }
    }
}