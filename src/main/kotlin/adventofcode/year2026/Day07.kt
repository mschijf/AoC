package adventofcode.year2026

import adventofcode.PuzzleSolverAbstract
import tool.coordinate.twodimensional.Point
import tool.coordinate.twodimensional.pos
import tool.mylambdas.substringBetween

fun main() {
    Day07(test=false).showResult()
}


class Day07(test: Boolean) : PuzzleSolverAbstract(test, puzzleName="Lava Flows", hasInputFile = true) {

    private val instructionMap = inputLines.map { Instruction.of(it) }.associateBy { it.name }

    override fun resultPartOne(): Any {
        val location = instructionMap["SHOVEL"]!!.getPosition(instructionMap)
        return "${location.x},${location.y}"
    }

    override fun resultPartTwo(): Any {
//        val dep = instructionMap.values.flatMap {it.getDependingNames()}.toSet()
//        val src = instructionMap.keys
//        return (dep - src).size

        /*
         * There are names in the list, that does not have an instruction. Makes it hard
         * Probably you need a mathsolver or something: 264 equations with 264 unknowns
         */
        if (test)
            return "no solution for test, only for real"

        return "TODO"
//        val location = instructionMap["X"]!!.getPosition(instructionMap)
//        return "${location.x},${location.y}"
    }
}


abstract class Instruction(val name: String) {
    companion object {
        val positionMap = mutableMapOf<String, Point>()

        fun of(input: String): Instruction {
            return when {
                input.contains("at") -> InstructionAt.of(input)
                input.contains("from") -> InstructionFrom.of(input)
                input.contains("between") -> InstructionBetween.of(input)
                else -> throw IllegalArgumentException("Unknown input.")
            }
        }
    }

    abstract fun getPosition(instructionMap: Map<String, Instruction>): Point
    abstract fun getDependingNames() : List<String>
}

//A is at 10606,13707
class InstructionAt(name: String, val position: Point): Instruction(name) {
    companion object {
        fun of (inputLine: String): InstructionAt {
            return InstructionAt (
            inputLine.substringBefore(" is at ").trim(),
            pos(inputLine.substringAfter(" is at ") )
            )
        }
    }

    override fun getPosition(instructionMap: Map<String, Instruction>):Point {
        if (!positionMap.containsKey(name))
            positionMap[name] = position
        return positionMap[name]!!
    }

    override fun getDependingNames() = emptyList<String>()

    override fun toString(): String =
        "$name is at $position"
}

//B is +17,-161 from A
class InstructionFrom(name: String, val delta: Point, val from: String): Instruction(name) {
    companion object {
        fun of (inputLine: String): InstructionFrom {
            return InstructionFrom (
                inputLine.substringBefore(" is ").trim(),
                pos(inputLine.substringBetween(" is ", " from ") ),
                inputLine.substringAfter(" from ")
            )
        }
    }

    override fun getPosition(instructionMap: Map<String, Instruction>): Point {
        if (!positionMap.containsKey(name)) {
            val ins = instructionMap[from]!!
            val positionFrom = ins.getPosition(instructionMap)
            positionMap[name] = positionFrom.plus(delta)
        }
        return positionMap[name]!!
    }

    override fun getDependingNames() = listOf(from)

    override fun toString(): String =
        "$name is $delta from $from"
}

//SHOVEL is between F and C
class InstructionBetween(name: String, val first: String, val second: String): Instruction(name) {
    companion object {
        fun of (inputLine: String): InstructionBetween {
            return InstructionBetween (
                inputLine.substringBefore(" is ").trim(),
                inputLine.substringBetween(" is between ", " and ").trim(),
                inputLine.substringAfter(" and ").trim()
            )
        }
    }

    override fun getPosition(instructionMap: Map<String, Instruction>): Point {
        if (!positionMap.containsKey(name)) {
            val left = instructionMap[first]!!
            val right = instructionMap[second]!!
            val leftPosition = left.getPosition(instructionMap)
            val rightPosition = right.getPosition(instructionMap)
            positionMap[name] = pos((leftPosition.x+rightPosition.x)/2, (leftPosition.y+rightPosition.y)/2)
        }
        return positionMap[name]!!
    }

    override fun getDependingNames() = listOf(first, second)

    override fun toString(): String =
        "$name is between $first and $second"
}


