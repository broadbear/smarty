package smarty

import kotlin.test.Test
import kotlin.test.assertEquals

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
        val m3 = m1.mult(m2)
        val expected = Matrix(arrayOf(intArrayOf(3, 3), intArrayOf(3, 3)))
        println("m1: ${m1.contentDeepToString()}")
        println("m2: ${m2.contentDeepToString()}")
        println("m3: ${m3.contentDeepToString()}")
        assertEquals(expected, m3, "matrix multiplication")
    }

//    @Test
    fun `failing test`() {
        assertEquals(true, false, "should fail")
    }
}
