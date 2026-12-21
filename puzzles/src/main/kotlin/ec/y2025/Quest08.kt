package ec.y2025

import ec.Answer
import ec.Quest
import ec.ints

class Quest08 : Quest {

    override fun part1(input: String): Answer = Answer(throughCentre(input, nails = 32))

    override fun part2(input: String): Answer = Answer(knots(input, nails = 256))

    override fun part3(input: String): Answer = Answer(bestCut(input, nails = 256))

    internal fun throughCentre(input: String, nails: Int): Int {
        require(nails % 2 == 0) { "only an even number of nails has opposite pairs, got $nails" }
        return Art.parse(input, nails).threads.count { it.span == nails / 2 }
    }

    internal fun knots(input: String, nails: Int): Long {
        val threads = Art.parse(input, nails).threads
        return threads.indices.sumOf { i -> (0 until i).count { j -> threads[i] crosses threads[j] }.toLong() }
    }

    internal fun bestCut(input: String, nails: Int): Int {
        val threads = Art.parse(input, nails).threads
        return Thread.allBetween(nails).maxOf { strike ->
            threads.count { it == strike || it crosses strike }
        }
    }

    @ConsistentCopyVisibility
    private data class Thread private constructor(val low: Int, val high: Int) {

        val span: Int get() = high - low

        infix fun crosses(other: Thread): Boolean =
            other.low != low && other.low != high && other.high != low && other.high != high &&
                    (other.low in low..high) != (other.high in low..high)

        companion object {
            fun between(a: Int, b: Int): Thread {
                require(a != b) { "a thread needs two different nails, got $a twice" }
                return Thread(minOf(a, b), maxOf(a, b))
            }

            fun allBetween(nails: Int): Sequence<Thread> = sequence {
                for (low in 1..nails) for (high in low + 1..nails) yield(Thread(low, high))
            }
        }
    }

    private class Art private constructor(val threads: List<Thread>) {
        companion object {
            fun parse(input: String, nails: Int): Art {
                val walk = input.ints()
                require(walk.size >= 2) { "a walk needs at least two nails, got ${walk.size}" }
                walk.firstOrNull { it !in 1..nails }?.let {
                    throw IllegalArgumentException("nail $it is not on a circle of $nails")
                }
                return Art(walk.zipWithNext(Thread::between))
            }
        }
    }
}
