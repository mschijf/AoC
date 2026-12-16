package adventofcode.year2026

import adventofcode.PuzzleSolverAbstract
import kotlin.math.max
import kotlin.math.min

fun main() {
    Day11(test=false).showResult()
}

class Day11(test: Boolean) : PuzzleSolverAbstract(test, puzzleName="Sprawling Warehouse", hasInputFile = true) {

    val instructionList = inputLines
    val itemToLocate = 2026L

    override fun resultPartOne(): Any {
        var acc = itemToLocate
        instructionList.forEach { instr ->
            acc = acc.execute(instr)
        }
        return acc
    }

    override fun resultPartTwo(): Any {
        var acc = listOf(itemToLocate..itemToLocate)
        instructionList.reversed().forEach { instr ->
            acc = acc.reverseExecute(instr)
        }

        return acc.sumOf { it.last - it.first + 1 }
    }

    private fun Long.execute(instruction: String): Long {
        if (instruction.contains("if acc < ")) {
            val condition = instruction.substringAfter("if acc < ").trim().toLong()
            if (this >= condition)
                return this
        } else if (instruction.contains("if acc > ")) {
            val condition = instruction.substringAfter("if acc > ").trim().toLong()
            if (this <= condition)
                return this
        }

        if (instruction.contains("acc = acc")) {
            val rightOperand = instruction.substringAfter("acc = acc + ").substringBefore(" if").trim().toLong()
            return this + rightOperand
        } else {
            val leftOperand = instruction.substringAfter("acc = ").substringBefore(" - acc").trim().toLong()
            return leftOperand - this
        }
    }

    private fun Set<Long>.reverseExecute(instruction: String): Set<Long> {
        val result = mutableSetOf<Long>()

        this.forEach { x ->
            val y = if (instruction.contains("acc = acc")) {
                val rightOperand = instruction.substringAfter("acc = acc + ").substringBefore(" if").trim().toLong()
                x - rightOperand
            } else {
                val leftOperand = instruction.substringAfter("acc = ").substringBefore(" - acc").trim().toLong()
                leftOperand - x
            }

            if (instruction.contains("if")) {

                if (instruction.contains("if acc < ")) {
                    val condition = instruction.substringAfter("if acc < ").trim().toLong()
                    if (y < condition)
                        result += y
                    if (x >= condition)
                        result += x
                } else if (instruction.contains("if acc > ")) {
                    val condition = instruction.substringAfter("if acc > ").trim().toLong()
                    if (y > condition)
                        result += y
                    if (x <= condition)
                        result += x
                }
            } else {
                result += y
            }
        }
        return result
    }

    private fun Long.calcReverse(instruction: String): Long {
        return if (instruction.contains("acc = acc")) {
            val rightOperand = instruction.substringAfter("acc = acc + ").substringBefore(" if").trim().toLong()
            this - rightOperand
        } else {
            val leftOperand = instruction.substringAfter("acc = ").substringBefore(" - acc").trim().toLong()
            leftOperand - this
        }
    }

    private fun LongRange.reverseExecute(instruction: String): List<LongRange> {
        val result = mutableListOf<LongRange>()
        val a = this.first.calcReverse(instruction)
        val b = this.last.calcReverse(instruction)

        val newRange = min(a, b)..max(a, b)
        if (instruction.contains("if")) {

            if (instruction.contains("if acc < ")) {
                val condition = instruction.substringAfter("if acc < ").trim().toLong()

                if (newRange.last < condition)
                    result += newRange
                else if (newRange.first < condition)
                    result += newRange.first..condition - 1

                if (this.first >= condition)
                    result += this
                else if (this.last >= condition)
                    result += condition..this.last


            } else if (instruction.contains("if acc > ")) {
                val condition = instruction.substringAfter("if acc > ").trim().toLong()
                if (newRange.first > condition)
                    result += newRange
                else if (newRange.last > condition)
                    result += condition + 1..newRange.last

                if (this.last <= condition)
                    result += this
                else if (this.first <= condition)
                    result += this.first..condition
            }
        } else {
            result += newRange
        }
        return result
    }

    private fun List<LongRange>.reverseExecute(instruction: String): List<LongRange> {
        var result = mutableListOf<LongRange>()
        this.forEach { aRange ->
            result.addAll(aRange.reverseExecute(instruction))
        }
        return mergeRanges(result)
    }

    fun mergeRanges(rangeList: List<LongRange>): List<LongRange> {
        return rangeList
            .sortedBy { it.first }
            .fold(mutableListOf<LongRange>()) { result, range ->
                val lastRange = result.lastOrNull()

                if (lastRange != null && range.first <= lastRange.last + 1) {
                    result[result.lastIndex] = lastRange.first..maxOf(lastRange.last, range.last)
                } else {
                    result.add(range)
                }
                result
            }
    }

}