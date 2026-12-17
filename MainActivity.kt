package com.local.alfacontroller

import android.app.Activity
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ScrollView
import android.widget.TextView
import java.io.BufferedReader
import java.io.DataOutputStream
import java.io.InputStreamReader

class MainActivity : Activity() {
    private lateinit var etInterface: EditText
    private lateinit var etCustomCmd: EditText
    private lateinit var tvOutput: TextView
    private lateinit var scrollView: ScrollView

    @Volatile private var currentProcess: Process? = null
    private val nhBash = "/data/data/com.offsec.nethunter/files/scripts/bootkali_bash"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        etInterface = findViewById(R.id.etInterface)
        etCustomCmd = findViewById(R.id.etCustomCmd)
        tvOutput = findViewById(R.id.tvOutput)
        scrollView = findViewById(R.id.scrollView)

        findViewById<Button>(R.id.btnCheckAdapter).setOnClickListener {
            runKaliCommand("lsusb && echo '--- INTERFACES ---' && iw dev")
        }
        findViewById<Button>(R.id.btnMonStart).setOnClickListener {
            val iface = getIface() ?: return@setOnClickListener
            runKaliCommand("ip link set $iface down && iw dev $iface set type monitor && ip link set $iface up && iwconfig $iface")
        }
        findViewById<Button>(R.id.btnMonStop).setOnClickListener {
            val iface = getIface() ?: return@setOnClickListener
            runKaliCommand("ip link set $iface down && iw dev $iface set type managed && ip link set $iface up && iwconfig $iface")
        }
        findViewById<Button>(R.id.btnMacChange).setOnClickListener {
            val iface = getIface() ?: return@setOnClickListener
            runKaliCommand("ip link set $iface down && macchanger -r $iface && ip link set $iface up")
        }
        findViewById<Button>(R.id.btnScan).setOnClickListener {
            val iface = getIface() ?: return@setOnClickListener
            runKaliCommand("iw dev $iface scan | grep -E 'BSS |SSID:|signal:|DS Parameter set:'")
        }
        findViewById<Button>(R.id.btnRunCustom).setOnClickListener {
            val cmd = etCustomCmd.text.toString().trim()
            if (cmd.isNotEmpty()) runKaliCommand(cmd) else appendOutput("[!] Pehle koi command type karein.")
        }
        findViewById<Button>(R.id.btnStop).setOnClickListener { stopCurrentProcess() }
        findViewById<Button>(R.id.btnClear).setOnClickListener { tvOutput.text = "[*] Console cleared.\n" }
    }

    private fun getIface(): String? {
        val iface = etInterface.text.toString().trim()
        if (!iface.matches(Regex("[A-Za-z0-9_.-]{1,15}"))) {
            appendOutput("[!] Invalid interface name. Example: wlan1")
            return null
        }
        return iface.ifEmpty { "wlan1" }
    }

    private fun runKaliCommand(kaliCmd: String) {
        if (currentProcess != null) {
            appendOutput("[!] Ek process pehle se chal raha hai. Pehle STOP dabayein.")
            return
        }
        appendOutput("\nroot@kali:~# $kaliCmd")
        Thread {
            var process: Process? = null
            try {
                process = ProcessBuilder("su").redirectErrorStream(true).start()
                currentProcess = process
                val os = DataOutputStream(process.outputStream)
                val safeCmd = kaliCmd.replace("\\", "\\\\").replace("\"", "\\\"").replace("$", "\\$").replace("`", "\\`")
                os.writeBytes("$nhBash -c \"$safeCmd\"\n")
                os.writeBytes("exit\n")
                os.flush()
                val reader = BufferedReader(InputStreamReader(process.inputStream))
                var line: String?
                while (reader.readLine().also { line = it } != null) {
                    val clean = line!!.replace(Regex("\\u001B\\[[;\\d]*[ -/]*[@-~]"), "")
                    appendOutput(clean)
                }
                process.waitFor()
                appendOutput("[*] Done (Exit Code: ${process.exitValue()})")
            } catch (e: Exception) {
                appendOutput("[ERROR] ${e.message}")
            } finally {
                if (currentProcess === process) currentProcess = null
            }
        }.start()
    }

    private fun stopCurrentProcess() {
        Thread {
            try {
                currentProcess?.destroy()
                currentProcess = null
                val killProc = ProcessBuilder("su").redirectErrorStream(true).start()
                val os = DataOutputStream(killProc.outputStream)
                os.writeBytes("$nhBash -c \"pkill -2 airodump-ng; pkill -2 wifite; pkill -2 hcxdumptool; pkill -2 tcpdump\"\n")
                os.writeBytes("exit\n")
                os.flush()
                killProc.waitFor()
                appendOutput("\n[!] Stop signal sent.")
            } catch (e: Exception) {
                appendOutput("[ERROR stopping] ${e.message}")
            }
        }.start()
    }

    private fun appendOutput(text: String) {
        runOnUiThread {
            tvOutput.append("$text\n")
            scrollView.post { scrollView.fullScroll(ScrollView.FOCUS_DOWN) }
        }
    }

    override fun onDestroy() {
        currentProcess?.destroy()
        super.onDestroy()
    }
}
