package adventofcode.year2026

import adventofcode.PuzzleSolverAbstract
import tool.coordinate.twodimensional.Point

fun main() {
    Day09(test=false).showResult()
}

class Day09(test: Boolean) : PuzzleSolverAbstract(test, puzzleName="Peaceful Parlor", hasInputFile = true) {

    private var mainboard = inputLines.asGrid().mapValues { GridData.of(it.value) }.toMutableMap()
    private val traceTotal = mainboard.values.count { it.value != '#' }

    override fun resultPartOne(): Any {
        mainboard.keys.forEach { p -> p.updatePossibilities() }
        //mainboard.printAsGrid { it.toString() }
        iterateAsFarAsPossible()
//        println()
//        mainboard.printAsGrid { it.value.toString() }
        return printTime()
    }

    override fun resultPartTwo(): Any {
        while (deduceAllDoublePossFields()) {
            //nop
        }
//        println()
//        mainboard.printAsGrid { it.value.toString() }
//
//        println()
//        println("left over damages ${mainboard.count { c -> c.value.value == '.'  }}")
//        println("left over doubleposs ${mainboard.count { c -> c.value.getPossSize() == 2  }}")

        if (mainboard.count { c -> c.value.value == '.'  } == 0)
            return printTime()
        return "NOT FOUND, further investigation necessary"
    }


    private fun iterateAsFarAsPossible() {
        while(deduceMainboard()) {
            //do the loop
        }
    }

    private fun deduceMainboard(): Boolean {
        var changed = false
        mainboard.keys.filter { it.isDamaged() }.forEach {

            if (mainboard[it]!!.getPossSize() == 1) {
                it.setOnlyValue()
                changed = true
            }
        }
        return changed
    }

    private fun Point.updateNeighbors() {
        this.neighbors().filter { it in mainboard.keys}.forEach { nb ->
            nb.updatePossibilities()
        }
    }

    private fun Point.setOnlyValue() {
        mainboard[this] = mainboard[this]!!.setTheOnlyPossibleValue()
        this.updateNeighbors()
    }

    private fun Point.updateValue(withValue: Char) {
        mainboard[this] = mainboard[this]!!.setValue(withValue)
        this.updateNeighbors()
    }

    private fun Point.updatePossibilities() {
        val result = mainboard[this]!!.poss.toMutableSet()
        if (this.up().value() in setOf('#', 'L', 'J', '-'))
            result -= setOf('|', 'L', 'J')
        if (this.up().value() in setOf('7', '|', 'F'))
            result -= setOf('7', '-', 'F')

        if (this.down().value() in setOf('#', '7', 'F', '-'))
            result -= setOf('|', '7', 'F')
        if (this.down().value() in setOf('L', '|', 'J'))
            result -= setOf('L', '-', 'J')

        if (this.left().value() in setOf('#', '7', 'J', '|'))
            result -= setOf('-', '7', 'J')
        if (this.left().value() in setOf('F', '-', 'L'))
            result -= setOf('F', '|', 'L')

        if (this.right().value() in setOf('#', 'F', 'L', '|'))
            result -= setOf('-', 'F', 'L')
        if (this.right().value() in setOf('7', '-', 'J'))
            result -= setOf('7', '|', 'J')
        mainboard[this] = mainboard[this]!!.setPoss(result)
    }

    private fun Point.remvoePossibility(notPossible: Char) {
        mainboard[this] = mainboard[this]!!.setPoss(mainboard[this]!!.poss - notPossible)
    }

    private fun Point.data() = mainboard[this]?: GridData.of('#')
    private fun Point.value() = mainboard[this]?.value?:'#'
    private fun Point.isDamaged(): Boolean = this.value() == '.'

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

    private fun Point.inCycle():Int {
        var count = 1
        var prev = this
        var current = this.nextPoint(null)
        while (current != this && current.value() !in "#.") {
            val next = current.nextPoint(prev)
            prev = current
            current = next
            count++
        }
        return if (current == this) count else -1
    }

    private fun Point.nextPoint(prevPoint: Point?): Point {
        return when (this.value()) {
            'F' ->  if (prevPoint == null || this.down() == prevPoint) this.right() else this.down()
            'L' ->  if (prevPoint == null || this.up() == prevPoint) this.right() else this.up()
            'J' ->  if (prevPoint == null || this.up() == prevPoint) this.left() else this.up()
            '7' ->  if (prevPoint == null || this.down() == prevPoint) this.left() else this.down()
            '-' ->  if (prevPoint == null || this.left() == prevPoint) this.right() else this.left()
            '|' ->  if (prevPoint == null || this.up() == prevPoint) this.down() else this.up()
            else -> throw IllegalArgumentException("unexpected value")
        }
    }

    private fun deduceAllDoublePossFields(): Boolean {
        var result = false
        mainboard.filter { c -> c.value.getPossSize() == 2  }.forEach { tpc ->
            val poss = tpc.value.getPossValues() //todo klopt niet, zou 0 (of midner dan 2 kunnen zijn

            when(deduceDoublePoss(tpc, poss.first(), poss.last())) {
                CycleType.NO_CYCLE ->
                    when (deduceDoublePoss(tpc, poss.last(), poss.first())) {
                        CycleType.COMPLETE_CYCLE -> return true
                        CycleType.SHORT_CYCLE -> result = true
                        CycleType.NO_CYCLE -> {} //nop
                    }
                CycleType.COMPLETE_CYCLE ->
                    return true
                CycleType.SHORT_CYCLE ->
                    result = true
            }
        }
        return result
    }

    private fun deduceDoublePoss(tpc: Map.Entry<Point, GridData>, c1: Char, c2: Char): CycleType {
        val copy = mainboard.toMutableMap()

        tpc.key.updateValue(c1)
        iterateAsFarAsPossible()
        val cycleLength = tpc.key.inCycle()
        mainboard = copy

        if (cycleLength != -1) {
            if (cycleLength < traceTotal) {
                // dit is een verkeerde keuze, want levert een te korte cycle op.
                // de andere moet dus de goede zijn
                tpc.key.updateValue(c2)
                iterateAsFarAsPossible()
                return CycleType.SHORT_CYCLE
            } else {
                // volle cycle gevonden. Klaar!
                tpc.key.updateValue(c1)
                iterateAsFarAsPossible()
                return CycleType.COMPLETE_CYCLE
            }

        } else {
            tpc.key.updatePossibilities()
            return CycleType.NO_CYCLE
        }
    }


}

//----------------------------------------------------------------------------------------------------------------------

data class GridData(val value: Char, val poss: Set<Char>) {
    companion object {
        fun of(initialValue: Char): GridData {
            return GridData(
                value = initialValue,
                poss = if (initialValue == '.') setOf('F', 'L', 'J', '7', '|', '-') else emptySet()
            )
        }
    }

    fun setTheOnlyPossibleValue(): GridData {
        if (poss.size != 1)
            throw Exception("poss size is niet 1")
        return setValue(poss.first())
    }

    fun setValue(aValue: Char): GridData {
        return GridData(aValue, emptySet())
    }

    fun setPoss(newPoss: Set<Char>): GridData {
        return GridData(value, newPoss)
    }

    fun getPossSize() = poss.size
    fun getPossValues() = poss

}

enum class CycleType { NO_CYCLE, SHORT_CYCLE, COMPLETE_CYCLE}

