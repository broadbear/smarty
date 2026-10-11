package smarty

import kotlin.test.Test
import kotlin.test.Ignore
import kotlin.test.assertEquals
import kotlinx.coroutines.*
import kotlin.random.Random

class MatrixTest {
    @Test
    fun `equals`() {
        val m1 = Matrix(arrayOf(intArrayOf(1, 2, 3),intArrayOf(4, 5, 6),intArrayOf(7, 8, 9)))
        val m2 = Matrix(arrayOf(intArrayOf(1, 2, 3),intArrayOf(4, 5, 6),intArrayOf(7, 8, 9)))
        assertEquals(m1, m2, "matrix equality")
    }

    @Test
    fun `multiply`() {
        val m1 = Matrix(arrayOf(intArrayOf(1, 1, 1), intArrayOf(1, 1, 1)))
        val m2 = Matrix(arrayOf(intArrayOf(1, 1), intArrayOf(1, 1), intArrayOf(1, 1)))
        val m3 = runBlocking {
            m1.mult(m2)
        }
        
        val expected = Matrix(arrayOf(intArrayOf(3, 3), intArrayOf(3, 3)))
        println("m1: ${m1.contentDeepToString()}")
        println("m2: ${m2.contentDeepToString()}")
        println("m3: ${m3.contentDeepToString()}")
        assertEquals(expected, m3, "matrix multiplication")
    }

    @Ignore("Extremely large stress test; requires very high memory/CPU and should be run manually only.")
    @Test
    fun `multiply randomized huge matrices 100000x50000 and 50000x100000`() {
        val random = Random(42)

        val m1 = Matrix(Array(100_000) {
            IntArray(50_000) { random.nextInt(0, 10) }
        })

        val m2 = Matrix(Array(50_000) {
            IntArray(100_000) { random.nextInt(0, 10) }
        })

        val result = runBlocking {
            m1.mult(m2)
        }

        assertEquals(100_000, result.m, "result row count")
        assertEquals(100_000, result.n, "result column count")
    }
}
