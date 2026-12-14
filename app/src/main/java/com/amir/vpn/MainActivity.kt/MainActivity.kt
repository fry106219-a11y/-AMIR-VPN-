
package com.amir.vpn

import android.app.Activity
import android.net.VpnService
import android.os.Bundle
import android.content.Intent
import android.graphics.Color
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import com.wireguard.android.backend.GoBackend
import com.wireguard.android.backend.Tunnel
import com.wireguard.config.Config
import java.util.concurrent.Executors

class MainActivity : Activity() {

    private lateinit var status: TextView
    private var backend: GoBackend? = null
    private var config: Config? = null
    private val executor = Executors.newSingleThreadExecutor()

    private val tunnel = object : Tunnel {
        override fun getName() = "amirvpn"

        override fun onStateChange(newState: Tunnel.State) {
            runOnUiThread {
                status.text = if (newState == Tunnel.State.UP)
                    "وضعیت: متصل"
                else
                    "وضعیت: قطع"
            }
        }
    }

    companion object {
        private const val FILE_REQUEST = 100
        private const val VPN_REQUEST = 101
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(28, 28, 28, 28)
            setBackgroundColor(Color.rgb(12, 18, 30))
        }

        val title = TextView(this).apply {
            text = "AMIR VPN"
            textSize = 32f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }

        status = TextView(this).apply {
            text = "وضعیت: ابتدا کانفیگ را انتخاب کنید"
            textSize = 18f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
        }

        val selectButton = Button(this).apply {
            text = "انتخاب فایل کانفیگ"
            setOnClickListener { selectConfig() }
        }

        val connectButton = Button(this).apply {
            text = "اتصال"
            setOnClickListener { requestVpnPermission() }
        }

        val disconnectButton = Button(this).apply {
            text = "قطع اتصال"
            setOnClickListener { disconnect() }
        }

        layout.addView(title)
        layout.addView(status)
        layout.addView(selectButton)
        layout.addView(connectButton)
        layout.addView(disconnectButton)

        setContentView(layout)
    }

    private fun selectConfig() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            type = "*/*"
            addCategory(Intent.CATEGORY_OPENABLE)
        }
        startActivityForResult(intent, FILE_REQUEST)
    }

    @Deprecated("Using activity result callback")
    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == FILE_REQUEST && resultCode == RESULT_OK) {
            val uri = data?.data ?: return

            try {
                val stream = contentResolver.openInputStream(uri)
                    ?: throw Exception("فایل قابل خواندن نیست")

                stream.use {
                    config = Config.parse(it)
                }

                status.text = "کانفیگ با موفقیت بارگذاری شد"
            } catch (e: Exception) {
                status.text = "خطا در خواندن کانفیگ: ${e.message}"
            }
        }

        if (requestCode == VPN_REQUEST && resultCode == RESULT_OK) {
            connect()
        }
    }

    private fun requestVpnPermission() {
        if (config == null) {
            status.text = "ابتدا فایل کانفیگ را انتخاب کنید"
            return
        }

        val intent = VpnService.prepare(this)

        if (intent != null) {
            startActivityForResult(intent, VPN_REQUEST)
        } else {
            connect()
        }
    }

    private fun connect() {
        val selectedConfig = config ?: return

        status.text = "در حال اتصال..."

        executor.execute {
            try {
                if (backend == null) {
                    backend = GoBackend(applicationContext)
                }

                backend!!.setState(
                    tunnel,
                    Tunnel.State.UP,
                    selectedConfig
                )

            } catch (e: Exception) {
                runOnUiThread {
                    status.text = "خطای اتصال: ${e.message}"
                }
            }
        }
    }

    private fun disconnect() {
        status.text = "در حال قطع اتصال..."

        executor.execute {
            try {
                backend?.setState(
                    tunnel,
                    Tunnel.State.DOWN,
                    null
                )
            } catch (e: Exception) {
                runOnUiThread {
                    status.text = "خطای قطع اتصال: ${e.message}"
                }
            }
        }
    }

    override fun onDestroy() {
        executor.shutdown()
        super.onDestroy()
    }
}
