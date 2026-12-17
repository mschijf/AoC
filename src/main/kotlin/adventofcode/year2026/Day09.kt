package adventofcode.year2026

import adventofcode.PuzzleSolverAbstract
import tool.coordinate.twodimensional.Point
import tool.coordinate.twodimensional.pos
import tool.coordinate.twodimensional.printAsGrid

fun main() {
    Day09(test=true).showResult()
}

class Day09(test: Boolean) : PuzzleSolverAbstract(test, puzzleName="Peaceful Parlor", hasInputFile = true) {

    private var mainboard = inputLines.asGrid().toMutableMap()
    private val circuitLength = mainboard.values.count { it != '#' }

    override fun resultPartOne(): Any {
        //mainboard.printAsGrid { it.toString() }
        iterateAsFarAsPossible()
        println()
        mainboard.printAsGrid { it.toString() }
        return printTime()
    }

    override fun resultPartTwo(): Any {
        iterateAsFarAsPossible()
        val cost = recursive()
        println()
        mainboard.printAsGrid { it.toString() }
        return cost
    }

    private val wrongCandidates = mutableMapOf<Pair<Point, Int>, MutableSet<Char>>()

    private fun recursive(): Long {
        if (isOneBigLoop()) {
            return printTime()
        }


        val damagedField = mainboard.filter { it.value == '.' }.minByOrNull{ it.key.candidateTraces().count() }?.key
        if (damagedField == null) {
            if (isOneBigLoop())
                return printTime()
        } else {

            damagedField.candidateTraces().forEach { candidateTrace ->
                val copy = mainboard.toMutableMap()

                mainboard[damagedField] = candidateTrace
                iterateAsFarAsPossible()
                if (!damagedField.inSmallerLoop()) {
                    val value = recursive()
                    if (value > 0) {
                        return value
                    }
                }
                mainboard = copy.toMutableMap()
            }
        }
        return 0
    }

    private fun isOneBigLoop(): Boolean {
        if (mainboard.values.count { it == '.' } == 0) {
            var count = 1
            var prev = pos(0,0)
            var current = pos(1,0)
            while (current != pos(0,0)) {
                val tmp = prev
                prev = current
                current = current.nextPoint(tmp)
                count++
            }
            return count == circuitLength
        }
        return false
    }

    private fun Point.inSmallerLoop():Boolean {
        var count = 1
        var prev = this
        var current = prev.aNextPoint()
        while (current != this && current.value() !in "#.") {
            val tmp = prev
            prev = current
            current = current.nextPoint(tmp)
            count++
        }
        return if (current == this)
            count < circuitLength
        else
            false
    }

    private fun Point.nextPoint(prevPoint: Point): Point {
        return when (this.value()) {
            'F' ->  if (this.down() == prevPoint) this.right() else this.down()
            'L' ->  if (this.up() == prevPoint) this.right() else this.up()
            'J' ->  if (this.up() == prevPoint) this.left() else this.up()
            '7' ->  if (this.down() == prevPoint) this.left() else this.down()
            '-' ->  if (this.left() == prevPoint) this.right() else this.left()
            '|' ->  if (this.up() == prevPoint) this.down() else this.up()
            else -> throw IllegalArgumentException("unexpected value")
        }
    }

    private fun Point.aNextPoint(): Point {
        return when (this.value()) {
            'F' ->  if (this.down().value() !in ".#") this.right() else this.down()
            'L' ->  if (this.up().value() !in ".#") this.right() else this.up()
            'J' ->  if (this.up().value() !in ".#") this.left() else this.up()
            '7' ->  if (this.down().value() !in ".#") this.left() else this.down()
            '-' ->  if (this.left().value() !in ".#") this.right() else this.left()
            '|' ->  if (this.up().value() !in ".#") this.down() else this.up()
            else -> throw IllegalArgumentException("unexpected value")
        }
    }


    private fun iterateAsFarAsPossible() {
        var changed = true
        var nDamaged = mainboard.values.count { it == '.' }
        while(changed) {
            deduceMainboard()
            val nDamagedNew = mainboard.values.count { it == '.' }
            changed = (nDamagedNew != nDamaged)
            nDamaged = nDamagedNew
            //print(".")
        }
    }

    private fun deduceMainboard() {
        mainboard.keys.filter { it.isDamaged() }.forEach { it.deduce() }
    }

    private fun Point.deduce() {
        if (this.isDamaged()) {
            val cand = this.candidateTraces()
            if (cand.size == 1)
                mainboard[this] = cand.first()
        }
    }

    private fun Point.value() = mainboard[this]?:'#'

    private fun Point.upBlocked(): Boolean = this.up().value() in "#JL-"

    private fun Point.downBlocked(): Boolean = this.down().value() in "#7F-"

    private fun Point.leftBlocked(): Boolean = this.left().value() in "#7J|"

    private fun Point.rightBlocked(): Boolean = this.right().value() in "#FL|"

    private fun Point.isDamaged(): Boolean = this.value() == '.'

    private fun Point.candidateTraces(): List<Char> {
        val candidateList = mutableListOf<Char>('-', '|', 'L', '7', 'J', 'F')
        if (this.upBlocked())
            candidateList -= setOf('L', '|', 'J')
        if (this.downBlocked())
            candidateList -= setOf('F', '|', '7')
        if (this.leftBlocked())
            candidateList -= setOf('J', '-', '7')
        if (this.rightBlocked())
            candidateList -= setOf('L', '-', 'F')
        if (this.left().value() in "-FL")
            candidateList -= setOf('|', 'F', 'L')
        if (this.right().value() in "-7J")
            candidateList -= setOf('|', '7', 'J')
        if (this.down().value() in "|JL")
            candidateList -= setOf('-', 'J', 'L')
        if (this.up().value() in "|7F")
            candidateList -= setOf('-', '7', 'F')
        return candidateList
    }

    private fun printTime(): Long {
        return mainboard.keys.sumOf { it.printTime() }
    }

    private fun Point.printTime() : Long {
        val factor = 1L + this.x * 1000 + this.y * 1
        val traceCost = when (this.value()) {
            '|' -> 2
            '-' -> 3
            'F' -> 5
            '7' -> 7
            'L' -> 11
            'J' -> 13
            else -> 0
        }
        return factor * traceCost
    }

}


