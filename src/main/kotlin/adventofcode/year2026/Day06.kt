package adventofcode.year2026

import adventofcode.PuzzleSolverAbstract
import tool.coordinate.twodimensional.Point
import tool.coordinate.twodimensional.pos
import kotlin.math.sqrt

fun main() {
    Day06(test=false).showResult()
}

class Day06(test: Boolean) : PuzzleSolverAbstract(test, puzzleName="Obscured Airfield", hasInputFile = true) {

    val adjList = inputLines
        .map { line -> line.split("-") }
        .associate { it.first().toInt() to it.last().split(",").map { it.toInt() } }
        .mapToBidirectional()
    val lightIDs = adjList.keys

    override fun resultPartOne(): Any {
        var tobeChecked = lightIDs.toMutableSet()
        var remove = adjList.filterValues { it.size == 2 }.keys
        tobeChecked -= remove
        while (tobeChecked.size > 1) {
            remove = remove.flatMap { point -> adjList[point]?.toSet() ?: emptySet() }.toSet()
            tobeChecked -= remove
        }
        return tobeChecked
    }

    val gridWidth = sqrt(lightIDs.size.toDouble()).toInt()
    val grid = List(gridWidth) {  MutableList<Int>(gridWidth) { -1 } }
    val coordList = if (test)
        listOf(pos(11,20), pos(10,22), pos(12,20))
    else
        listOf(pos(47,30), pos(29,59), pos(56,35))
    val resultId = if (test) 7 else 2026

    override fun resultPartTwo(): Any {
        for (i in 0..7) {
            makeGrid(variant = i)
            val ll = grid.findCoords()
            val dx = coordList.first().x - ll.first().x
            val dy = coordList.first().y - ll.first().y
            val mappedLl = ll.map {p -> p.plusXY(dx,dy) }
            if (mappedLl == coordList) {
//                println(mappedLl)
                val result = grid.findId(resultId).plusXY(dx, dy)
                return "${result.x},${result.y}"
            }
//            grid.printGrid { "$it " }
//            println("-----------------------")
        }
        return "not found???"
    }

    private fun List<List<Int>>.findCoords(): List<Point> {
        return listOf(this.findId(1), this.findId(2), this.findId(3))
    }

    private fun List<List<Int>>.findId(id: Int): Point {
        grid.forEachIndexed { y, row -> row.forEachIndexed { x, v -> if (v == id) return pos(x,y) } }
        throw IllegalStateException("No if found in grid with id $id")
    }

    private val used = mutableSetOf<Int>()

    private fun makeGrid(variant: Int) {
        used.clear()
        fillTopRow(variant)
        fillLeftCol()
        for (i in 1 until gridWidth) {
            fillNextRow(i)
        }
    }

    private fun fillTopRow(variant: Int) {
        val edge = adjList.filterValues { it.size == 2 }.keys.toList()[variant / 2] //0, 1,2,3
        val next = adjList[edge]!!.toList()[variant % 2]

        grid[0][0] = edge
        grid[0][1] = next

        for (i in 2 until grid[0].size) {
            val x = grid[0][i - 1].getNeighborsWithNeighborCountLessThan(3)
            val y = x.filter { cnd -> cnd != grid[0][i - 2] }
            grid[0][i] = y.first()
        }
        used += grid[0]
    }

    private fun fillLeftCol() {
        val edge = grid[0][0]
        grid[1][0] = adjList[edge]!!.first { it !in used }
        used += grid[1][0]
        for (i in 2 until grid.size) {
            val x = grid[i-1][0].getNeighborsWithNeighborCountLessThan(3)
            val y = x.filter { cnd -> cnd != grid[i-2][0] }
            grid[i][0] = y.first()
            used += grid[i][0]
        }
    }

    private fun fillNextRow(row: Int) {
        for (i in 1 until grid[row].size) {
            val x = grid[row][i-1].getNeighborsWithNeighbor(grid[row-1][i])
            grid[row][i] = x.first {it !in used}
            used += grid[row][i]
        }
    }

    private fun Map<Int, List<Int>>.mapToBidirectional(): Map<Int, List<Int>> {
        val result = this.toMutableMap()//mutableMapOf<Int, List<Int>>()
        this.forEach { (from, toList) ->
            toList.forEach { toPoint ->
                result[toPoint] = result.getOrDefault(toPoint, emptyList())  + listOf(from)
            }
        }
        return result
    }

    private fun Int.getNeighborsWithNeighbor(neighbor: Int): List<Int> {
        return adjList[this]!!.filter { cnd -> adjList[cnd]!!.contains(neighbor) }
    }

    private fun Int.getNeighborsWithNeighborCountLessThan(neighborCount: Int): List<Int> {
        return adjList[this]!!.filter { cnd -> adjList[cnd]!!.size <= neighborCount }
    }

}

private class Grid {

}


