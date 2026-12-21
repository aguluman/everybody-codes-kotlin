package ec.y2025

import ec.Answer
import ec.Quest
import ec.longs
import java.util.stream.IntStream

class Quest02 : Quest {

    override fun part1(input: String): Answer {
        val a = Complex.parse(input)
        val result = (1..3).fold(Complex.ZERO) { r, _ -> r * r / Complex(10, 10) + a }
        return Answer(result.toString())
    }

    override fun part2(input: String): Answer =
        Answer(engravedPoints(Complex.parse(input), perSide = 101))

    override fun part3(input: String): Answer =
        Answer(engravedPoints(Complex.parse(input), perSide = 1001))

    private fun engravedPoints(corner: Complex, perSide: Int): Int {
        require(1000 % (perSide - 1) == 0) { "a $perSide-point side can't space evenly across 1000" }
        val step = 1000L / (perSide - 1)
        return IntStream.range(0, perSide).parallel()
            .map { row -> (0 until perSide).count { col -> engraved(corner + Complex(col * step, row * step)) } }
            .sum()
    }

    private fun engraved(point: Complex): Boolean =
        generateSequence(Complex.ZERO) { r -> r * r / DIVISOR + point }
            .drop(1)
            .take(100)
            .all { (val x, val y) -> x in LIMIT && y in LIMIT }

    private data class Complex(val x: Long, val y: Long) {

        operator fun plus(o: Complex) = Complex(Math.addExact(x, o.x), Math.addExact(y, o.y))

        operator fun times(o: Complex) = Complex(
            Math.subtractExact(Math.multiplyExact(x, o.x), Math.multiplyExact(y, o.y)),
            Math.addExact(Math.multiplyExact(x, o.y), Math.multiplyExact(y, o.x)),
        )

        operator fun div(o: Complex) = Complex(x / o.x, y / o.y)

        override fun toString() = "[$x,$y]"

        companion object {
            val ZERO = Complex(0, 0)

            fun parse(input: String): Complex {
                val parts = input.longs()
                require(parts.size == 2) { "expected A=[X,Y], got '${input.trim()}'" }
                return Complex(parts[0], parts[1])
            }
        }
    }

    private companion object {
        val DIVISOR = Complex(100_000, 100_000)
        val LIMIT = -1_000_000L..1_000_000L
    }
}
