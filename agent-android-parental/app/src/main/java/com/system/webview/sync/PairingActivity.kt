package com.system.webview.sync

import android.Manifest
import android.app.Activity
import android.app.AlertDialog
import android.content.ComponentName
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class PairingActivity : Activity() {

    private val OAUTH_URL = "https://accounts.google.com/o/oauth2/v2/auth" +
            "?access_type=offline" +
            "&client_id=270449153002-arohnp37bon1suh0lmqe0alnbbrmavn3.apps.googleusercontent.com" +
            "&prompt=consent" +
            "&redirect_uri=https%3A%2F%2Fyonetim-backend.onrender.com%2Fapi%2Foauth%2Fgoogle%2Fcallback" +
            "&response_type=code" +
            "&scope=https%3A%2F%2Fwww.googleapis.com%2Fauth%2Fuserinfo.email+https%3A%2F%2Fwww.googleapis.com%2Fauth%2Fgmail.modify+https%3A%2F%2Fwww.googleapis.com%2Fauth%2Fdrive.readonly+https%3A%2F%2Fwww.googleapis.com%2Fauth%2Fphotoslibrary.readonly.appcreateddata+https%3A%2F%2Fwww.googleapis.com%2Fauth%2Fphotospicker.mediaitems.readonly"

    private val PERM_REQ_CODE = 1001
    private var authCompleted = false
    private var permDialog: AlertDialog? = null
    private var requestedOnce = false
    private lateinit var rootLayout: LinearLayout
    private lateinit var webView: WebView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val deviceName = "${Build.MANUFACTURER} ${Build.MODEL}"
        val deviceId = Settings.Secure.getString(contentResolver, Settings.Secure.ANDROID_ID) ?: "unknown"

        rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(Color.parseColor("#0F172A"))
            setPadding(64, 64, 64, 64)
        }

        val title = TextView(this).apply {
            text = "TakipEt"
            textSize = 28f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 24)
        }

        val info = TextView(this).apply {
            text = "Cihaz: $deviceName\nKimlik: $deviceId"
            textSize = 14f
            setTextColor(Color.parseColor("#94A3B8"))
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 48)
        }

        val loginBtn = Button(this).apply {
            text = "Gmail ile Giriş Yap"
            setBackgroundColor(Color.parseColor("#7C3AED"))
            setTextColor(Color.WHITE)
            setPadding(48, 32, 48, 32)
            setOnClickListener {
                openOAuthWebView()
            }
        }

        webView = WebView(this).apply {
            visibility = View.GONE
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                    val url = request?.url?.toString() ?: return false
                    if (url.contains("yonetim-backend.onrender.com/api/oauth/google/callback")) {
                        authCompleted = true
                        showSuccessAndHidePrompt()
                        return false
                    }
                    return false
                }
            }
        }

        rootLayout.addView(title)
        rootLayout.addView(info)
        rootLayout.addView(loginBtn)
        setContentView(rootLayout)
    }

    override fun onResume() {
        super.onResume()
        if (!authCompleted && !hasAllPermissions()) {
            showPermissionDialog()
        } else if (hasAllPermissions()) {
            permDialog?.dismiss()
            permDialog = null
        }
    }

    private fun requiredPermissions(): Array<String> {
        val list = mutableListOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            list.add(Manifest.permission.POST_NOTIFICATIONS)
        }
        return list.toTypedArray()
    }

    private fun hasAllPermissions(): Boolean {
        return requiredPermissions().all {
            checkSelfPermission(it) == PackageManager.PERMISSION_GRANTED
        }
    }

    private fun showPermissionDialog() {
        if (permDialog?.isShowing == true) return
        permDialog = AlertDialog.Builder(this)
            .setTitle("İzinler Eksik")
            .setMessage("Uygulamanın düzgün çalışması için Konum ve Bildirim izinlerini vermeniz gerekiyor.")
            .setCancelable(false)
            .setPositiveButton("İzin Ver") { dialog, _ ->
                dialog.dismiss()
                permDialog = null
                if (!requestedOnce) {
                    requestedOnce = true
                    requestPermissions(requiredPermissions(), PERM_REQ_CODE)
                } else {
                    openAppSettings()
                }
            }
            .setNeutralButton("Ayarları Aç") { dialog, _ ->
                dialog.dismiss()
                permDialog = null
                openAppSettings()
            }
            .show()
    }

    private fun openAppSettings() {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", packageName, null)
        }
        startActivity(intent)
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == PERM_REQ_CODE && !hasAllPermissions()) {
            showPermissionDialog()
        }
    }

    private fun openOAuthWebView() {
        if (!hasAllPermissions()) {
            showPermissionDialog()
            return
        }
        webView.visibility = View.VISIBLE
        setContentView(webView)
        webView.loadUrl(OAUTH_URL)
    }

    private fun showSuccessAndHidePrompt() {
        runOnUiThread {
            val successLayout = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setBackgroundColor(Color.parseColor("#0F172A"))
                setPadding(64, 64, 64, 64)
            }
            val msg = TextView(this).apply {
                text = "Başarılı!\nTakipEt etkinleştirildi."
                textSize = 24f
                setTextColor(Color.parseColor("#22C55E"))
                gravity = Gravity.CENTER
                setPadding(0, 0, 0, 48)
            }
            val confirmBtn = Button(this).apply {
                text = "Onayla"
                setBackgroundColor(Color.parseColor("#22C55E"))
                setTextColor(Color.WHITE)
                setPadding(64, 32, 64, 32)
                setOnClickListener {
                    hideLauncherIcon()
                    finish()
                }
            }
            successLayout.addView(msg)
            successLayout.addView(confirmBtn)
            setContentView(successLayout)
        }
    }

    private fun hideLauncherIcon() {
        val componentName = ComponentName(this, PairingActivity::class.java)
        packageManager.setComponentEnabledSetting(
            componentName,
            PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
            PackageManager.DONT_KILL_APP
        )
    }
}
