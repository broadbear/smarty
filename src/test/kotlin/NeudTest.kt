package smarty

import kotlin.test.Test
import kotlin.test.assertEquals

class NeudTest {
    @Test
    fun `dot multiplies two matrices`() {
        val m1 = arrayOf(
            doubleArrayOf(1.0, 2.0, 3.0),
            doubleArrayOf(4.0, 5.0, 6.0)
        )
        val m2 = arrayOf(
            doubleArrayOf(7.0, 8.0),
            doubleArrayOf(9.0, 10.0),
            doubleArrayOf(11.0, 12.0)
        )

        val actual = MatrixOps.dot(m1, m2)
        val expected = arrayOf(
            doubleArrayOf(58.0, 64.0),
            doubleArrayOf(139.0, 154.0)
        )

        assertMatrixEquals(expected, actual)
    }

    @Test
    fun `add applies column biases across each row`() {
        val matrix = arrayOf(
            doubleArrayOf(1.0, 2.0),
            doubleArrayOf(4.0, 5.0)
        )
        val biases = arrayOf(
            doubleArrayOf(10.0),
            doubleArrayOf(-1.0)
        )

        val actual = MatrixOps.add(matrix, biases)
        val expected = arrayOf(
            doubleArrayOf(11.0, 1.0),
            doubleArrayOf(14.0, 4.0)
        )

        assertMatrixEquals(expected, actual)
    }

    @Test
    fun `transpose swaps rows and columns`() {
        val input = arrayOf(
            doubleArrayOf(1.0, 2.0, 3.0),
            doubleArrayOf(4.0, 5.0, 6.0)
        )

        val actual = MatrixOps.transpose(input)
        val expected = arrayOf(
            doubleArrayOf(1.0, 4.0),
            doubleArrayOf(2.0, 5.0),
            doubleArrayOf(3.0, 6.0)
        )

        assertMatrixEquals(expected, actual)
    }

    @Test
    fun `max reduces by row with keep dims`() {
        val input = arrayOf(
            doubleArrayOf(1.0, 2.0, 3.0, 2.5),
            doubleArrayOf(2.0, 5.0, -1.0, 2.0),
            doubleArrayOf(-1.5, 2.7, 3.3, -0.8)
        )

        val actual = MatrixOps.max(input, MatrixOps.Axis.ROW, keepDims = true)
        val expected = arrayOf(
            doubleArrayOf(3.0),
            doubleArrayOf(5.0),
            doubleArrayOf(3.3)
        )

        assertMatrixEquals(expected, actual)
    }

    @Test
    fun `max reduces by row without keep dims`() {
        val input = arrayOf(
            doubleArrayOf(1.0, 2.0, 3.0, 2.5),
            doubleArrayOf(2.0, 5.0, -1.0, 2.0),
            doubleArrayOf(-1.5, 2.7, 3.3, -0.8)
        )

        val actual = MatrixOps.max(input, MatrixOps.Axis.ROW, keepDims = false)
        val expected = arrayOf(
            doubleArrayOf(3.0, 5.0, 3.3)
        )

        assertMatrixEquals(expected, actual)
    }

    @Test
    fun `max reduces by column with keep dims`() {
        val input = arrayOf(
            doubleArrayOf(1.0, 2.0, 3.0, 2.5),
            doubleArrayOf(2.0, 5.0, -1.0, 2.0),
            doubleArrayOf(-1.5, 2.7, 3.3, -0.8)
        )

        val actual = MatrixOps.max(input, MatrixOps.Axis.COLUMN, keepDims = true)
        val expected = arrayOf(
            doubleArrayOf(2.0, 5.0, 3.3, 2.5)
        )

        assertMatrixEquals(expected, actual)
    }

    @Test
    fun `max reduces by column without keep dims`() {
        val input = arrayOf(
            doubleArrayOf(1.0, 2.0, 3.0, 2.5),
            doubleArrayOf(2.0, 5.0, -1.0, 2.0),
            doubleArrayOf(-1.5, 2.7, 3.3, -0.8)
        )

        val actual = MatrixOps.max(input, MatrixOps.Axis.COLUMN, keepDims = false)
        val expected = arrayOf(
            doubleArrayOf(2.0),
            doubleArrayOf(5.0),
            doubleArrayOf(3.3),
            doubleArrayOf(2.5)
        )

        assertMatrixEquals(expected, actual)
    }

