package adventofcode.year2026

import adventofcode.PuzzleSolverAbstract
import tool.coordinate.twodimensional.Point
import tool.coordinate.twodimensional.pos
import tool.coordinate.twodimensional.printAsGrid
import kotlin.math.cos

fun main() {
    Day09(test=true).showResult()
}

class Day09(test: Boolean) : PuzzleSolverAbstract(test, puzzleName="Peaceful Parlor", hasInputFile = true) {

    private var mainboard = inputLines.asGrid().toMutableMap()

    override fun resultPartOne(): Any {
        //mainboard.printAsGrid { it.toString() }
        iterateAsFarAsPossible()
        println()
        mainboard.printAsGrid { it.toString() }
        return printTime()
    }

//    override fun resultPartTwo(): Any {
//        val cost = recursive()
//        println()
//        mainboard.printAsGrid { it.toString() }
//        return cost
//    }

    private fun recursive(): Long {
        if (isOneBigLoop()) {
            return printTime()
        }

        val copy = mainboard.toMutableMap()
        iterateAsFarAsPossible()

        val damagedField = mainboard.filter { it.value == '.' }.minByOrNull{it.key.candidateTraces().count()}?.key
        if (damagedField == null) {
            if (isOneBigLoop())
                return printTime()
        } else {
            damagedField.candidateTraces().forEach { candidateTrace ->
                mainboard[damagedField] = candidateTrace
                val value = recursive()
                if (value > 0) {
                    return value
                }
                mainboard[damagedField] = '.'
            }
        }
        mainboard = copy.toMutableMap()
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
            return mainboard.values.count { it != '#' } == count
        }
        return false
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
            when {
                this.readyFor('7') -> mainboard[this] = '7'
                this.readyFor('L') -> mainboard[this] = 'L'
                this.readyFor('J') -> mainboard[this] = 'J'
                this.readyFor('F') -> mainboard[this] = 'F'
                this.readyFor('-') -> mainboard[this] = '-'
                this.readyFor('|') -> mainboard[this] = '|'
                else -> {}
            }
        }
    }

    private fun Point.value() = mainboard[this]?:'#'

    private fun Point.upBlocked(): Boolean = this.up().value() in "#JL-"

    private fun Point.downBlocked(): Boolean = this.down().value() in "#7F-"

    private fun Point.leftBlocked(): Boolean = this.left().value() in "#7J|"

    private fun Point.rightBlocked(): Boolean = this.right().value() in "#FL|"

    private fun Point.isDamaged(): Boolean = this.value() == '.'

    private fun Point.readyFor(ch:Char) : Boolean {
        return when (ch) {
            'F' -> this.readyForF()
            '7' -> this.readyFor7()
            'L' -> this.readyForL()
            'J' -> this.readyForJ()
            '-' -> readyForDash()
            '|' -> readyForPipe()
            else -> throw IllegalArgumentException("unknown char $ch")
        }
    }

    private fun Point.readyForF(): Boolean {
        return (this.upBlocked() && this.leftBlocked() && this.right().value() in "J7-." && this.down().value() in "LJ|.")
                ||
                (this.right().value() in "J7-" && this.down().value() in "LJ|")
                ||
                ((this.neighbors().count{it.isDamaged()} == 1) && (this.leftBlocked() && this.upBlocked()) && ((this.right().value() in "7J-") || (this.down().value() in "|JL")))
    }

    private fun Point.readyFor7(): Boolean {
        return this.upBlocked() && this.rightBlocked() && this.left().value() in "LF-." && this.down().value() in "LJ|."
                ||
                (this.left().value() in "FL-" && this.down().value() in "LJ|")
                ||
                (((this.neighbors().count{it.isDamaged()} == 1)) && (this.upBlocked() && this.rightBlocked()) && ((this.left().value() in "LF-") || (this.down().value() in "|JL")))
    }

    private fun Point.readyForL(): Boolean {
        return this.downBlocked() && this.leftBlocked() && this.right().value() in "J7-." && this.up().value() in "7F|."
                ||
                (this.right().value() in "J7-" && this.up().value() in "F7|")
                ||
                ((this.neighbors().count{it.isDamaged()} == 1) && (this.leftBlocked() && this.downBlocked()) && ((this.right().value() in "7J-") || (this.up().value() in "|7F")))
    }

    private fun Point.readyForJ(): Boolean {
        return this.downBlocked() && this.rightBlocked() && this.left().value() in "LF-." && this.up().value() in "7F|."
                ||
                (this.left().value() in "LF-" && this.up().value() in "F7|")
                ||
                ((this.neighbors().count{it.isDamaged()} == 1) && (this.downBlocked() && this.rightBlocked()) && ((this.left().value() in "FL-") || (this.up().value() in "|7F")))
    }

    private fun Point.readyForDash(): Boolean {
        return (this.left().value() in "-LF" && this.right().value() in "-7J")
                ||
                ((this.neighbors().count{it.isDamaged()} == 1) && (this.upBlocked() && this.downBlocked()) && ((this.left().value() in "FL-") || (this.right().value() in "-J7")))
                ||
                (this.upBlocked() && this.downBlocked() && this.left().value() in ".FL" && this.right().value() in ".7J")
    }

    private fun Point.readyForPipe(): Boolean {
        return (this.up().value() in "|7F" && this.down().value() in "|LJ")
                ||
                ((this.neighbors().count{it.isDamaged()} == 1) && (this.leftBlocked() && this.rightBlocked() && ((this.up().value() in "|F7") || (this.down().value() in "|JL"))))
                ||
                (this.leftBlocked() && this.rightBlocked() && this.up().value() in ".F7" && this.down().value() in ".LJ")
    }

    private fun Point.candidateTraces(): Set<Char> {
        val candidateSet = mutableSetOf<Char>('L', '7', 'J', 'F', '-', '|')
        if (this.upBlocked())
            candidateSet -= setOf('L', '|', 'J')
        if (this.downBlocked())
            candidateSet -= setOf('F', '|', '7')
        if (this.leftBlocked())
            candidateSet -= setOf('J', '-', '7')
        if (this.rightBlocked())
            candidateSet -= setOf('L', '-', 'F')
//        if (this.left().value() == 'L')
//            candidateSet -= '7'
//        if (this.right().value() == '7')
//            candidateSet -= 'L'
//        if (this.left().value() == 'F')
//            candidateSet -= 'J'
//        if (this.right().value() == 'J')
//            candidateSet -= 'F'
        return candidateSet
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


