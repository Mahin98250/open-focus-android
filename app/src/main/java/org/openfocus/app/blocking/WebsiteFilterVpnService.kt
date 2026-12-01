package org.openfocus.app.blocking

import android.content.Intent
import android.net.VpnService
import android.os.ParcelFileDescriptor
import java.io.FileOutputStream
import java.nio.ByteBuffer

/**
 * Local-only VPN that intercepts DNS queries and drops requests to blocked domains.
 * No data ever leaves the device; the tunnel is a loopback with selective DNS rewriting.
 *
 * Usage: start via WebsiteFilterStore.startVpn(context); stop via stopService().
 * The user must grant VPN consent (VpnService.prepare()) before this service starts.
 */
class WebsiteFilterVpnService : VpnService() {

    private var tunnel: ParcelFileDescriptor? = null
    private var running = false

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopTunnel()
            stopSelf()
            return START_NOT_STICKY
        }
        startTunnel()
        return START_STICKY
    }

    private fun startTunnel() {
        val store = WebsiteFilterStore(this)
        val blockedDomains = store.blockedDomains().toSet()

        val builder = Builder()
            .setSession("Open Focus Website Filter")
            .addAddress("10.233.0.1", 24)
            .addDnsServer("10.233.0.2")          // virtual DNS resolver
            .addRoute("0.0.0.0", 0)
            .setBlocking(false)

        tunnel = builder.establish() ?: return
        running = true

        // Packet-processing thread: reads IP packets, intercepts DNS (UDP port 53),
        // blocks queries for domains in the blocked list by returning NXDOMAIN,
        // and forwards everything else unchanged via the real system DNS.
        Thread {
            val buf = ByteBuffer.allocate(32767)
            val input = tunnel!!.fileDescriptor.let { java.io.FileInputStream(it) }
            val output = FileOutputStream(tunnel!!.fileDescriptor)
            while (running) {
                buf.clear()
                val len = input.read(buf.array())
                if (len <= 0) continue
                buf.limit(len)
                // Minimal DNS intercept: check UDP dest port 53, parse query name
                val packet = buf.array().copyOf(len)
                val processed = DnsPacketProcessor.process(packet, blockedDomains)
                output.write(processed)
            }
        }.also { it.isDaemon = true; it.start() }
    }

    private fun stopTunnel() {
        running = false
        tunnel?.close()
        tunnel = null
    }

    override fun onRevoke() {
        stopTunnel()
        super.onRevoke()
    }

    companion object {
        const val ACTION_STOP = "org.openfocus.app.STOP_VPN"
    }
}
