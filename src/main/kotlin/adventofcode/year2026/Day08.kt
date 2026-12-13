package adventofcode.year2026

import adventofcode.PuzzleSolverAbstract
import tool.primarytype.isLong
import kotlin.math.sqrt

fun main() {
    Day08(test=false).showResult()
}

// see explanation below

class Day08(test: Boolean) : PuzzleSolverAbstract(test, puzzleName="Word Pass", hasInputFile = true) {

    val seed = inputLines[0].substringAfter("Seed: ").trim()
    val passwordLength = inputLines[2].substringAfter("Password length: ").trim().toInt()

    override fun resultPartOne(): Any {
        val passwordStart = inputLines[1].substringAfter("Password start: ").trim().toInt() - 1

        var iteration = 0
        var generated = seed
        while (generated.length < passwordStart + passwordLength) {
            val toCopy = generated.substring(iteration, iteration + iteration+1)
            generated = generated + toCopy.reversed()
            iteration++
        }
        return generated.substring(passwordStart, passwordStart+passwordLength)
    }

    override fun resultPartTwo(): Any {
//        val passwordStart = inputLines[1].substringAfter("Password start: ").trim().toLong() - 1
        val passwordStart = inputLines[1].substringAfter("Password start: ").trim().toLong() - 1 + 100_000_000_000_000
        return (passwordStart until passwordStart+passwordLength).map { getLetter(it)}.joinToString("")
    }

    private fun getLetter(ofPos: Long): Char {
        var current = ofPos
        while (current > seed.length-1) {
            current = current.previousPos()
        }
        return seed[current.toInt()]
    }

    private fun Long.previousPos(): Long {
        val normalizedPos = this - seed.length
        val iteration = squareFormula(normalizedPos+1)
        val top = iteration * (iteration + 1) / 2 - 1
        val distanceToTop = top - normalizedPos
        val divToPrevious = iteration * (iteration - 1) /2
        val prev = top - divToPrevious + distanceToTop
        return prev
    }

    private fun squareFormula(y: Long): Long {
        val abcFormula = -0.5 + sqrt(0.5 * 0.5 + 2.0 * y.toDouble())
        return if (abcFormula.isLong())
            abcFormula.toLong()
        else
            abcFormula.toLong() + 1
    }
}

/*
voor tweede deel ben ik op papier gaan analyseren.
belangrijkste constatering is dat er na iedere iteratie i, i+1 letter er bij komen.
dus na iteratie 1, is er 1 letter achter de seed gekomen, na iteratie 1 + 2 = 3 er bij, na iteratie 5: 1+2+3+4+5
dus na x iteraties zijn er x(x+1)/2 letters bij gekomen.

je kan dan omgekeerd gaan achterhalen waar de letter op positie x vandaan kwam:
1. haal de lengte van de seed af van de positie, pNormalized, en herleidt die naar de iteratie i
   dit doen we door y = x(x+1)/2 om te zetten naar abc-formule, want we weten y.
   het resultaat ronden we af naar boven.
2. in die iteratie (zeg i), zit de hoogste positie pTop op (i+1)*i/2 - 1
3. pTop heeft zijn letter gekregen van de letter op positie (i-1)*i/2 (=divToPrevious) voor pTop
4. de positie net voor pTop, heeft zijn letter gekregen eentje dichterbij (vanwege reverse) en dus op afstand divToPrevious+1
   algemeen: de positie x plaatsen voor pTop heeft zijn letter gekregen op afstand divToPrevious+x
5. en dit is allemaal samengevat in de functie previousPos.
 */
