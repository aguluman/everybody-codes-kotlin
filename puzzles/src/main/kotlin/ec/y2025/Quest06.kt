package ec.y2025

import ec.Answer
import ec.Quest
import ec.trimmedLines

class Quest06 : Quest {

    override fun part1(input: String): Answer =
        Answer(Notes.parse(input).pairs(Profession.Sword))

    override fun part2(input: String): Answer {
        val notes = Notes.parse(input)
        return Answer(Profession.entries.sumOf { notes.pairs(it) })
    }

    override fun part3(input: String): Answer =
        Answer(pairsNearby(input, distance = 1000, repeats = 1000))

    internal fun pairsNearby(input: String, distance: Int, repeats: Int): Long =
        Notes.parse(input).pairsNearby(distance, repeats)

    private enum class Profession(val letter: Char) {
        Sword('A'),
        Archery('B'),
        Magic('C')
    }

    private enum class Role { Knight, Novice }

    private class Person(val role: Role, val profession: Profession)

    private class Notes private constructor(val people: List<Person>) {

        fun pairs(profession: Profession): Long {
            var knightsSoFar = 0L
            var pairs = 0L
            for (person in people) {
                if (person.profession != profession) continue
                when (person.role) {
                    Role.Knight -> knightsSoFar++
                    Role.Novice -> pairs += knightsSoFar
                }
            }
            return pairs
        }

        fun pairsNearby(distance: Int, repeats: Int): Long {
            require(distance >= 0 && repeats >= 1) { "distance >= 0 and repeats >= 1, got $distance and $repeats" }
            val tents = people.size * repeats
            fun tent(i: Int): Person = people[i % people.size]

            val knightsBefore = Array(Profession.entries.size) { IntArray(tents + 1) }
            for (i in 0 until tents) {
                for (counts in knightsBefore) counts[i + 1] = counts[i]
                val person = tent(i)
                if (person.role == Role.Knight) knightsBefore[person.profession.ordinal][i + 1]++
            }

            var pairs = 0L
            for (i in 0 until tents) {
                val person = tent(i)
                if (person.role != Role.Novice) continue
                val lo = maxOf(0, i - distance)
                val hi = minOf(tents - 1, i + distance)
                val counts = knightsBefore[person.profession.ordinal]
                pairs += counts[hi + 1] - counts[lo]
            }
            return pairs
        }

        companion object {
            fun parse(input: String): Notes {
                val line = input.trimmedLines().single()
                return Notes(line.map { c ->
                    val profession = Profession.entries.firstOrNull { it.letter == c.uppercaseChar() }
                        ?: throw IllegalArgumentException("unknown letter '$c' in the notes")
                    Person(if (c.isUpperCase()) Role.Knight else Role.Novice, profession)
                })
            }
        }
    }
}
