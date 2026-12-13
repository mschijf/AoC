package adventofcode.year2026

import adventofcode.PuzzleSolverAbstract
import tool.mylambdas.substringBetween

fun main() {
    Day05(test=false).showResult()
}

class Day05(test: Boolean) : PuzzleSolverAbstract(test, puzzleName="Rhythmic Factory", hasInputFile = true) {

    val instructionList = inputLines.first().split(" ").map { it.substringBetween("[", "]") }

    override fun resultPartOne(): Any {
        return ugly().sumOf { it.toLong() }
    }

    override fun resultPartTwo(): Any {
        var res = emptySet<String>()
        var newRes = setOf("0")
        while (newRes.size > res.size) {
            res = newRes
            newRes = res.uglyAll()
        }
        return res.sumOf { it.toLong() }
    }

    private fun String.execute(instruction: String): String {
        when(instruction.substringBetween("[", "]")) {
            "oct" -> {
                val res = this.toLong().toString(8)
                if (res.length <= 4)
                    return res
                return this
            }
            "bksp" -> return if (this.length > 1) this.dropLast(1) else "0"
            else -> when(instruction.first()) {
                '/' -> return (this.toLong() / instruction.drop(1).toLong()).toString()
                '*' -> {
                    val res = (this.toLong() * instruction.drop(1).toLong()).toString()
                    if (res.length <= 4)
                        return res
                    return this
                }
                else -> {
                    if (instruction.length == 4 && instruction[1] == '-' && instruction[2] == '>') {
                        return this.replace(instruction[0], instruction[3])
                    } else {
                        if (this.length >= 4)
                            return this
                        return if (this == "0") instruction else this + instruction
                    }
                }
            }
        }
    }

    private fun ugly(): Set<String> {
        val resultSet = mutableSetOf<String>("0")
        for (i in instructionList.indices) {
            for (j in instructionList.indices) {
                for (k in instructionList.indices) {
                    val x = "0".execute(instructionList[i])
                    val y = x.execute(instructionList[j])
                    val z = y.execute(instructionList[k])
                    resultSet.add(x)
                    resultSet.add(y)
                    resultSet.add(z)
                }
            }
        }
        return resultSet
    }

    private fun Set<String>.uglyAll(): Set<String> {
        val xx = this.flatMap { value -> instructionList.map { instr -> value.execute(instr) }.toSet() }.toSet()
        return xx
    }

}


