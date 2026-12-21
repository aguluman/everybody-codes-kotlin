package ec.y2025

import ec.Answer
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class Quest10Test {

    private val quest = Quest10()

    @Test
    fun `part 1 sample`() {
        val sample = """
            ...SSS.......
            .S......S.SS.
            ..S....S...S.
            ..........SS.
            ..SSSS...S...
            .....SS..S..S
            SS....D.S....
            S.S..S..S....
            ....S.......S
            .SSS..SS.....
            .........S...
            .......S....S
            SS.....S..S..
        """.trimIndent()
        assertEquals(27, quest.sheepInReach(sample, moves = 3))
    }

    @Test
    fun `the edges cut a jump short`() {
        val centre = """
            SSSSSSS
            SSSSSSS
            SSSSSSS
            SSSDSSS
            SSSSSSS
            SSSSSSS
            SSSSSSS
        """.trimIndent()
        assertEquals(8, quest.sheepInReach(centre, moves = 1))

        val corner = """
            SSSSSSD
            SSSSSSS
            SSSSSSS
        """.trimIndent()
        assertEquals(2, quest.sheepInReach(corner, moves = 1))
        assertEquals(0, quest.sheepInReach(corner, moves = 0))
    }

    @Test
    fun `boards that break the rules are rejected, not counted`() {
        assertFailsWith<IllegalArgumentException> { quest.sheepInReach("S..\n...", moves = 1) }
        assertFailsWith<IllegalArgumentException> { quest.sheepInReach("D..\n..D", moves = 1) }
        assertFailsWith<IllegalArgumentException> { quest.sheepInReach("D..\n..", moves = 1) }
        assertFailsWith<IllegalArgumentException> { quest.sheepInReach("D.X", moves = 1) }
        assertFailsWith<IllegalArgumentException> { quest.sheepInReach("D..", moves = -1) }
    }

    @Test
    fun `part 2 sample`() {
        val sample = """
            ...SSS##.....
            .S#.##..S#SS.
            ..S.##.S#..S.
            .#..#S##..SS.
            ..SSSS.#.S.#.
            .##..SS.#S.#S
            SS##.#D.S.#..
            S.S..S..S###.
            .##.S#.#....S
            .SSS.#SS..##.
            ..#.##...S##.
            .#...#.S#...S
            SS...#.S.#S..
        """.trimIndent()
        assertEquals(5, quest.sheepEaten(sample, rounds = 1))
        assertEquals(12, quest.sheepEaten(sample, rounds = 2))
        assertEquals(27, quest.sheepEaten(sample, rounds = 3))
    }

    @Test
    fun `a sheep is eaten after either half of a round, but never in a hideout`() {
        assertEquals(1, quest.sheepEaten("D...\n....\n.S..", rounds = 1))
        assertEquals(1, quest.sheepEaten("D...\n.S..\n....\n....", rounds = 1))
        assertEquals(0, quest.sheepEaten("D...\n.S..\n.#..\n....", rounds = 1))
        assertEquals(0, quest.sheepEaten("D...\n....\n.S..", rounds = 0))
    }

    @Test
    fun `part 3 samples`() {
        assertEquals(Answer(15), quest.part3("SSS\n..#\n#.#\n#D."))
        assertEquals(Answer(8), quest.part3("SSS\n..#\n..#\n.##\n.D#"))
        assertEquals(Answer(44), quest.part3("..S..\n.....\n..#..\n.....\n..D.."))
        assertEquals(Answer(4406), quest.part3(".SS.S\n#...#\n...#.\n##..#\n.####\n##D.#"))
        assertEquals(Answer(13033988838), quest.part3("SSS.S\n.....\n#.#.#\n.#.#.\n#.D.#"))
    }

    @Test
    fun `two sheep in one column are rejected, not played`() {
        assertFailsWith<IllegalArgumentException> { quest.part3("S..\nS..\n.D.") }
    }
}
