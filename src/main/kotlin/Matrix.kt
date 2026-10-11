package smarty

import kotlinx.coroutines.*

fun main() {
    val m1 = Matrix(arrayOf(intArrayOf(1, 2, 3),intArrayOf(4, 5, 6),intArrayOf(7, 8, 9)))
    val m2 = Matrix(arrayOf(intArrayOf(1, 2, 3),intArrayOf(4, 5, 6),intArrayOf(7, 8, 9)))
    val m3 = runBlocking {
        m1.mult(m2)
    }
    println(m3.contentDeepToString())
}

class Matrix(val m1: Array<IntArray>) {
    
    val m: Int by lazy {
        m1.size
    }
    
    val n: Int by lazy {
        m1[0].size        
    }
    
    suspend fun mult(m2: Matrix): Matrix = coroutineScope {
        require(n == m2.m) { "Incorrect dimensions ${m2.m}x${m2.n}" }
        
        val mr = Matrix(Array(m) { IntArray(m2.n) { 0 } })

        for (i in 0 until m) {
            for (j in 0 until m2.n) {
                launch(Dispatchers.Default) {
                    for (k in 0 until n) {
                        mr[i][j] += (m1[i][k] * m2[k][j])
                    }
                }
            }
        }

        mr
    }
    
    operator fun get(i: Int): IntArray = m1[i]
    
    fun contentDeepToString(): String = m1.contentDeepToString()
    
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is Matrix) false
        val m2 = other as Matrix
        if (m != m2.m) false
        if (n != m2.n) false
        for (i in 0 until m) {
            for (j in 0 until n) {
                if (this[i][j] != m2[i][j]) return false
            }
        }
        
        return true
    }
}
