package smarty

import kotlinx.coroutines.*

fun main() {
    val m1 = Matrix(arrayOf(doubleArrayOf(1.0, 2.0, 3.0), doubleArrayOf(4.0, 5.0, 6.0), doubleArrayOf(7.0, 8.0, 9.0)))
    val m2 = Matrix(arrayOf(doubleArrayOf(1.0, 2.0, 3.0), doubleArrayOf(4.0, 5.0, 6.0), doubleArrayOf(7.0, 8.0, 9.0)))
    val m3 = runBlocking {
        m1.mult(m2)
    }
    println(m3.contentDeepToString())
}

class Matrix(val m1: Array<DoubleArray>) {
    
    val m: Int by lazy {
        m1.size
    }
    
    val n: Int by lazy {
        m1[0].size        
    }

    suspend fun mult(m2: Matrix): Matrix {
        require(n == m2.m) { "Incorrect dimensions ${m2.m}x${m2.n}" }
        
        val mr = Matrix(Array(m) { DoubleArray(m2.n) { 0.0 } })

        for (i in 0 until m) {
            for (j in 0 until m2.n) {
                var sum = 0.0
                for (k in 0 until n) {
                    sum += (m1[i][k] * m2[k][j])
                }
                mr[i][j] = sum
            }
        }

        return mr
    }
    
    suspend fun multAsync(m2: Matrix): Matrix = coroutineScope {
        require(n == m2.m) { "Incorrect dimensions ${m2.m}x${m2.n}" }
        
        val mr = Matrix(Array(m) { DoubleArray(m2.n) { 0.0 } })
        
        val mt = m2.transpose()
        
        var chunkSize = 3
        for (i in 0 until m step chunkSize) {
            launch(Dispatchers.Default) {
                val end = minOf(i + chunkSize, m)
                multSubT(i, end, mt, mr)
            }
        }
        
        mr
    }
    
    fun multSubT(start: Int, end: Int, mt: Matrix, mr: Matrix) {
        require(n == mt.n) { "Incorrect dimensions ${mt.m}x${mt.n}" }

        for (i in start until end) {
            for (j in 0 until mt.m) {
                var sum = 0.0
                for (k in 0 until n) {
                    sum += (m1[i][k] * mt[j][k])
                }
                mr[i][j] = sum
            }
        }
    }
        
    fun transpose(): Matrix {
        val mtArr = Array(n) { DoubleArray(m) { 0.0 } }
        for (i in 0 until m) {
            for (j in 0 until n) {
                mtArr[j][i] = m1[i][j]   
            }
        }
        
        return Matrix(mtArr)
    }
    
    operator fun get(i: Int): DoubleArray = m1[i]
    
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
