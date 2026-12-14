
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

class MainActivity : Activity() {

    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(28, 28, 28, 28)
            setBackgroundColor(Color.rgb(12, 18, 32))
        }

        val title = TextView(this).apply {
            text = "AMIR VPN"
            textSize = 32f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }

        status = TextView(this).apply {
            text = "وضعیت: آماده"
            textSize = 20f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
        }

        val button = Button(this).apply {
            text = "درخواست مجوز VPN"
            setOnClickListener {
                val intent = VpnService.prepare(this@MainActivity)

                if (intent != null) {
                    startActivityForResult(intent, 100)
                } else {
                    status.text = "مجوز VPN قبلاً داده شده است"
                }
            }
        }

        layout.addView(title)
        layout.addView(status)
        layout.addView(button)

        setContentView(layout)
    }

    @Deprecated("For compatibility")
    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == 100) {
            status.text = if (resultCode == RESULT_OK) {
                "مجوز VPN تأیید شد؛ موتور اتصال هنوز نصب نشده"
            } else {
                "مجوز VPN رد شد"
            }
        }
    }
}
