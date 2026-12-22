package smarty

import kotlin.test.Test
import kotlin.test.Ignore
import kotlin.test.assertEquals
import kotlinx.coroutines.*
import kotlinx.coroutines.test.runTest
import kotlin.random.Random
import kotlin.system.measureTimeMillis

class MatrixTest {
    @Test
    fun `equals`() {
        val m1 = Matrix(arrayOf(doubleArrayOf(1.0, 2.0, 3.0), doubleArrayOf(4.0, 5.0, 6.0), doubleArrayOf(7.0, 8.0, 9.0)))
        val m2 = Matrix(arrayOf(doubleArrayOf(1.0, 2.0, 3.0), doubleArrayOf(4.0, 5.0, 6.0), doubleArrayOf(7.0, 8.0, 9.0)))
        assertEquals(m1, m2, "matrix equality")
    }

    @Test
    fun `multiply`() = runTest {
        val m1 = Matrix(arrayOf(doubleArrayOf(1.0, 2.0, 3.0), doubleArrayOf(4.0, 5.0, 6.0)))
        val m2 = Matrix(arrayOf(doubleArrayOf(1.0, 2.0), doubleArrayOf(3.0, 4.0), doubleArrayOf(5.0, 6.0)))
        val m3 = m1.multAsync(m2)
        
        val expected = Matrix(arrayOf(doubleArrayOf(22.0, 28.0), doubleArrayOf(49.0, 64.0)))
        println("m1: ${m1.contentDeepToString()}")
        println("m2: ${m2.contentDeepToString()}")
        println("m3: ${m3.contentDeepToString()}")
        assertEquals(expected, m3, "matrix multiplication")
    }

    @Ignore("Extremely large stress test; requires very high memory/CPU and should be run manually only.")
    @Test
    fun `multiply randomized huge matrices 100000x50000 and 50000x100000`() = runTest {
        val random = Random(42)

        val m1 = Matrix(Array(100_000) {
            DoubleArray(50_000) { random.nextDouble(0.0, 10.0) }
        })

        val m2 = Matrix(Array(50_000) {
            DoubleArray(100_000) { random.nextDouble(0.0, 10.0) }
        })

        val result = m1.multAsync(m2)

        assertEquals(100_000, result.m, "result row count")
        assertEquals(100_000, result.n, "result column count")
    }

//    @Ignore("Manual benchmark only; run explicitly with --tests for timing comparison.")
    @Test
    fun `report timing difference between sync and async multiply on large random matrices`() = runBlocking {
        val random = Random(1234)
        val rowsA = 2000
        val shared = 2000
        val colsB = 2000

        val m1 = Matrix(Array(rowsA) { DoubleArray(shared) { random.nextDouble(0.0, 1.0) } })
        val m2 = Matrix(Array(shared) { DoubleArray(colsB) { random.nextDouble(0.0, 1.0) } })

        val syncTimeMs = measureTimeMillis {
            val syncResult = m1.mult(m2)
            assertEquals(rowsA, syncResult.m, "sync result row count")
            assertEquals(colsB, syncResult.n, "sync result column count")
        }

        val asyncTimeMs = measureTimeMillis {
            val asyncResult = async { m1.multAsync(m2) }.await()
            assertEquals(rowsA, asyncResult.m, "async result row count")
            assertEquals(colsB, asyncResult.n, "async result column count")
        }

        val diffMs = syncTimeMs - asyncTimeMs
        val speedup = if (asyncTimeMs > 0) syncTimeMs.toDouble() / asyncTimeMs else Double.POSITIVE_INFINITY

        println("sync mult time: ${syncTimeMs}ms")
        println("async mult time: ${asyncTimeMs}ms")
        println("time difference (sync - async): ${diffMs}ms")
        println("speedup (sync/async): ${"%.2f".format(speedup)}x")
    }
    
    @Test
    fun `transpose`() {
        val m = Matrix(arrayOf(doubleArrayOf(1.0, 2.0, 3.0, 4.0), doubleArrayOf(5.0, 6.0, 7.0, 8.0)))
        val mt = m.transpose()
        val expected = Matrix(arrayOf(doubleArrayOf(1.0, 5.0), doubleArrayOf(2.0, 6.0), doubleArrayOf(3.0, 7.0), doubleArrayOf(4.0, 8.0)))
        assertEquals(expected, mt, "matrix transpose")
    }
}
