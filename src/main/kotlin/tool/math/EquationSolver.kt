package tool.math

private const val EPS = 1e-9

class ScalarEquation(terms: Map<String, Double>, rhs: Double): Equation(terms, listOf(rhs))
class VectorEquation(terms: Map<String, Double>, rhs: List<Double>): Equation(terms, rhs)

abstract class Equation(
    val terms: Map<String, Double>,
    val rhs: List<Double>) {

    override fun toString(): String {
        val lhs = terms.entries
            .mapIndexed { index, (name, coeff) ->
                val sign = when {
                    coeff < 0 -> if (index == 0) "-" else " - "
                    index == 0 -> ""
                    else -> " + "
                }
                "$sign${kotlin.math.abs(coeff)}$name"
            }
            .joinToString("")
            .ifEmpty { "?" }

        return "$lhs = ${rhs.singleOrNull() ?: rhs}"
    }
}


/**
 * Solves a system of scalar or vector equations.
 *
 * ## Usage
 *
 * 1. Create equations using either [ScalarEquation] or [VectorEquation].
 *    - A scalar equation has the form `3x + 4y + 5z = 7`.
 *    - A vector equation has the form `3x + 4y + 5z = (7, 8, 9)`,
 *      where the right-hand side represents a three-dimensional vector.
 *
 * 2. Create an [EquationSolver] with a list of equations.
 * 3. Call [solve] to solve the system.
 * 4. Retrieve a variable's solved value using [getValueForSolvedVariable].
 *
 * ## Example
 *
 * ```kotlin
 * val eq1 = ScalarEquation(mapOf("x" to 3.0, "y" to 4.0), 6.0)
 * val eq2 = ScalarEquation(mapOf("x" to 2.0, "y" to 6.0), 0.0)
 *
 * val eqSolver = EquationSolver(listOf(eq1, eq2))
 * eqSolver.solve()
 *
 * println(eqSolver.getValueForSolvedVariable("x"))
 * ```
 *
 * @param eqInputList The equations to solve. All equations must have
 *                    right-hand sides of the same dimension.
 */

class EquationSolver (eqInputList: List<Equation>) {

    init {
        require(eqInputList.isNotEmpty()) { "No equations to solve" }
        val vectorDimension = eqInputList.first().rhs.size
        require(eqInputList.all { it.rhs.size  == vectorDimension })  {
            "Input has equations with different vector lengths"
        }
    }

    private val eqList = eqInputList.map { MutableEquation (it.terms.toMutableMap(), it.rhs.toMutableList()) }.toMutableList()
    private val checkedEquationList = mutableListOf<Pair<String, MutableEquation>>()

    fun getValueForSolvedVariable(variableName: String): List<Double> {
        val eq = checkedEquationList.firstOrNull{ it.first == variableName }?.second?:throw Exception("Cannot find variable in list of solved variables")
        if (eq.terms.size != 1)
            return emptyList()
        val factor = eq.terms[variableName]!!
        return eq.rhs.map { it / factor }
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
     *   het resultaat is dat er nu in checked vergelijkingen, vier vgl zitten
     *       de eerste heeft x, maar geen y, z en q
     *       de tweede heeft y, maar geen x, z en q
     *       de derde  heeft z, maar geen x, y en q
     *       de vierde heeft q, maar geen x, y en z
     *
     * en zo kunnen we alle vergelijkingen oppakken.
     * Als alles gedaan is, dan hebben we dus in checked vergelijkingen uiteindelijk een lijst van vergelijkinegn staan,
     *     elk met nog maar één variabele (de main Variabele). En dus hebben we een oplossing voor de set van vergelijkingen
     *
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

    private class MutableEquation(
        val terms: MutableMap<String, Double>,
        val rhs: MutableList<Double>) {

        fun eliminate(mainVariable: String, other: MutableEquation) {
            val coefficientOfVariableToBeEliminated = terms[mainVariable] ?: return //if to be eliminated variable is not in this equation, then skip it

            val factor = coefficientOfVariableToBeEliminated / other.terms[mainVariable]!! //?:throw Exception ("Not possible")

            other.terms.forEach { (name, coefficient) ->
                terms[name] = (terms[name]?:0.0) - factor * coefficient
            }

            for (i in rhs.indices) {
                rhs[i] -=  factor * other.rhs[i]
            }

            terms.remove(mainVariable)

            // check for coefficents that became very small due to Floating point arithmetic.
            // Theoretically, they should be 0, and cna therefore be removed
            terms.entries.removeAll { (_, coeff) -> kotlin.math.abs(coeff) <= EPS }
        }

    }
}