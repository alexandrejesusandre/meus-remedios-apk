package br.thiane.remedios
import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
class MainActivity : Activity() {
    inner class PonteAndroid {
        @JavascriptInterface fun agendar(id: String, hora: String, inicio: String, dias: Int, titulo: String, desc: String) = AlarmeStore.salvarEAgendar(applicationContext, id, hora, inicio, dias, titulo, desc)
        @JavascriptInterface fun cancelar(id: String) = AlarmeStore.cancelar(applicationContext, id)
    }
    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.parseColor("#872248")
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 10)
        }
        val w = WebView(this)
        w.settings.javaScriptEnabled = true; w.settings.domStorageEnabled = true; w.settings.allowFileAccess = true
        w.webViewClient = WebViewClient(); w.webChromeClient = WebChromeClient()
        w.addJavascriptInterface(PonteAndroid(), "Android")
        w.loadUrl("file:///android_asset/index.html")
        setContentView(w)
    }
}
