package adventofcode.year2026

import adventofcode.PuzzleSolverAbstract
import tool.coordinate.twodimensional.Point
import tool.coordinate.twodimensional.pos
import tool.coordinate.twodimensional.printAsGrid
import tool.mylambdas.splitByCondition

fun main() {
    Day10(test=false).showResult()
}

class Day10(test: Boolean) : PuzzleSolverAbstract(test, puzzleName="TBD", hasInputFile = true) {

    val regions = inputLines.splitByCondition { it.isEmpty() }.map { it.asGrid() }

    override fun resultPartOne(): Any {
        //regions[0].printAsGrid { it.toString() }
        return regions.map { it.analyse().toLong() }.reduce { acc, regionSum -> acc * regionSum }
    }

    override fun resultPartTwo(): Any {
        return regions.map { it.analyse(beam=true).toLong() }.reduce { acc, regionSum -> acc * regionSum }
    }

    private fun Map<Point, Char>.analyse(beam: Boolean = false): Int {
        val shelterSet = this.filter { it.value == 'S' }.keys
        val robotList = this.filter { it.value == '@' }.keys.toList()
        val pathSet = this.filter { it.value == '.' }.keys + robotList + shelterSet

        return if (beam)
            shortestPath2(pathSet, robotList, shelterSet)
        else
            robotList.sumOf { shortestPath(pathSet, it, shelterSet) }
    }

    private fun shortestPath(pathSet: Set<Point>, start: Point, shelterSet: Set<Point>): Int {
        val alreadySeen = mutableSetOf<Point>()
        val queue = ArrayDeque<Pair<Point, Int>>().apply { add(Pair(start, 0)) }
        while (queue.isNotEmpty()) {
            val (currentPos, stepsDone) = queue.removeFirst()
            if (currentPos in shelterSet)
                return stepsDone

            alreadySeen += currentPos
            queue.addAll( currentPos.neighbors().filter{ it in pathSet && it !in alreadySeen }.map{ Pair(it, stepsDone+1) })
        }
        return -1
    }

    private fun shortestPath2(pathSet: Set<Point>, start: List<Point>, shelterSet: Set<Point>): Int {
        val alreadySeen = mutableSetOf<List<Point>>()
        val queue = ArrayDeque<Pair<List<Point>, Int>>().apply { add(Pair(start, 0)) }
        while (queue.isNotEmpty()) {
            val (currentPos, stepsDone) = queue.removeFirst()
            if (currentPos.all {it in shelterSet} )
                return stepsDone

            alreadySeen += currentPos
            val xx = currentPos.neighbors(pathSet)
            queue.addAll( currentPos.neighbors(pathSet).filter{ it !in alreadySeen }.map{ Pair(it, stepsDone+1) })
        }
        return -1
    }


    private fun List<Point>.up(pathSet: Set<Point>) = map { it.up().takeIf(pathSet::contains) ?: it }
    private fun List<Point>.down(pathSet: Set<Point>) = map { it.down().takeIf(pathSet::contains) ?: it }
    private fun List<Point>.left(pathSet: Set<Point>) = map { it.left().takeIf(pathSet::contains) ?: it }
    private fun List<Point>.right(pathSet: Set<Point>) = map { it.right().takeIf(pathSet::contains) ?: it }

    private fun List<Point>.neighbors(pathSet: Set<Point>): Set<List<Point>> =
        setOf(up(pathSet), down(pathSet), left(pathSet), right(pathSet))// - setOf(this)
}


