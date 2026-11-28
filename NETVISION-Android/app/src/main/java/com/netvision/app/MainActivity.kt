package com.netvision.app

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.wifi.WifiManager
import android.os.Build
import android.os.Bundle
import android.text.format.Formatter
import android.view.Gravity
import android.view.View
import android.widget.*
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.Socket
import java.util.concurrent.Executors

class MainActivity : Activity() {
    private val bg = 0xFF080D19.toInt()
    private val panel = 0xFF111C30.toInt()
    private val blue = 0xFF38A5FF.toInt()
    private val white = 0xFFF5F7FF.toInt()
    private val muted = 0xFF93A4C1.toInt()
    private lateinit var body: LinearLayout
    private lateinit var wifi: WifiManager
    private val executor = Executors.newSingleThreadExecutor()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        wifi = applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
        buildShell()
        showDashboard()
        requestNeededPermissions()
    }

    private fun buildShell() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
            setPadding(18, 24, 18, 12)
        }
        val header = TextView(this).apply {
            text = "NETVISION  •  NETWORK INTELLIGENCE"
            textSize = 17f; setTextColor(white); setPadding(4, 8, 4, 18)
        }
        root.addView(header)
        body = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        root.addView(body, LinearLayout.LayoutParams(-1, 0, 1f))
        val nav = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }
        listOf("Home", "Wi-Fi", "Devices", "Analytics").forEach { label ->
            val b = Button(this).apply {
                text = label
                textSize = 10f
                setTextColor(white)
                setBackgroundColor(panel)
                setOnClickListener {
                    when (label) {
                        "Home" -> showDashboard()
                        "Wi-Fi" -> showWifi()
                        "Devices" -> showDevices()
                        else -> showAnalytics()
                    }
                }
            }
            nav.addView(b, LinearLayout.LayoutParams(0, 52, 1f))
        }
        root.addView(nav)
        setContentView(root)
    }

    private fun title(t: String) = TextView(this).apply {
        text = t; textSize = 21f; setTextColor(white); setPadding(0, 12, 0, 12)
    }
    private fun line(t: String) = TextView(this).apply {
        text = t; textSize = 14f; setTextColor(muted); setPadding(0, 5, 0, 5)
    }
    private fun card(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(16, 12, 16, 12)
        setBackgroundColor(panel)
        val p = LinearLayout.LayoutParams(-1, -2); p.setMargins(0, 7, 0, 7)
        layoutParams = p
    }
    private fun reset(t: String) { body.removeAllViews(); body.addView(title(t)) }
    private fun addCard(vararg rows: String) {
        val c = card()
        rows.forEach { c.addView(line(it)) }
        body.addView(c)
    }
    private fun button(label: String, action: () -> Unit) {
        body.addView(Button(this).apply {
            text = label; setTextColor(white); setBackgroundColor(blue); setOnClickListener { action() }
        })
    }

    private fun showDashboard() {
        reset("Network dashboard")
        val cm = getSystemService(CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = cm.activeNetwork
        val caps = network?.let { cm.getNetworkCapabilities(it) }
        val type = when {
            caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true -> "Wi-Fi"
            caps?.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) == true -> "Mobile data"
            caps?.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) == true -> "Ethernet"
            else -> "Disconnected / unavailable"
        }
        val dhcp = if (wifi.isWifiEnabled) wifi.dhcpInfo else null
        val ip = dhcp?.ipAddress?.let { Formatter.formatIpAddress(it) } ?: "Unavailable"
        val gateway = dhcp?.gateway?.let { Formatter.formatIpAddress(it) } ?: "Unavailable"
        val ssid = try {
            if (hasLocationPermission()) wifi.connectionInfo?.ssid?.trim('"') ?: "Unavailable"
            else "Permission required"
        } catch (_: Exception) { "Unavailable" }
        addCard("Connection: $type", "Wi-Fi SSID: $ssid", "Local IP: $ip", "Gateway: $gateway")
        addCard("Hotspot monitoring", "Android does not provide a universal third-party API for listing hotspot clients.", "Client count: Not exposed on many devices")
        button("Refresh dashboard") { showDashboard() }
    }

    private fun showWifi() {
        reset("Nearby Wi-Fi networks")
        addCard("Wi-Fi scan results are subject to Android permissions and scan throttling.", "A scan may return cached results rather than fresh measurements.")
        button("Scan nearby Wi-Fi") { scanWifi() }
        renderWifiResults()
    }

    private fun scanWifi() {
        if (!hasLocationPermission() || (Build.VERSION.SDK_INT >= 33 && !hasNearbyPermission())) {
            requestNeededPermissions()
            Toast.makeText(this, "Grant nearby Wi-Fi / location permission, then scan again.", Toast.LENGTH_LONG).show()
            return
        }
        if (!wifi.isWifiEnabled) {
            Toast.makeText(this, "Turn Wi-Fi on first.", Toast.LENGTH_LONG).show(); return
        }
        val started = try { wifi.startScan() } catch (_: SecurityException) { false }
        Toast.makeText(this, if (started) "Scan requested. Android may throttle scans." else "Scan not started; showing available cached results.", Toast.LENGTH_LONG).show()
        body.postDelayed({ renderWifiResults() }, 1800)
    }

    private fun renderWifiResults() {
        try {
            val results = wifi.scanResults.sortedByDescending { it.level }
            if (results.isEmpty()) addCard("No scan results available.", "Check Wi-Fi and permissions.")
            results.take(40).forEach { r ->
                val quality = when {
                    r.level >= -55 -> "Excellent"
                    r.level >= -67 -> "Good"
                    r.level >= -75 -> "Fair"
                    else -> "Weak"
                }
                val channel = when (r.frequency) {
                    in 2412..2472 -> ((r.frequency - 2407) / 5).toString()
                    2484 -> "14"
                    in 5000..5900 -> ((r.frequency - 5000) / 5).toString()
                    else -> "Unknown"
                }
                addCard(r.SSID.ifBlank { "(Hidden network)" }, "Signal: ${r.level} dBm • $quality",
                    "Frequency: ${r.frequency} MHz • Channel: $channel",
                    "Security: ${if (r.capabilities.isBlank()) "Unknown" else r.capabilities}")
            }
        } catch (_: SecurityException) {
            addCard("Permission denied. Allow nearby Wi-Fi access and try again.")
        }
    }

    private fun showDevices() {
        reset("Authorized local device discovery")
        addCard("This module checks a small range on the currently connected private subnet only.", "Devices may not respond because of firewalls or client isolation.", "A failed response does not prove a device is offline.")
        button("Discover responsive hosts") { discoverLocalHosts() }
    }

    private fun discoverLocalHosts() {
        val dhcp = try { wifi.dhcpInfo } catch (_: Exception) { null }
        val ip = dhcp?.ipAddress ?: 0
        val mask = dhcp?.netmask ?: 0
        if (ip == 0 || mask == 0) {
            addCard("No Wi-Fi subnet information is available. Connect to your own Wi-Fi network first.")
            return
        }
        val network = ip and mask
        val prefix = (network and 0xFF).toString() + "." +
            ((network shr 8) and 0xFF) + "." + ((network shr 16) and 0xFF) + "."
        val ownLast = ip and 0xFF
        addCard("Checking a limited set of addresses on $prefix.0/24 ...")
        executor.execute {
            val found = mutableListOf<String>()
            // Conservative sample of 32 addresses; no port sweep or packet flood.
            for (n in 1..32) {
                if (n == ownLast) continue
                try {
                    val addr = InetAddress.getByName(prefix + n)
                    if (addr.isReachable(350)) found.add(addr.hostAddress ?: prefix + n)
                } catch (_: Exception) { }
            }
            runOnUiThread {
                if (found.isEmpty()) addCard("No hosts responded to this limited discovery check.", "This does not mean the network has no other devices.")
                else found.forEach { addCard("Responsive host: $it", "Identity and MAC address are not guaranteed to be available.") }
            }
        }
    }

    private fun showAnalytics() {
        reset("Network analytics")
        val rx = android.net.TrafficStats.getTotalRxBytes()
        val tx = android.net.TrafficStats.getTotalTxBytes()
        addCard("Device-wide traffic counters", "Downloaded: ${formatBytes(rx)}", "Uploaded: ${formatBytes(tx)}", "These are device-wide counters, not Wi-Fi-only usage.")
        addCard("Historical charts and persistent session analytics are not included in this initial learning build.")
        button("Refresh counters") { showAnalytics() }
    }

    private fun formatBytes(v: Long): String {
        if (v < 0) return "Unavailable"
        val mb = v / 1024.0 / 1024.0
        return String.format("%.2f MB", mb)
    }

    private fun hasLocationPermission() =
        ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
    private fun hasNearbyPermission() =
        Build.VERSION.SDK_INT < 33 || ContextCompat.checkSelfPermission(this, Manifest.permission.NEARBY_WIFI_DEVICES) == PackageManager.PERMISSION_GRANTED

    private fun requestNeededPermissions() {
        val req = mutableListOf<String>()
        if (!hasLocationPermission()) req.add(Manifest.permission.ACCESS_FINE_LOCATION)
        if (Build.VERSION.SDK_INT >= 33 && !hasNearbyPermission()) req.add(Manifest.permission.NEARBY_WIFI_DEVICES)
        if (req.isNotEmpty()) ActivityCompat.requestPermissions(this, req.toTypedArray(), 10)
    }

    override fun onDestroy() {
        executor.shutdownNow()
        super.onDestroy()
    }
}
