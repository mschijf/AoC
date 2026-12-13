package adventofcode.year2026

import adventofcode.PuzzleSolverAbstract
import kotlin.collections.forEach

fun main() {
    Day02(test=false).showResult()
}

class Day02(test: Boolean) : PuzzleSolverAbstract(test, puzzleName="Fulminating Farmland", hasInputFile = true) {

    val program = inputLines.first().map {it}

    val wayPointOrder = "roygbv"
    val distanceMap = wayPointOrder.distances()

    override fun resultPartOne(): Any {
        var current = 'r'
        var sum = 0
        program.forEach { ch ->
            sum += distanceMap[Pair(current, ch)]!!
            current = ch
        }
        return sum
    }

    override fun resultPartTwo(): Any {
        var programLetterCount = program.groupingBy { it }.eachCount().toMutableMap()
        var current = 'r'
        var sum = 0
        while (programLetterCount.isNotEmpty()) {
            val next = current.furthestIn(programLetterCount.keys)
            val count = programLetterCount[next]!!
            sum += distanceMap[Pair(current, next)]!! +  (count-1) * wayPointOrder.length
            programLetterCount.remove(next)
            current = next
        }
        return sum
    }

    private fun Char.furthestIn(options: Set<Char>): Char {
        return options.maxBy { distanceMap[Pair(this, it)]!! }
    }

    private fun String.distances(): Map<Pair<Char, Char>, Int> {
        val result = mutableMapOf<Pair<Char, Char>, Int>()
        this.forEach { wayPointFrom->
            this.forEach { wayPointTo ->
                result[wayPointFrom to wayPointTo] = wayPointOrder.distanceTo(wayPointFrom, wayPointTo)
            }
        }
        return result
    }

    private fun String.distanceTo(from: Char, to: Char): Int {
        val indexFrom = this.indexOf(from)
        val indexTo = (this+this).indexOf(to, indexFrom+1)
        return (indexTo - indexFrom)
    }
}


