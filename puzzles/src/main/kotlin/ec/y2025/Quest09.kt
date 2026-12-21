package ec.y2025

import ec.Answer
import ec.Quest
import ec.trimmedLines

class Quest09 : Quest {

    override fun part1(input: String): Answer =
        Answer(Scales.parse(input).parentages().single().similarity)

    override fun part2(input: String): Answer =
        Answer(Scales.parse(input).parentages().sumOf { it.similarity })

    override fun part3(input: String): Answer {
        val families = Scales.parse(input).families()
        val biggest = families.maxOf { it.size }
        val largest = families.filter { it.size == biggest }
        require(largest.size == 1) { "${largest.size} families share the biggest size, $biggest" }
        return Answer(largest.single().sumOf { it.number })
    }

    private class Parentage private constructor(val child: Scale, val parents: Pair<Scale, Scale>) {

        val similarity: Int get() = child.dna.matches(parents.first.dna) * child.dna.matches(parents.second.dna)

        companion object {
            fun of(child: Scale, one: Scale, other: Scale): Parentage? {
                require(child.number != one.number && child.number != other.number && one.number != other.number) {
                    "a parentage is three different scales, got ${child.number}, ${one.number}, ${other.number}"
                }
                return if (child.dna.inheritsFrom(one.dna, other.dna)) Parentage(child, one to other) else null
            }
        }
    }

    private data class Scale(val number: Int, val dna: Dna)

    @JvmInline
    private value class Dna private constructor(private val symbols: String) {

        val length: Int get() = symbols.length

        fun matches(other: Dna): Int = symbols.indices.count { symbols[it] == other.symbols[it] }

        fun inheritsFrom(one: Dna, other: Dna): Boolean =
            symbols.indices.all { symbols[it] == one.symbols[it] || symbols[it] == other.symbols[it] }

        companion object {
            fun parse(text: String): Dna {
                require(text.isNotEmpty() && text.all { it in "ACGT" }) { "DNA is only A, C, G and T, got '$text'" }
                return Dna(text)
            }
        }
    }

    private class Scales private constructor(val all: List<Scale>) {

        fun parentages(): List<Parentage> = all.mapNotNull { child ->
            val others = all - child
            val found = others.indices.flatMap { i ->
                (i + 1 until others.size).mapNotNull { j -> Parentage.of(child, others[i], others[j]) }
            }
            require(found.size <= 1) {
                "scale ${child.number} fits ${found.size} pairs of parents, but a child has only one"
            }
            found.singleOrNull()
        }

        fun families(): List<Set<Scale>> {
            val towards = all.associateWith { it }.toMutableMap()
            fun representative(scale: Scale): Scale {
                val next = towards.getValue(scale)
                return if (next == scale) scale else representative(next).also { towards[scale] = it }
            }
            for (link in parentages()) {
                val child = representative(link.child)
                towards[representative(link.parents.first)] = child
                towards[representative(link.parents.second)] = child
            }
            return all.groupBy(::representative).values.map { it.toSet() }
        }

        companion object {
            fun parse(input: String): Scales {
                val scales = input.trimmedLines().map { line ->
                    val [number, dna] = line.split(':').also {
                        require(it.size == 2) { "expected 'number:DNA', got '$line'" }
                    }
                    Scale(number.trim().toInt(), Dna.parse(dna.trim()))
                }
                require(scales.map { it.dna.length }
                    .distinct().size == 1) { "every scale's DNA must be the same length" }
                require(scales.map { it.number }.distinct().size == scales.size) { "a scale number appears twice" }
                return Scales(scales)
            }
        }
    }
}
