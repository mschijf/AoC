package adventofcode.year2026

import adventofcode.PuzzleSolverAbstract
import tool.coordinate.twodimensional.Point
import tool.mylambdas.splitByCondition
import java.util.PriorityQueue
import kotlin.collections.ArrayDeque
import kotlin.collections.List
import kotlin.collections.Map
import kotlin.collections.Set
import kotlin.collections.all
import kotlin.collections.filter
import kotlin.collections.flatMap
import kotlin.collections.forEach
import kotlin.collections.isNotEmpty
import kotlin.collections.listOf
import kotlin.collections.map
import kotlin.collections.maxOf
import kotlin.collections.mutableMapOf
import kotlin.collections.mutableSetOf
import kotlin.collections.plus
import kotlin.collections.plusAssign
import kotlin.collections.reduce
import kotlin.collections.set
import kotlin.collections.setOf
import kotlin.collections.sumOf
import kotlin.collections.toList
import kotlin.collections.toMap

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
            shortestPath2(this, pathSet, robotList, shelterSet)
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

    private fun shortestPath2(grid: Map<Point, Char>, pathSet: Set<Point>, start: List<Point>, shelterSet: Set<Point>): Int {
        val distanceMap = pathSet.makeDistanceMap(shelterSet)

        val alreadySeen = mutableSetOf<List<Point>>()
        val queue = PriorityQueue<Triple<List<Point>, Int, Int>>{ p1, p2 -> p1.second - p2.second }
            .apply { add(Triple(start, 0 + start.maxOf{ distanceMap[it]!! }, 0)) }

        while (queue.isNotEmpty()) {
            val (currentPos, schatter, stepsDone) = queue.remove()
            if (currentPos.all {it in shelterSet} )
                return stepsDone


            if (currentPos !in alreadySeen) { // <- deze moet wel, omdat je met verschillende priority waardes (niet alleen +1, zoal sin erste opgave) werkt
                alreadySeen += currentPos
                currentPos.neighbors(pathSet).filter{ it !in alreadySeen }.forEach { nb ->
                //      if (nb !in queue)
                        queue.add( Triple(nb, 1+stepsDone+nb.maxOf{ distanceMap[it]!! }, stepsDone+1) )
                //      else
                //        replace de nb met een lagere waarde.
                //        maar je kan dit negeren, omdat we de beste waarde hoe dan ook als eerste tegenkomen en dan in 'already seen stoppen
                //        dit komt overigens overeen met een a* implementatie, met
                //               - alreadySeen is 'closed'
                //               - queue is 'open'
                //               - tripple.first = node-positie
                //               - triple.second = f , i.e. afstand van start
                //               - triple.third  = h = (f + g), de verwachte afstand van start via de pos naar einde
                }
                queue.addAll( currentPos.neighbors(pathSet).filter{ it !in alreadySeen }.map{ Triple(it, 1+stepsDone+it.maxOf{ distanceMap[it]!! }, stepsDone+1) })
            }
        }
        return -1
    }

    private fun List<Point>.up(pathSet: Set<Point>) = map { it.up().takeIf(pathSet::contains) ?: it }
    private fun List<Point>.down(pathSet: Set<Point>) = map { it.down().takeIf(pathSet::contains) ?: it }
    private fun List<Point>.left(pathSet: Set<Point>) = map { it.left().takeIf(pathSet::contains) ?: it }
    private fun List<Point>.right(pathSet: Set<Point>) = map { it.right().takeIf(pathSet::contains) ?: it }

    private fun List<Point>.neighbors(pathSet: Set<Point>): Set<List<Point>> =
        setOf(up(pathSet), down(pathSet), left(pathSet), right(pathSet))// - setOf(this)


    private fun Set<Point>.makeDistanceMap(shelter: Set<Point>): Map<Point, Int> {
        return shelter.flatMap { this.makeDistanceMap(it).toList() }.toMap()
    }

    private fun Set<Point>.makeDistanceMap(shelter: Point): Map<Point, Int> {
        val result = mutableMapOf<Point, Int>()
        result[shelter] = 0
        var check = listOf(shelter)
        var distance = 1
        while (check.isNotEmpty()) {
            check = check.flatMap { p -> p.neighbors().filter { nb -> nb !in result.keys && nb in this} }
            check.forEach { key ->
                result[key] = distance
            }
            distance++
        }
        return result
    }
}


