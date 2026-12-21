package ec.y2025

import ec.Answer
import ec.Quest
import ec.longs

class Quest03 : Quest {

    override fun part1(input: String): Answer = Answer(input.longs().toSet().sum())

    override fun part2(input: String): Answer {
        val sizes = input.longs().distinct().sorted()
        require(sizes.size >= SET_SIZE) { "only ${sizes.size} distinct sizes, need $SET_SIZE" }
        return Answer(sizes.take(SET_SIZE).sum())
    }

    override fun part3(input: String): Answer =
        Answer(input.longs().groupingBy { it }.eachCount().values.max())


    private companion object {
        const val SET_SIZE = 20
    }
}
