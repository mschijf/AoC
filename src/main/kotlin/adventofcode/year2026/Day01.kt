package adventofcode.year2026

import adventofcode.PuzzleSolverAbstract

fun main() {
    Day01(test=false).showResult()
}

class Day01(test: Boolean) : PuzzleSolverAbstract(test, puzzleName="Dusty Shed", hasInputFile = true) {

    val idList = inputLines.map { id -> id.toInt() }

    override fun resultPartOne(): Any {
        return idList
            .groupingBy { it }.eachCount()
            .toList()
            .sortedByDescending { it.second }
            .take(3)
            .map { it.first }
            .reduce { acc, i ->  acc * i }
    }

    override fun resultPartTwo(): Any {
        return idList
            .groupingBy { it }.eachCount()
            .toList()
            .sortedBy { it.second }
            .take(3)
            .map { it.first }
            .reduce { acc, i ->  acc * i }
    }
}


