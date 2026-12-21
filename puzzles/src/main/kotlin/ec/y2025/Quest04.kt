package ec.y2025

import ec.Answer
import ec.Quest
import ec.trimmedLines

class Quest04 : Quest {
    override fun part1(input: String): Answer = Answer(lastGearTurns(input, firstTurns = 2025))

    override fun part2(input: String): Answer {
        val ratio = Train.parse(input).ratio()
        return Answer(Math.ceilDiv(Math.multiplyExact(TARGET, ratio.den), ratio.num))
    }

    override fun part3(input: String): Answer = Answer(lastGearTurns(input, firstTurns = 100))

    private fun lastGearTurns(input: String, firstTurns: Long): Long {
        val ratio = Train.parse(input).ratio()
        return Math.multiplyExact(firstTurns, ratio.num) / ratio.den
    }

    class Ratio private constructor(val num: Long, val den: Long) {
        fun mesh(driver: Long, driven: Long): Ratio {
            val g = gcd(driver, driven)
            val dr = driver / g
            val dn = driven / g
            val a = gcd(num, dn)
            val b = gcd(dr, den)
            return Ratio(Math.multiplyExact(num / a, dr / b), Math.multiplyExact(den / b, dn / a))
        }

        companion object {
            val ONE = Ratio(1, 1)
        }
    }

    class Train private constructor(val first: Long, val shafts: List<Shaft>, val last: Long) {
        data class Shaft(val driven: Long, val driver: Long)

        fun ratio(): Ratio {
            val [driver, ratio] = shafts.fold(first to Ratio.ONE) { [driver, ratio], (val driven, val driver1 = driver) ->
                driver1 to ratio.mesh(driver, driven)
            }
            return ratio.mesh(driver, last)
        }

        companion object {
            fun parse(input: String): Train {
                val lines = input.trimmedLines().map(String::trim)
                require(lines.size >= 2) { "a gear train needs at least two gears" }
                return Train(teeth(lines.first()), lines.subList(1, lines.size - 1).map(::shaft), teeth(lines.last()))
            }

            private fun teeth(text: String): Long {
                val digits = text.trim()
                val n = if (digits.isNotEmpty() && digits.all { it in '0'..'9' }) digits.toLongOrNull() else null
                require(n != null && n > 0) { "not a gear: '$digits'" }
                return n
            }

            private fun shaft(line: String): Shaft {
                val pipe = line.indexOf('|')
                if (pipe < 0) return teeth(line).let { Shaft(driven = it, driver = it) }
                return Shaft(driven = teeth(line.substring(0, pipe)), driver = teeth(line.substring(pipe + 1)))
            }
        }
    }

    companion object {
        const val TARGET = 10_000_000_000_000L
    }
}

private tailrec fun gcd(a: Long, b: Long): Long = if (b == 0L) a else gcd(b, a % b)
