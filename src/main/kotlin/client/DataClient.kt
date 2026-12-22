package smarty

import io.nats.client.Connection
import io.nats.client.JetStream
import io.nats.client.JetStreamApiException
import io.nats.client.JetStreamManagement
import io.nats.client.Nats
import io.nats.client.api.StorageType
import io.nats.client.api.StreamConfiguration
import java.nio.ByteBuffer

object DataClientFactory {
    enum class ClientType {
        MEMORY,
        LOCAL_NATS
    }

    fun create(type: ClientType): DataClient =
        when (type) {
            ClientType.LOCAL_NATS -> LocalNatsClient().init()
            else -> throw IllegalArgumentException("Invalid client type")
        }
}

interface DataClient : AutoCloseable {
    fun storeWeightGroup(
        layer: String,
        group: Int,
        start: Int,
        end: Int,
        weights: Array<DoubleArray>,
        biases: Array<DoubleArray>
    ): Long

    fun retrieveWeightGroup(
        layer: String,
        group: Int
    ): Array<DoubleArray>
}

class LocalNatsClient : DataClient {
    private val STREAM = "PARAMETERS"
    private val SUBJECT_PREFIX = "layers"
    private lateinit var nc: Connection
    private lateinit var jsm: JetStreamManagement
    private lateinit var js: JetStream

    fun init(): DataClient {
        nc = Nats.connect("nats://localhost:4222")
        jsm = nc.jetStreamManagement()
        js = nc.jetStream()

        val config = StreamConfiguration.builder()
            .name(STREAM)
            .subjects("layers.*.*")
            .storageType(StorageType.File)
            .maxMessagesPerSubject(10)
            .build()

        val exists = try {
            jsm.getStreamInfo(STREAM)
            true
        } catch (e: JetStreamApiException) {
            if (e.apiErrorCode == 10059) false else throw e
        }

        if (!exists) {
            jsm.addStream(config)
        }

        return this
    }

    override fun storeWeightGroup(
        layer: String,
        group: Int,
        start: Int,
        end: Int,
        weights: Array<DoubleArray>,
        biases: Array<DoubleArray>
    ): Long = js.publish(
        "$SUBJECT_PREFIX.$layer.$group",
        weights.toBytes(start, end)
    ).seqno


    override fun retrieveWeightGroup(
        layer: String,
        group: Int
    ): Array<DoubleArray> =
        jsm.getLastMessage(STREAM, "$SUBJECT_PREFIX.$layer.$group")
            .data
            .toDoubleMatrix()

    override fun close() {
        nc.close()
    }

    fun Array<DoubleArray>.toBytes(start: Int, end: Int): ByteArray {
        val rows = end - start
        val cols = firstOrNull()?.size ?: 0

        require(all { it.size == cols })

        return ByteBuffer.allocate(8 + rows * cols * 8).apply {
            putInt(rows)
            putInt(cols)
            for (row in start until end) {
                for (value in this@toBytes[row]) putDouble(value)
            }
        }.array()
    }

    fun ByteArray.toDoubleMatrix(): Array<DoubleArray> {
        val buffer = ByteBuffer.wrap(this)
        val rows = buffer.int
        val cols = buffer.int

        require(
            rows >= 0 && cols >= 0 &&
                    rows.toLong() * cols == buffer.remaining().toLong() / 8 &&
                    buffer.remaining() % 8 == 0
        ) {
            "Invalid matrix dimentions or payload"
        }

        return Array(rows) {
            DoubleArray(cols) { buffer.double }
        }
    }
}