    @Test
    fun `sum reduces by row with keep dims`() {
        val input = arrayOf(
            doubleArrayOf(1.0, 2.0, 3.0, 2.5),
            doubleArrayOf(2.0, 5.0, -1.0, 2.0),
            doubleArrayOf(-1.5, 2.7, 3.3, -0.8)
        )

        val actual = MatrixOps.sum(input, MatrixOps.Axis.ROW, keepDims = true)
        val expected = arrayOf(
            doubleArrayOf(8.5),
            doubleArrayOf(8.0),
            doubleArrayOf(3.7)
        )

        assertMatrixEquals(expected, actual)
    }

    @Test
    fun `sum reduces by row without keep dims`() {
        val input = arrayOf(
            doubleArrayOf(1.0, 2.0, 3.0, 2.5),
            doubleArrayOf(2.0, 5.0, -1.0, 2.0),
            doubleArrayOf(-1.5, 2.7, 3.3, -0.8)
        )

        val actual = MatrixOps.sum(input, MatrixOps.Axis.ROW, keepDims = false)
        val expected = arrayOf(
            doubleArrayOf(8.5, 8.0, 3.7)
        )

        assertMatrixEquals(expected, actual)
    }

    @Test
    fun `sum reduces by column with keep dims`() {
        val input = arrayOf(
            doubleArrayOf(1.0, 2.0, 3.0, 2.5),
            doubleArrayOf(2.0, 5.0, -1.0, 2.0),
            doubleArrayOf(-1.5, 2.7, 3.3, -0.8)
        )

        val actual = MatrixOps.sum(input, MatrixOps.Axis.COLUMN, keepDims = true)
        val expected = arrayOf(
            doubleArrayOf(1.5, 9.7, 5.3, 3.7)
        )

        assertMatrixEquals(expected, actual)
    }

    @Test
    fun `sum reduces by column without keep dims`() {
        val input = arrayOf(
            doubleArrayOf(1.0, 2.0, 3.0, 2.5),
            doubleArrayOf(2.0, 5.0, -1.0, 2.0),
            doubleArrayOf(-1.5, 2.7, 3.3, -0.8)
        )

        val actual = MatrixOps.sum(input, MatrixOps.Axis.COLUMN, keepDims = false)
        val expected = arrayOf(
            doubleArrayOf(1.5),
            doubleArrayOf(9.7),
            doubleArrayOf(5.3),
            doubleArrayOf(3.7)
        )

        assertMatrixEquals(expected, actual)
    }

    @Test
    fun `sum reduces entire matrix when axis is null`() {
        val input = arrayOf(
            doubleArrayOf(1.0, 2.0, 3.0, 2.5),
            doubleArrayOf(2.0, 5.0, -1.0, 2.0),
            doubleArrayOf(-1.5, 2.7, 3.3, -0.8)
        )

        val actual = MatrixOps.sum(input, null)
        val expected = arrayOf(
            doubleArrayOf(20.2)
        )

        assertMatrixEquals(expected, actual)
    }

    @Test
    fun `relu zeroes negative values`() {
        val relu = Relu()
        val input = arrayOf(
            doubleArrayOf(-1.0, 0.0, 2.5),
            doubleArrayOf(3.1, -4.2, 5.0)
        )

        val actual = relu.forward(input)
        val expected = arrayOf(
            doubleArrayOf(0.0, 0.0, 2.5),
            doubleArrayOf(3.1, 0.0, 5.0)
        )

        assertMatrixEquals(expected, actual)
    }

    @Test
    fun `layer forward applies weights and biases`() {
        val layer = Layer().apply {
            addNeuron(doubleArrayOf(0.2, 0.8, -0.5), 0.1)
            addNeuron(doubleArrayOf(-0.3, 0.5, 0.7), -0.2)
            build()
        }
        val input = arrayOf(
            doubleArrayOf(1.0, 2.0, 3.0),
            doubleArrayOf(4.0, 5.0, 6.0)
        )

        val actual = layer.forward(input)
        val expected = arrayOf(
            doubleArrayOf(0.4, 2.6),
            doubleArrayOf(1.9, 5.3)
        )

        assertMatrixEquals(expected, actual)
    }

