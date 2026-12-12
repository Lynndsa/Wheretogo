package com.example.wheretogo.data.repository

object RouteOptimizer {
    // Open path: fixed start, free finish, no return to start.
    fun optimize(matrix: List<List<Double?>>, n: Int): List<Int> {
        require(n in 3..50 && matrix.size == n && matrix.all { it.size == n })
        fun edge(a: Int, b: Int): Double = matrix[a][b]?.takeIf { it.isFinite() && it >= 0 } ?: Double.POSITIVE_INFINITY
        fun cost(order: List<Int>): Double = order.zipWithNext().sumOf { (a, b) -> edge(a, b) }
        val original = (0 until n).toList()
        if (n <= 12) {
            val count = 1 shl (n - 1)
            val dp = Array(count) { DoubleArray(n) { Double.POSITIVE_INFINITY } }
            val parent = Array(count) { IntArray(n) { -1 } }
            dp[0][0] = 0.0
            for (mask in 0 until count) for (last in 0 until n) {
                if (!dp[mask][last].isFinite()) continue
                for (next in 1 until n) {
                    val bit = 1 shl (next - 1)
                    if (mask and bit != 0) continue
                    val updated = mask or bit
                    val value = dp[mask][last] + edge(last, next)
                    if (value < dp[updated][next]) {
                        dp[updated][next] = value
                        parent[updated][next] = last
                    }
                }
            }
            var mask = count - 1
            var last = (1 until n).minByOrNull { dp[mask][it] }!!
            check(dp[mask][last].isFinite()) { "Нет доступного пути через все места" }
            if (cost(original) <= dp[mask][last]) return original
            val reversed = mutableListOf<Int>()
            while (last != 0) {
                reversed.add(last)
                val previous = parent[mask][last]
                mask = mask xor (1 shl (last - 1))
                last = previous
            }
            return listOf(0) + reversed.asReversed()
        }
        val greedy = mutableListOf(0)
        val remaining = (1 until n).toMutableSet()
        while (remaining.isNotEmpty()) {
            val next = remaining.minByOrNull { edge(greedy.last(), it) }!!
            greedy.add(next)
            remaining.remove(next)
        }
        var best = if (cost(greedy) < cost(original)) greedy.toList() else original
        repeat(30) {
            var candidate = best
            var score = cost(best)
            for (i in 1 until n - 1) for (j in i + 1 until n) {
                val order = best.take(i) + best.subList(i, j + 1).asReversed() + best.drop(j + 1)
                val value = cost(order)
                if (value < score) { candidate = order; score = value }
            }
            if (candidate == best) {
                check(score.isFinite()) { "Не удалось найти доступный порядок" }
                return best
            }
            best = candidate
        }
        check(cost(best).isFinite()) { "Не удалось найти доступный порядок" }
        return best
    }
}
