package adventofcode.year2026

import adventofcode.PuzzleSolverAbstract
import tool.coordinate.twodimensional.Point
import tool.coordinate.twodimensional.pos

fun main() {
    Day03(test=false).showResult()
}

class Day03(test: Boolean) : PuzzleSolverAbstract(test, puzzleName="Foggy Forest", hasInputFile = true) {

    val treePositionSet = inputAsGrid().filterValues { it == '#' }.keys

    override fun resultPartOne(): Any {
        return treePositionSet.sumOf { treePos -> treePos.onStartOfSquares()  }
    }

    override fun resultPartTwo(): Any {
        return treePositionSet.sumOf { treePos -> treePos.onStartOfRotatedSquares()  }
    }

    private fun Point.onStartOfSquares(): Int {
        return treePositionSet.filter { it.y == this.y && it.x > this.x }.count { upperRight ->
            val lowerY = this.y + upperRight.x - this.x
            pos(this.x, lowerY) in treePositionSet && pos(upperRight.x, lowerY) in treePositionSet
        }
    }

    private fun Point.onStartOfRotatedSquares(): Int {
        return treePositionSet.filter { it.y >= this.y && it.x > this.x }.count { upperRight ->
            val dx = upperRight.x - this.x
            val dy = upperRight.y - this.y
            pos(upperRight.x-dy, upperRight.y+dx) in treePositionSet && pos(this.x-dy, this.y+dx) in treePositionSet
        }
    }
}


