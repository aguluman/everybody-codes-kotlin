package ec.y2025

import ec.Answer
import ec.Quest
import ec.trimmedLines

class Quest10 : Quest {

    override fun part1(input: String): Answer = Answer(sheepInReach(input, moves = 4))

    override fun part2(input: String): Answer = Answer(sheepEaten(input, rounds = 20))

    override fun part3(input: String): Answer = Answer(Tournament(Board.parse(input)).winningGames())

    internal fun sheepInReach(input: String, moves: Int): Int {
        require(moves >= 0) { "the dragon cannot make $moves moves" }
        val board = Board.parse(input)
        val reach = board.dragonAfterEachMove().take(moves + 1).flatten().toSet()
        return reach.count { it in board.sheep }
    }

    internal fun sheepEaten(input: String, rounds: Int): Int {
        require(rounds >= 0) { "the game cannot last $rounds rounds" }
        val board = Board.parse(input)
        var sheep = board.sheep
        var eaten = 0

        fun feast(dragon: Set<Square>) {
            val [caught, safe] = sheep.partition { it in dragon && it !in board.hideouts }
            eaten += caught.size
            sheep = safe.toSet()
        }

        for (dragon in board.dragonAfterEachMove().drop(1).take(rounds)) {
            feast(dragon)
            sheep = sheep.map { it.down() }.filter { it in board }.toSet()
            feast(dragon)
        }
        return eaten
    }

    private data class Square(val row: Int, val column: Int) {
        fun jumps(): List<Square> = JUMPS.map { [down, right] -> Square(row + down, column + right) }

        fun down(): Square = Square(row + 1, column)
    }

    private companion object {
        val JUMPS = listOf(-2 to -1, -2 to 1, -1 to -2, -1 to 2, 1 to -2, 1 to 2, 2 to -1, 2 to 1)

        inline fun <T> List<T>.sumOfExact(count: (T) -> Long): Long =
            fold(0L) { total, item -> Math.addExact(total, count(item)) }
    }

    private class Board private constructor(
        val rows: Int,
        val columns: Int,
        val dragon: Square,
        val sheep: Set<Square>,
        val hideouts: Set<Square>,
    ) {
        operator fun contains(square: Square): Boolean = square.row in 0..<rows && square.column in 0..<columns

        fun dragonAfterEachMove(): Sequence<Set<Square>> =
            generateSequence(setOf(dragon)) { squares -> squares.flatMap { it.jumps() }.filter { it in this }.toSet() }

        companion object {
            fun parse(input: String): Board {
                val lines = input.trimmedLines()
                val columns = lines.first().length
                require(lines.all { it.length == columns }) { "every row must be $columns squares wide" }
                val squares = lines.flatMapIndexed { row, line ->
                    line.mapIndexed { column, symbol ->
                        require(symbol in ".SD#") { "expected '.', 'S', 'D' or '#', got '$symbol' at row $row" }
                        Square(row, column) to symbol
                    }
                }

                fun all(symbol: Char) = squares.filter { it.second == symbol }.map { it.first }
                val dragons = all('D')
                require(dragons.size == 1) { "a board has exactly one dragon, got ${dragons.size}" }
                return Board(lines.size, columns, dragons.single(), all('S').toSet(), all('#').toSet())
            }
        }
    }

    private class Tournament(private val board: Board) {
        private val known = HashMap<Position, Long>()

        fun winningGames(): Long = games(Position(board.dragon, Flock.of(board), Turn.Sheep))

        private fun games(position: Position): Long = known.getOrPut(position) {
            when (position.turn) {
                Turn.Sheep  -> sheepTurn(position)
                Turn.Dragon -> dragonTurn(position)
            }
        }

        private fun sheepTurn(position: Position): Long {
            val (dragon, flock) = position
            val steps = flock.sheep().filter { it.down() != dragon || it.down() in board.hideouts }
            if (steps.isEmpty()) return games(position.copy(turn = Turn.Dragon))
            return steps.sumOfExact { sheep ->
                if (sheep.down() !in board) 0L
                else games(Position(dragon, flock.stepped(sheep), Turn.Dragon))
            }
        }

        private fun dragonTurn(position: Position): Long =
            position.dragon.jumps().filter { it in board }.sumOfExact { to ->
                val eats = to in position.flock && to !in board.hideouts
                val flock = if (eats) position.flock.without(to) else position.flock
                if (flock.isEmpty) 1L else games(Position(to, flock, Turn.Sheep))
            }
    }

    private enum class Turn { Sheep, Dragon }

    private data class Position(val dragon: Square, val flock: Flock, val turn: Turn)

    @ConsistentCopyVisibility
    private data class Flock private constructor(private val rows: List<Int?>) {

        val isEmpty: Boolean get() = rows.all { it == null }

        fun sheep(): List<Square> = rows.mapIndexedNotNull { column, row -> row?.let { Square(it, column) } }

        operator fun contains(square: Square): Boolean = rows.getOrNull(square.column) == square.row

        fun stepped(sheep: Square): Flock = changed(sheep) { it + 1 }

        fun without(sheep: Square): Flock = changed(sheep) { null }

        private fun changed(sheep: Square, row: (Int) -> Int?): Flock {
            require(sheep in this) { "no sheep stands on $sheep" }
            return Flock(rows.toMutableList().also { it[sheep.column] = row(sheep.row) })
        }

        companion object {
            fun of(board: Board): Flock {
                require(board.sheep.isNotEmpty()) { "a game with no sheep has nothing to eat" }
                val rowByColumn = board.sheep.associate { (val row, val column) -> column to row }
                require(rowByColumn.size == board.sheep.size) { "a column can hold only one sheep" }
                return Flock(List(board.columns) { rowByColumn[it] })
            }
        }
    }
}