package smarty

class Neuron(val weights: DoubleArray, val bias: Double) {}

class Layer(val neurons: Array<Neuron>) {
    fun dot(input: Array<DoubleArray>): Array<DoubleArray> {
        val weights = neurons.map { it.weights }.toTypedArray()
        val biases = neurons.map { it.bias }.toDoubleArray()
        println("i=${input.contentDeepToString()}, wT=${transpose(weights).contentDeepToString()}, b=${biases.contentToString()}")
        var output = dot(input, transpose(weights))
        println("o=${output.contentDeepToString()}")
        add(output, biases)
        
        return output
    }
}

class NeuralNetwork(val layers: Array<Layer>) {
    fun process(input: Array<DoubleArray>): Array<DoubleArray> {
        var output = input
        for (layer in layers) {
            output = layer.dot(output)
        }
        
        return output
    }
}

fun main() {
    println("Starting Smarty Neud Test Code...")
    
    val m1 = arrayOf(
        doubleArrayOf(1.0, 2.0, 3.0),
        doubleArrayOf(4.0, 5.0, 6.0)
    )
    
    val m2 = arrayOf(
        doubleArrayOf(7.0, 8.0),
        doubleArrayOf(9.0, 10.0),
        doubleArrayOf(11.0, 12.0)
    )
    
    val dotResult = dot(m1, m2)
    println(dotResult.contentDeepToString()) // Output: [[58.0, 64.0], [139.0, 154.0]]
    
    val transResult = transpose(m1)
    println(transResult.contentDeepToString()) // Output: [[1.0, 4.0], [2.0, 5.0], [3.0, 6.0]]
    
    // Notes:
    // dot(x, transpose(w)) where x is input and w is weight matrix
    // layer made of neurons
    // each neuron consists of a vector of weights and a bias
    // output_n = dot(output_n-1, transpose(w_n)) + bias_n
    val network = NeuralNetwork(arrayOf(
        Layer(arrayOf(
            Neuron(doubleArrayOf(0.2, 0.8, -0.5), 0.1),
            Neuron(doubleArrayOf(-0.3, 0.5, 0.7), -0.2)
        )),
        Layer(arrayOf(
            Neuron(doubleArrayOf(0.6, -0.1), 0.3)
        ))
    ))
    
    val output = network.process(arrayOf(
        doubleArrayOf(1.0, 2.0, 3.0),
            doubleArrayOf(4.0, 5.0, 6.0)))
    println(output.contentDeepToString())
}

fun dot(m1: Array<DoubleArray>, m2: Array<DoubleArray>): Array<DoubleArray> {
    if (m1[0].size != m2.size) {
        throw IllegalArgumentException("Matrix dimensions do not match for multiplication.")
    }
    
    val result = Array(m1.size) { DoubleArray(m2[0].size) }
    for (i in m1.indices) {
        for (j in m2[0].indices) {
            var sum = 0.0
            for (k in m1[0].indices) {
                sum += m1[i][k] * m2[k][j]
            }
            result[i][j] = sum
        }
    }
    
    return result
}

fun add(m: Array<DoubleArray>, b: DoubleArray): Array<DoubleArray> {
    if (m[0].size != b.size) {
        throw IllegalArgumentException("Matrix dimensions do not match for addition.")
    }
    
    for (i in m.indices) {
        for (j in m[0].indices) {
            m[i][j] += b[j]
        }
    }
    
    return m
}

fun transpose(m: Array<DoubleArray>): Array<DoubleArray> {
    val result = Array(m[0].size) { DoubleArray(m.size) }
    for (i in m[0].indices) {
        for (j in m.indices) {
            result[i][j] = m[j][i]
        }
    }
    
    return result
}
