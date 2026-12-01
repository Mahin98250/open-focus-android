package org.openfocus.app.blocking

/**
 * Minimal DNS packet parser/rewriter.
 * Parses a raw UDP payload (IP+UDP+DNS), extracts the query domain name,
 * and returns an NXDOMAIN response if the domain matches the blocked list.
 * Otherwise returns the original packet unmodified (let it reach the real DNS).
 *
 * This is intentionally minimal — it handles standard A/AAAA queries only.
 */
object DnsPacketProcessor {

    fun process(packet: ByteArray, blockedDomains: Set<String>): ByteArray {
        // IP header: version/IHL in first byte
        if (packet.size < 20) return packet
        val ihl = (packet[0].toInt() and 0x0F) * 4
        // Protocol byte at offset 9: 17 = UDP
        if (packet[9].toInt() and 0xFF != 17) return packet
        if (packet.size < ihl + 8) return packet
        val dstPort = ((packet[ihl + 2].toInt() and 0xFF) shl 8) or (packet[ihl + 3].toInt() and 0xFF)
        if (dstPort != 53) return packet

        val dnsOffset = ihl + 8
        if (packet.size < dnsOffset + 12) return packet
        val dnsPayload = packet.copyOfRange(dnsOffset, packet.size)

        // Parse query name from DNS payload
        val queryName = parseDnsQueryName(dnsPayload) ?: return packet
        val rootDomain = queryName.split(".").takeLast(2).joinToString(".")

        return if (blockedDomains.any { queryName.endsWith(it) || rootDomain == it }) {
            buildNxDomainResponse(packet, ihl, dnsPayload)
        } else {
            packet
        }
    }

    private fun parseDnsQueryName(dns: ByteArray): String? {
        if (dns.size < 13) return null
        val sb = StringBuilder()
        var i = 12 // skip 12-byte DNS header
        while (i < dns.size) {
            val len = dns[i].toInt() and 0xFF
            if (len == 0) break
            if (sb.isNotEmpty()) sb.append('.')
            if (i + 1 + len > dns.size) return null
            sb.append(String(dns, i + 1, len))
            i += 1 + len
        }
        return sb.toString().lowercase()
    }

    private fun buildNxDomainResponse(original: ByteArray, ihl: Int, dnsQuery: ByteArray): ByteArray {
        // Clone packet, flip QR bit, set RCODE=3 (NXDOMAIN), zero ANCOUNT
        val response = original.copyOf()
        val dnsOffset = ihl + 8
        // DNS flags: bytes at dnsOffset+2 and dnsOffset+3
        // Set QR=1 (response), RCODE=3
        response[dnsOffset + 2] = ((response[dnsOffset + 2].toInt() or 0x80) and 0xFF).toByte()
        response[dnsOffset + 3] = ((response[dnsOffset + 3].toInt() and 0xF0) or 0x03).toByte()
        // Zero answer, authority, additional counts
        response[dnsOffset + 6] = 0; response[dnsOffset + 7] = 0
        response[dnsOffset + 8] = 0; response[dnsOffset + 9] = 0
        response[dnsOffset + 10] = 0; response[dnsOffset + 11] = 0
        // Recalculate UDP length and checksum (zero checksum is valid for IPv4 UDP)
        val udpLen = (response.size - ihl).toShort()
        response[ihl + 4] = (udpLen.toInt() ushr 8 and 0xFF).toByte()
        response[ihl + 5] = (udpLen.toInt() and 0xFF).toByte()
        response[ihl + 6] = 0; response[ihl + 7] = 0  // zero UDP checksum
        return response
    }
}