    @Test
    fun `exp applies exponential function to each element`() {
        val input = arrayOf(
            doubleArrayOf(0.0, 1.0, 2.0),
            doubleArrayOf(-1.0, 0.5, -0.5)
        )

        val actual = MatrixOps.exp(input)
        val expected = arrayOf(
            doubleArrayOf(1.0, Math.E, Math.exp(2.0)),
            doubleArrayOf(Math.exp(-1.0), Math.exp(0.5), Math.exp(-0.5))
        )

        assertMatrixEquals(expected, actual)
    }

    @Test
    fun `exp with negative values`() {
        val input = arrayOf(
            doubleArrayOf(-5.0, -2.0, -1.0),
            doubleArrayOf(-0.1, 0.0, 0.1)
        )

        val actual = MatrixOps.exp(input)
        val expected = arrayOf(
            doubleArrayOf(Math.exp(-5.0), Math.exp(-2.0), Math.exp(-1.0)),
            doubleArrayOf(Math.exp(-0.1), 1.0, Math.exp(0.1))
        )

        assertMatrixEquals(expected, actual)
    }

    @Test
    fun `exp single element matrix`() {
        val input = arrayOf(
            doubleArrayOf(1.0)
        )

        val actual = MatrixOps.exp(input)
        val expected = arrayOf(
            doubleArrayOf(Math.E)
        )

        assertMatrixEquals(expected, actual)
    }

    @Test
    fun `div applies element-wise division with row divisor`() {
        val numerator = arrayOf(
            doubleArrayOf(4.0, 8.0),
            doubleArrayOf(6.0, 10.0)
        )
        val divisor = arrayOf(
            doubleArrayOf(2.0),
            doubleArrayOf(5.0)
        )

        val actual = MatrixOps.div(numerator, divisor)
        val expected = arrayOf(
            doubleArrayOf(2.0, 4.0),
            doubleArrayOf(1.2, 2.0)
        )

        assertMatrixEquals(expected, actual)
    }

    @Test
    fun `div with floating point values`() {
        val numerator = arrayOf(
            doubleArrayOf(1.5, 2.5, 3.5),
            doubleArrayOf(4.5, 5.5, 6.5)
        )
        val divisor = arrayOf(
            doubleArrayOf(0.5),
            doubleArrayOf(2.5)
        )

        val actual = MatrixOps.div(numerator, divisor)
        val expected = arrayOf(
            doubleArrayOf(3.0, 5.0, 7.0),
            doubleArrayOf(1.8, 2.2, 2.6)
        )

        assertMatrixEquals(expected, actual)
    }

    @Test
    fun `div single row`() {
        val numerator = arrayOf(
            doubleArrayOf(10.0, 20.0, 30.0)
        )
        val divisor = arrayOf(
            doubleArrayOf(5.0)
        )

        val actual = MatrixOps.div(numerator, divisor)
        val expected = arrayOf(
            doubleArrayOf(2.0, 4.0, 6.0)
        )

        assertMatrixEquals(expected, actual)
    }

    @Test
    fun `div single column`() {
        val numerator = arrayOf(
            doubleArrayOf(10.0),
            doubleArrayOf(20.0),
            doubleArrayOf(30.0)
        )
        val divisor = arrayOf(
            doubleArrayOf(2.0),
            doubleArrayOf(5.0),
            doubleArrayOf(3.0)
        )

        val actual = MatrixOps.div(numerator, divisor)
        val expected = arrayOf(
            doubleArrayOf(5.0),
            doubleArrayOf(4.0),
            doubleArrayOf(10.0)
        )

        assertMatrixEquals(expected, actual)
    }

    private fun assertMatrixEquals(expected: Array<DoubleArray>, actual: Array<DoubleArray>) {
        assertEquals(expected.size, actual.size, "row count")
        expected.indices.forEach { rowIndex ->
            assertEquals(expected[rowIndex].size, actual[rowIndex].size, "column count for row $rowIndex")
            expected[rowIndex].indices.forEach { colIndex ->
                assertEquals(
                    expected[rowIndex][colIndex],
                    actual[rowIndex][colIndex],
                    1.0e-9,
                    "value mismatch at [$rowIndex][$colIndex]"
                )
            }
        }
    }
}
