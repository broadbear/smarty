package smarty

import java.util.Random

import kotlin.math.exp

interface Forwardable {
    fun forward(input: Array<DoubleArray>): Array<DoubleArray>
}

class Layer(val name: String = ""): Forwardable {
    private var weights: MutableList<DoubleArray> = mutableListOf()
    private var biases: MutableList<MutableList<Double>> = mutableListOf()
    private var weightsT: Array<DoubleArray>? = null
    private var biasesT: Array<DoubleArray>? = null
    var activation: Forwardable? = null
    
    fun addNeuron(weights: DoubleArray, bias: Double) {
        this.weights.add(weights)
        this.biases.getOrNull(0)?.add(bias) ?: this.biases.add(mutableListOf(bias))
    }
    
    fun build() {        
        if (weights.size == 0 || biases.size == 0) return
        weightsT = MatrixOps.transpose(weights.toTypedArray())
        val tmpBiases = biases.map { it.toDoubleArray() }.toTypedArray()
        biasesT = MatrixOps.transpose(tmpBiases)

        DataClientFactory
            .create(DataClientFactory.ClientType.LOCAL_NATS)
            .use { client ->
                val groupSize = 5
                val groups = weightsT!!.size / groupSize
                for (group in 1..groups) {
                    val start = (group - 1) * groupSize
                    val end = if (start + groupSize < weightsT!!.size)
                                    start + groupSize
                                else
                                    weightsT!!.size
                    client.storeWeightGroup(name, group, start, end, weightsT!!, biasesT!!)
                }
            }
    }
    
    override fun forward(input: Array<DoubleArray>): Array<DoubleArray> {
        println("layer=${name}")
        println("i=${input.contentDeepToString()}, wT=${weightsT.contentDeepToString()}, b=${biasesT.contentDeepToString()}")
        var output = MatrixOps.dot(input, weightsT!!)
        MatrixOps.add(output, biasesT!!)
        println("o=${output.contentDeepToString()}")
        activation?.let {
            output = it.forward(output)
        }
        println("oa=${output.contentDeepToString()}")
        return output
    }

    // on build    
    // divide weights and biases by group size, iterate over each group
    // for each group
    // - store weights.size/groupSize weights and biases to 'layers.{name}.{group}
    
    // on forward
    // divide weights and biases by group size, iterate over each group
    // for each group
    // - retrieve group from persist, 'layers.{name}.{group}
    // - dot product inputs with group
    // at this point outputs will be divided into groups,
    //  but all outputs need to be doted with each neuron, 
    //  can this be decomposed in some way?
    
    // join at each layer
    
    // on back propagation
    // 
}

class NeuralNetwork private constructor(val layers: Array<Forwardable>) {
    class Builder() {
        private val layers = mutableListOf<Forwardable>()
        private var currLayer: Layer = Layer()
    
        fun newLayer(name: String = "default"): Builder {
            currLayer.build()
            currLayer = Layer(name)
            layers.add(currLayer)
            return this
        }
        
        fun newRandomLayer(name: String = "default", numInputs: Int, numNeurons: Int): Builder {
            currLayer.build()
            currLayer = Layer(name)
            layers.add(currLayer)
            for (i in 0 until numNeurons) {
                val random = Random()
                val weights = DoubleArray(numInputs) { random.nextGaussian() * 0.01 }
                val bias = 0.0
                currLayer.addNeuron(weights, bias)
            }
            return this
        }
        
        fun addActivation(activation: Forwardable): Builder {
            currLayer.activation = activation
            return this
        }
        
        fun addNeuron(weights: DoubleArray, bias: Double): Builder {
            requireNotNull(currLayer) { "Must call newLayer() before adding neurons." }
            
            currLayer.addNeuron(weights, bias)
            return this
        }
                
        fun build(): NeuralNetwork {
            currLayer.build()
            return NeuralNetwork(layers.toTypedArray())
        }        
    }
    
    fun forward(input: Array<DoubleArray>): Array<DoubleArray> {
        var output = input
        for (layer in layers) {
            output = layer.forward(output)
        }
        
        return output
    }
}

interface Activation {
}

class Relu: Activation, Forwardable {
    override fun forward(input: Array<DoubleArray>): Array<DoubleArray> {
        return input
            .map { row -> row.map { value -> Math.max(0.0, value) }.toDoubleArray() }
            .toTypedArray()
    }
}

