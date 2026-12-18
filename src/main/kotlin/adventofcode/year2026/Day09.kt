package adventofcode.year2026

import adventofcode.PuzzleSolverAbstract
import tool.coordinate.twodimensional.Point
import tool.coordinate.twodimensional.printAsGrid

fun main() {
    Day09(test=true).showResult()
}

class Day09(test: Boolean) : PuzzleSolverAbstract(test, puzzleName="Peaceful Parlor", hasInputFile = true) {

    private var mainboard = inputLines.asGrid().mapValues { GridData.of(it.value) }
    private val traceTotal = mainboard.values.count { it.getValue() != '#' }

    override fun resultPartOne(): Any {
        mainboard.keys.forEach { p -> p.updatePossibilities() }
        //mainboard.printAsGrid { it.toString() }
        iterateAsFarAsPossible()
        println()
        mainboard.printAsGrid { it.getValue().toString() }
        return printTime()
    }

    override fun resultPartTwo(): Any {
        recursive()
        println()
        mainboard.printAsGrid { it.getValue().toString() }

        return "todo"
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

    private fun Point.setOnlyValue() {
        mainboard[this]!!.setTheOnlyPossibleValue()
        this.updateNeighbors()
    }
    private fun Point.updateValue(withValue: Char) {
        mainboard[this]!!.setValue(withValue)
        this.updateNeighbors()
    }

    private fun Point.updateNeighbors() {
        this.neighbors().filter { it in mainboard.keys}.forEach { nb ->
            nb.updatePossibilities()
        }
    }

    private fun Point.updatePossibilities() {
        if (this.up().value() in setOf('#', 'L', 'J', '-'))
            mainboard[this]!!.removePossibilities(setOf('|', 'L', 'J'))
        if (this.up().value() in setOf('7', '|', 'F'))
            mainboard[this]!!.removePossibilities(setOf('7', '-', 'F'))

        if (this.down().value() in setOf('#', '7', 'F', '-'))
            mainboard[this]!!.removePossibilities(setOf('|', '7', 'F'))
        if (this.down().value() in setOf('L', '|', 'J'))
            mainboard[this]!!.removePossibilities(setOf('L', '-', 'J'))

        if (this.left().value() in setOf('#', '7', 'J', '|'))
            mainboard[this]!!.removePossibilities(setOf('-', '7', 'J'))
        if (this.left().value() in setOf('F', '-', 'L'))
            mainboard[this]!!.removePossibilities(setOf('F', '|', 'L'))

        if (this.right().value() in setOf('#', 'F', 'L', '|'))
            mainboard[this]!!.removePossibilities(setOf('-', 'F', 'L'))
        if (this.right().value() in setOf('7', '-', 'J'))
            mainboard[this]!!.removePossibilities(setOf('7', '|', 'J'))
    }

    private fun Point.data() = mainboard[this]?: GridData.of('#')
    private fun Point.value() = mainboard[this]?.getValue()?:'#'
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

    private fun recursive() {
        val x = mainboard.count { c -> c.value.getPossSize() == 2  }
        println(x)
        mainboard.filter { c -> c.value.getPossSize() == 2  }.forEach { tpc ->
            val copy = mainboard
            val poss = tpc.value.getPossValues()
            val c1 = poss.first()
            tpc.key.updateValue(c1)
            iterateAsFarAsPossible()
            val cycleLength = tpc.key.inCycle()
            println("Cycle after ${tpc.key} = '$c1': $cycleLength (should be $traceTotal)")
            mainboard = copy
            return;
        }
    }

}

//----------------------------------------------------------------------------------------------------------------------

class GridData(iValue: Char, iPoss: MutableSet<Char>) {
    private var value: Char = iValue
    private val poss: MutableSet<Char> = iPoss

    companion object {
        fun of(initialValue: Char): GridData {
            return GridData(
                iValue = initialValue,
                iPoss = if (initialValue == '.') mutableSetOf('F', 'L', 'J', '7', '|', '-') else mutableSetOf())
        }
    }

    fun getValue() = value

    fun setTheOnlyPossibleValue() {
        if (poss.size != 1)
            throw Exception("poss size is niet 1")
        setValue(poss.first())
    }

    fun setValue(aValue: Char) {
        value = aValue
        poss.clear()
    }

    fun removePossibilities(impossibleSet: Set<Char>) {
        poss -= impossibleSet
    }

    fun getPossSize() = poss.size
    fun getPossValues() = poss.toList()


}



