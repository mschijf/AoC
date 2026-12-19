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
        val eqSolver = SolveEquationList.of(instructionList)
        eqSolver.solve()

        if (test) {
            val result = eqSolver.getValueForVariable("SHOVEL")
            println("${result.first.toLong()},${result.second.toLong()}")
            return "no solution for test, only for real - reprinting SHOVEL"
        }

        val result = eqSolver.getValueForVariable("X")
        return "${result.first.toLong()},${result.second.toLong()}"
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

    val checkedEquationList = mutableListOf<Pair<String, Equation>>()

    companion object {
        fun of(instructionList: List<Instruction>): SolveEquationList {
            return SolveEquationList(instructionList.map { Equation.of(it) })
        }
    }

    fun getValueForVariable(variableName: String): Pair<Double, Double> {
        val eq = checkedEquationList.first{ it.first == variableName }.second
        val factor = eq.terms[variableName]!!
        val result = eq.rhs
        return Pair(result.first / factor, result.second / factor)
    }



    /*
     * er is een lijst met vergelijkingen. Iedere vegelijking heeft één 'mainVariabele'
     * we houden bij een lijst van checked vergelijkingen - in het begin is die leeg
     * Stel er zitten drie vergelijkinge in checked.
     *   vgl 1: heeft x als main variabele, vgl 2: y en vgl 3: z
     *   tevens is er voor gezorgd dat vgl1 geen y en z heeft, vgl 2 geen x en z, en vgl3 geen z en y
     *
     *   dan gaan we met vgl 4 aan de slag, met mainvariable q
     *      als eerste gaan we de mainvariabelen van de eerste drie vergelijkingen elimineren in vgl 4
     *      ga na dat vgl 4 dan geen x, y en z heeft
     *      daarna gaan we bij 3 checked equations mbv vgl 4, variabele q elimineren
     *      en dan stoppen we vgl 4 ook in de checked vergelijkingen
     *
     *   het resultaat is dat er nu in checked vergelijkineg, vier vgl zitten
     *       de eerste heeft x, maar geen y, z en q)
     *       de tweede heeft y, maar geen x, z en q
     *       de derde  heeft z, maar geen x, y en q
     *       de vierde heeft q, maar geen x, y en z
     *
     * en zo kunnen we alle vergelijkingen oppakken
     */
    fun solve() {
        for (useEquation in eqList) {

            for ((mainVariable, eq) in checkedEquationList) {
                useEquation.eliminate(mainVariable, eq)
            }

            val eqMainVariable = useEquation.terms.keys.firstOrNull() ?: continue

            for ((_, equation) in checkedEquationList) {
                equation.eliminate(eqMainVariable, useEquation)
            }
            checkedEquationList.add( Pair(eqMainVariable, useEquation))
        }
    }
}


class Equation(
    val terms: MutableMap<String, Double>,
    var rhs: Pair<Double, Double>) {

    private val EPS = 1e-9


    fun eliminate(mainVariable: String, other: Equation) {
        val coefficientOfVariableToBeEliminated = terms[mainVariable] ?: return //if to be eliminated variable is not in this equation, then skip it

        val factor = coefficientOfVariableToBeEliminated / other.terms[mainVariable]!! //?:throw Exception ("Not possible")

        other.terms.forEach { (name, coefficient) ->
            terms[name] = (terms[name]?:0.0) - factor * coefficient
        }

        rhs = Pair(rhs.first - factor * other.rhs.first, rhs.second - factor * other.rhs.second)

        terms.remove(mainVariable)

        // check for coefficents that became very small due to Floating point arithmetic.
        // Theoretically, they should be 0, and cna therefore be removed
        terms.entries.removeAll { (_, coeff) -> kotlin.math.abs(coeff) <= EPS }
    }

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

    override fun toString(): String {
        val res = StringBuilder()
        for ((name, coeff) in terms) {
            res.append("$coeff$name + ")
        }
        res.deleteAt(res.length-2).append("= $rhs")
        return res.toString()
    }

}
