package com.example.evchargemanager.car.kuksa

import android.util.Log
import io.grpc.ManagedChannel
import io.grpc.ManagedChannelBuilder
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.eclipse.kuksa.connectivity.databroker.DataBrokerConnection
import org.eclipse.kuksa.connectivity.databroker.DataBrokerConnector

/**
 * Owns the gRPC channel to the KUKSA Databroker. The only class that knows host and port.
 * From the emulator, 10.0.2.2 is the Windows host where Docker publishes port 55555.
 */
class KuksaConnection(
    private val host: String = "10.0.2.2",
    private val port: Int = 55555,
) {
    private val mutex = Mutex()
    private var channel: ManagedChannel? = null
    private var connection: DataBrokerConnection? = null

    /** Returns the open connection, connecting first if needed. Throws if the broker can't be reached. */
    suspend fun get(): DataBrokerConnection = mutex.withLock {
        connection?.let { return it }
        val newChannel = ManagedChannelBuilder.forAddress(host, port)
            .usePlaintext()   // no TLS: matches the broker's --insecure flag
            .build()
        try {
            val newConnection = DataBrokerConnector(newChannel).connect()
            Log.i(TAG, "Connected to KUKSA at $host:$port")
            channel = newChannel
            connection = newConnection
            newConnection
        } catch (e: Exception) {
            newChannel.shutdownNow()
            throw e
        }
    }

    /** Drops the connection so the next get() opens a fresh one. */
    fun reset() {
        connection = null
        channel?.shutdownNow()
        channel = null
    }

    private companion object { const val TAG = "KuksaConnection" }
}
