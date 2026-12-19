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
        /*
         * There are names in the list, that does not have an instruction. Makes it hard
         * Probably you need a mathsolver or something: 264 equations with 264 unknowns
         * So I did, created a class that can solve n equations with n unknowns
         */

        val instructionList = inputLines.map { Instruction.of(it) }
        val eqList = SolveEquationList.of(instructionList)
        eqList.solve()

        if (test) {
            println(eqList.checkedEquationMap["SHOVEL"]!!)
            return "no solution for test, only for real - reprinting SHOVEL"
        }

        val factor = eqList.checkedEquationMap["X"]!!.terms["X"]!!
        val result = eqList.checkedEquationMap["X"]!!.rhs
        return "${(result.first / factor).toLong()},${(result.second / factor).toLong()}"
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

//D is between E and B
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

///====================================================================================================================

class SolveEquationList(
    val eqList: List<Equation>) {

    val checkedEquationMap = mutableMapOf<String, Equation>()
    val pivotVars = mutableListOf<Pair<String, Equation>>()

    companion object {
        fun of(instructionList: List<Instruction>): SolveEquationList {
            return SolveEquationList(instructionList.map { Equation.of(it) })
        }
    }

    fun solve() {
        for (useEquation in eqList) {

            for ((mainVariable, eq) in checkedEquationMap) {
                useEquation.eliminate(mainVariable, eq)
            }

            val eqMainVariable = useEquation.terms.keys.firstOrNull() ?: continue

            for (equation in checkedEquationMap.values) {
                equation.eliminate(eqMainVariable, useEquation)
            }
            checkedEquationMap[eqMainVariable] = useEquation
            pivotVars.add(Pair(eqMainVariable, useEquation))
        }
    }

}

private const val EPS = 1e-9

class Equation(
    val terms: MutableMap<String, Double>,
    var rhs: Pair<Double, Double>
) {

    companion object {
        fun of(instr: Instruction): Equation {
            return when (instr) {
                is InstructionAt -> instr.toEquation()
                is InstructionFrom ->  instr.toEquation()
                is InstructionBetween ->  instr.toEquation()
                else -> {throw Exception("unexpected")}
            }
        }

        fun InstructionAt.toEquation(): Equation {
            //    A is at 10606,13707
            return Equation(mutableMapOf(this.name to 1.0), Pair(this.position.x.toDouble(), this.position.y.toDouble()))
        }

        fun InstructionFrom.toEquation(): Equation {
            //    B is +17,-161 from A --> b = a + (17,-161) --> b - a = (17,-161)
            return Equation(mutableMapOf(this.name to 1.0, this.from to -1.0), Pair(this.delta.x.toDouble(), this.delta.y.toDouble()))
        }

        fun InstructionBetween.toEquation(): Equation {
            //    D is between E and B --> d = 0.5(e + b) --> d - 0.5(e + b) = (0,0) --> 2d - e - b = (0,0)
            return Equation(mutableMapOf(this.name to 2.0, this.first to -1.0, this.second to -1.0), Pair(0.0, 0.0))
        }
    }

    fun eliminate(variable: String, other: Equation) {
        val variableToBeEliminated = terms[variable] ?: return //if to be eliminated variable is not in this equation, then skip it

        val factor = variableToBeEliminated / other.terms.getValue(variable)

        other.terms.forEach { (name, coeff) ->
//            terms[name] = terms.getOrDefault(name, 0.0) - factor * coeff
            terms[name] = (terms[name]?:0.0) - factor * coeff
        }

        rhs = Pair(rhs.first - factor * other.rhs.first, rhs.second - factor * other.rhs.second)

        terms.remove(variable)

        // check for coefficents that became very small due to Floating point arithmetic.
        // Theoretically, they should be 0, and cna therefore be removed
        terms.entries.removeAll { (_, coeff) -> kotlin.math.abs(coeff) <= EPS }
    }

    override fun toString(): String {
        val res = StringBuilder()
        for ((name, coeff) in terms) {
            res.append("$coeff$name + ")
        }
        res.deleteAt(res.length-2).append("= $rhs")
        return res.toString()
    }

}
