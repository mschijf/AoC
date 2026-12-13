package adventofcode.year2026

import adventofcode.PuzzleSolverAbstract

fun main() {
    Day04(test=false).showResult()
}

class Day04(test: Boolean) : PuzzleSolverAbstract(test, puzzleName="Perilous Pier", hasInputFile = true) {


    override fun resultPartOne(): Any {
        val barcodeList = inputLines
        return barcodeList.sumOf { it.findBestPrefixLength() }
//        return barcodeList.map { Pair(it, it.minimumInstruction().length) }
//        return barcodeList.maxOf{ it.count {ch -> ch  == '?'} }
    }

    override fun resultPartTwo(): Any {
        val barcode = inputLines.reduce { line, acc -> line + acc}
        return barcode.findBestPrefixLength()
    }

    private fun String.findBestPrefixLength(): Int {
        for (prefixLength in 1 .. this.length) {
            if ((1..prefixLength).all { i -> this.fit(this[i - 1], i - 1, prefixLength) })
                return prefixLength
        }
        return this.length
    }

    private fun String.fit(ch: Char, start: Int, prefixLength: Int) : Boolean {
        var must = ch
        for (i in start .. this.length-1 step prefixLength) {
            if (this[i] != must)
                if (must == '?')
                    must = this[i]
                else if (this[i] != '?')
                    return false
        }
        return true
    }

// Solution below was solution workable for first excercise, but way too slow for second.

//    private fun String.minimumInstruction(): String {
//        for (i in 1..this.length) {
//            var result = this.take(i).toString()
//            result.possibilitiesList().forEach { possibility ->
//                val expanded = possibility.repeat(this.length / possibility.length + 1).take(this.length)
//                if (expanded.equalWithJoker(this))
//                    return possibility
//            }
//        }
//        return this
//    }
//
//    private fun String.equalWithJoker(target: String): Boolean {
//        this.forEachIndexed { i, c ->
//            if (target[i] != '?' && c != target[i])
//                return false
//        }
//        return true
//    }
//
//    private fun String.possibilitiesList(): List<String> {
//        if (this.isEmpty()) {
//            return listOf(this)
//        }
//        if (this[0] != '?')
//            return this.drop(1).possibilitiesList().map {this[0] + it}
//        return "roygbv".flatMap { chp ->
//            this.drop(1).possibilitiesList().map  {chp + it}
//        }
//    }

}