class SoftMax: Activation, Forwardable {
    override fun forward(input: Array<DoubleArray>): Array<DoubleArray> {
        val maxByRow = MatrixOps.max(input, MatrixOps.Axis.ROW, keepDims = true)
        val expValues = MatrixOps.exp(MatrixOps.sub(input, maxByRow))
        val probabilities = MatrixOps.div(expValues, MatrixOps.sum(expValues, MatrixOps.Axis.ROW, keepDims = true))
        return probabilities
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
    
    val dotResult = MatrixOps.dot(m1, m2)
    println(dotResult.contentDeepToString()) // Output: [[58.0, 64.0], [139.0, 154.0]]
    
    val transResult = MatrixOps.transpose(m1)
    println(transResult.contentDeepToString()) // Output: [[1.0, 4.0], [2.0, 5.0], [3.0, 6.0]]
    
    println("max testing")
    val inputs = arrayOf(
        doubleArrayOf(1.0, 2.0, 3.0, 2.5),
        doubleArrayOf(2.0, 5.0, -1.0, 2.0),
        doubleArrayOf(-1.5, 2.7, 3.3, -0.8)
    )
    println("input=${inputs.contentDeepToString()}") // Output: [[1.0, 2.0, 3.0, 2.5], [2.0, 5.0, -1.0, 2.0], [-1.5, 2.7, 3.3, -0.8]]  
    val maxByRow = MatrixOps.max(inputs, MatrixOps.Axis.ROW, keepDims = true)
    println("maxByRow=${maxByRow.contentDeepToString()}") // Output: [[3.0], [5.0], [3.3]]
    
    val maxByCol = MatrixOps.max(inputs, MatrixOps.Axis.COLUMN, keepDims = true)
    println("maxByCol=${maxByCol.contentDeepToString()}") // Output: [[2.0, 5.0, 3.3, 2.5]]
    
    println("exp values")
    val expValues = MatrixOps.exp(MatrixOps.sub(inputs, maxByRow))
    println("expValues=${expValues.contentDeepToString()}")
    
    println("probabilities")
    val probabilities = MatrixOps.div(expValues, MatrixOps.sum(expValues, MatrixOps.Axis.ROW, keepDims = true))
    println("probabilities=${probabilities.contentDeepToString()}")
    
    println("sum of probabilities by row")
    val sumProbabilities = MatrixOps.sum(probabilities, MatrixOps.Axis.ROW, keepDims = true)
    println("sums=${sumProbabilities.contentDeepToString()}") // Output: [[1.0], [1.0], [1.0]]
    
    // Notes:
    // dot(x, transpose(w)) where x is input and w is weight matrix
    // layer made of neurons
    // each neuron consists of a vector of weights and a bias
    // output_n = dot(output_n-1, transpose(w_n)) + bias_n
    // Also:
    //  consider perf optimization:
    //  - remove Neuron class, just use 2d arrays in Layer class
    //  inputs = [x11, x12]
    //           [x21, x22]
    //           ...
    //  weights = [w11, w21, w31] <- pre-transposed which avoids extra transpose step, neuron weights in columns
    //            [w12, w22, w32]
    //  biases = [b1]
    //           [b2]
    // todo:
    // - biases may be wrong shape, should be 2d array with one column
    // - create NeuralNetworkBuilder class that allows nueral network instance 
    //   to be built up intuitively, and optimizes under the covers    
    
    // X.w_1 + b_1 -> f_1=Relu(X.w_1 + b_1) -> f_1.w_2 + b_2 -> f_2=SoftMax(f_1.w_2 + b_2)
    println("n2")
    val n2 = NeuralNetwork.Builder()
        .newLayer("layer1")
            .addNeuron(doubleArrayOf(0.2, 0.8), 0.1)
            .addNeuron(doubleArrayOf(-0.3, 0.5), -0.2)
            .addNeuron(doubleArrayOf(-0.3, 0.5), -0.2)            
            .addActivation(Relu())
        .newLayer("layer2")
            .addNeuron(doubleArrayOf(0.6, -0.1, 1.0), 0.3)
            .addNeuron(doubleArrayOf(0.6, -0.1, 1.0), 0.3)
            .addNeuron(doubleArrayOf(0.6, -0.1, 1.0), 0.3)
            .addActivation(SoftMax())
        .build()
    
    val o2 = n2.forward(arrayOf(
        doubleArrayOf(1.0, 2.0),
        doubleArrayOf(4.0, 5.0),
        doubleArrayOf(7.0, 8.0)
    ))
    println("o2=${o2.contentDeepToString()}")
    
    // ex: at the layer level:
    //     self.weights = 0.01 * np.random.rand(n_inputs, n_neurons)
    //     self.biases = np.zeros((1, n_neurons))
    // categorical cross entropy loss function
    // - take softmax outputs, classify each row (which row has highest percentage))
    // - take -log of each row max
    // - take mean of all rows
    println("n3")
    val n3 = NeuralNetwork.Builder()
        .newRandomLayer("layer1", numInputs = 2, numNeurons = 3)
            .addActivation(Relu())
        .newRandomLayer("layer2", numInputs = 3, numNeurons = 3)
            .addActivation(SoftMax())
        .build()

    val o3 = n3.forward(Array(100) {
        doubleArrayOf(Math.random(), Math.random())
    })
    println("o3=${o3.contentDeepToString()}")
    
    println("n4")
    val n4 = NeuralNetwork.Builder()
        .newRandomLayer("layer1", numInputs = 784, numNeurons = 128)
            .addActivation(Relu())
        .newRandomLayer("layer2", numInputs = 128, numNeurons = 10)
            .addActivation(SoftMax())
        .build()
        
    val o4 = n4.forward(Array(5) {
        DoubleArray(784) { Math.random() }
    })
    println("o4=${o4.contentDeepToString()}")
}

class MatrixOps {
    
