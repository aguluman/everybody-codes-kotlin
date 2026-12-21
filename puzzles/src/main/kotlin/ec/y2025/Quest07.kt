package ec.y2025

import ec.Answer
import ec.Quest
import ec.blocks
import ec.trimmedLines

class Quest07 : Quest {

    override fun part1(input: String): Answer {
        val notes = Notes.parse(input)
        return Answer(notes.names.single { it in notes.rules })
    }

    override fun part2(input: String): Answer {
        val notes = Notes.parse(input)
        return Answer(notes.names.withIndex().sumOf { [i, name] -> if (name in notes.rules) i + 1 else 0 })
    }
    override fun part3(input: String): Answer {
        val notes = Notes.parse(input)
        val valid = notes.names.distinct().filter { it in notes.rules }
        val starts = valid.filter { prefix -> valid.none { other -> other != prefix && prefix.startsWith(other) } }
        val counter = NameCounter(notes.rules, NAME_LENGTHS)
        return Answer(starts.sumOf { counter.namesStartingWith(it) })
    }

    private class NameCounter(private val rules: Rules, private val lengths: IntRange) {
        private val known = HashMap<Pair<Char, Int>, Long>()

        fun namesStartingWith(prefix: String): Long = namesFrom(prefix.last(), prefix.length)

        private fun namesFrom(last: Char, length: Int): Long = known.getOrPut(last to length) {
            val thisOne = if (length in lengths) 1L else 0L
            if (length >= lengths.last) thisOne
            else thisOne + rules.after(last).sumOf { namesFrom(it, length + 1) }
        }
    }

    private companion object {
        val NAME_LENGTHS = 7..11
    }

    private class Notes private constructor(val names: List<String>, val rules: Rules) {
        companion object {
            fun parse(input: String): Notes {
                val sections = input.blocks()
                require(sections.size == 2) { "expected names, a blank line, then rules; got ${sections.size} sections" }
                val [names, rules] = sections
                return Notes(names.trim().split(','), Rules.parse(rules))
            }
        }
    }

    private class Rules private constructor(private val followers: Map<Char, Set<Char>>) {

        operator fun contains(pair: Pair<Char, Char>): Boolean =
            pair.second in followers[pair.first].orEmpty()

        fun after(letter: Char): Set<Char> = followers[letter].orEmpty()

        operator fun contains(name: String): Boolean = name.zipWithNext().all { it in this }

        companion object {
            fun parse(block: String): Rules {
                val lines = block.trimmedLines()
                val followers = lines.associate { line ->
                    val [letter, after] = line.split(" > ").also {
                        require(it.size == 2 && it[0].length == 1) { "expected 'x > a,b,c', got '$line'" }
                    }
                    letter.single() to after.split(',').map { it.single() }.toSet()
                }
                require(followers.size == lines.size) { "a letter has more than one rule line" }
                return Rules(followers)
            }
        }
    }
}