    enum class Axis {
        COLUMN,
        ROW
    }

    companion object {
        fun dot(m1: Array<DoubleArray>, m2: Array<DoubleArray>): Array<DoubleArray> {
            if (m1[0].size != m2.size) {
                throw IllegalArgumentException("Matrix dimensions do not match for multiplication. m1=${m1.size}x${m1[0].size} m2=${m2.size}x${m2[0].size}")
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

        fun add(a: Array<DoubleArray>, b: Array<DoubleArray>): Array<DoubleArray> {
            if (a[0].size != b.size) {
                throw IllegalArgumentException("Matrix dimensions do not match for addition.")
            }
            
            for (i in a.indices) {
                for (j in a[0].indices) {
                    a[i][j] += b[j][0]
                }
            }
            
            return a
        }

        fun sub(a: Array<DoubleArray>, b: Array<DoubleArray>): Array<DoubleArray> {    
            if (a.size != b.size) {
                throw IllegalArgumentException("Matrix dimensions do not match for subtraction.")
            }
            
            for (i in a.indices) {
                for (j in a[0].indices) {
                    a[i][j] -= b[i][0]
                }
            }
            
            return a
        }

        fun div(a: Array<DoubleArray>, b: Array<DoubleArray>): Array<DoubleArray> {
            if (a.size != b.size) {
            throw IllegalArgumentException("Matrix dimensions do not match for division.")        
            }

            for (i in a.indices) {
                for (j in a[0].indices) {
                    a[i][j] /= b[i][0]
                }
            }
            
            return a
        }

        // fairly numpy compatible
        fun sum(m: Array<DoubleArray>, axis: Axis?, keepDims: Boolean = false): Array<DoubleArray> {
            val result = when (axis) {
                Axis.ROW -> {
                    val sums = m.map { row -> row.sum() }.toDoubleArray()
                    if (keepDims) {
                        sums.map { sum -> doubleArrayOf(sum) }.toTypedArray()
                    } else {
                        arrayOf(sums)
                    }
                }
                Axis.COLUMN -> {
                    val sums = DoubleArray(m[0].size) { colIndex ->
                        m.sumOf { row -> row[colIndex] }
                    }
                    if (keepDims) {
                        arrayOf(sums)
                    } else {
                        sums.map { sum -> doubleArrayOf(sum) }.toTypedArray()
                    }
                }
                null -> {
                    val totalSum = m.sumOf { row -> row.sum() }
                    arrayOf(doubleArrayOf(totalSum))
                }
            }
            
            return result
        }

        fun max(input: Array<DoubleArray>, axis: Axis, keepDims: Boolean = false): Array<DoubleArray> {
            return when (axis) {
                Axis.ROW -> {
                    val maxValues = input.map { row -> row.max() }.toDoubleArray()
                    if (keepDims) {
                        maxValues.map { doubleArrayOf(it) }.toTypedArray()
                    } else {
                        arrayOf(maxValues)
                    }
                }
                Axis.COLUMN -> {
                    val maxValues = DoubleArray(input[0].size) { col ->
                        input.maxOf { row -> row[col] }                
                    }
                    if (keepDims) {
                        arrayOf(maxValues)
                    } else {
                        maxValues.map { doubleArrayOf(it) }.toTypedArray()
                    }
                }
            }
        }

        fun exp(input: Array<DoubleArray>): Array<DoubleArray> {
            return input.map { row -> row.map { kotlin.math.exp(it) }.toDoubleArray() }.toTypedArray()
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
    }
}

