package id.app.cekberkasatrbpn

import android.app.Activity
import android.app.AlertDialog
import android.os.Bundle
import android.view.View
import android.view.WindowManager
import android.webkit.*
import android.widget.*
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities

class MainActivity : Activity() {
    private lateinit var web: WebView
    private lateinit var progress: ProgressBar
    private lateinit var status: TextView
    private lateinit var root: LinearLayout
    private lateinit var bar: LinearLayout
    private var dark = false
    private val home = "https://www.atrbpn.go.id/cari-berkas"
    private val prefs by lazy { getSharedPreferences("cekberkas", Context.MODE_PRIVATE) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN)
        buildUi()
        if (savedInstanceState == null) web.loadUrl(home) else web.restoreState(savedInstanceState)
    }

    fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
        bar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = android.view.Gravity.CENTER_VERTICAL
            setPadding(dp(8), dp(6), dp(8), dp(6))
            minimumHeight = dp(54)
        }
        fun action(label: String, sizeSp: Float = 16f, fn: () -> Unit): TextView {
            return TextView(this).apply {
                text = label
                textSize = sizeSp
                maxLines = 1
                gravity = android.view.Gravity.CENTER
                minHeight = dp(48)
                setPadding(dp(12), dp(10), dp(12), dp(10))
                setTypeface(null, Typeface.BOLD)
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                setOnClickListener { fn() }
            }
        }
        bar.addView(action("‹", 24f) { if (web.canGoBack()) web.goBack() else finish() })
        bar.addView(action("↻", 22f) { web.reload() })
        bar.addView(action("Riwayat", 16f) { showHistory() })
        bar.addView(action(if (dark) "Terang" else "Gelap", 16f) { dark = !dark; applyTheme() })
        bar.addView(action(if (dark) "Terang" else "Gelap", { dark = !dark; applyTheme() }))
        progress = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            max = 100; visibility = View.GONE
        }
        status = TextView(this).apply {
            text = "Tidak ada koneksi internet"; setPadding(12, 8, 12, 8)
            visibility = if (online()) View.GONE else View.VISIBLE
        }
        web = WebView(this).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.loadsImagesAutomatically = true
            settings.javaScriptCanOpenWindowsAutomatically = false
            settings.setSupportMultipleWindows(false)
            settings.mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
            // settings.userAgentString = settings.userAgentString + " CekBerkasATRBPN/1.0"
            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                    val uri = request?.url ?: return false
                    return uri.scheme != "https" || uri.host?.endsWith("atrbpn.go.id") != true
                }
                override fun onPageFinished(view: WebView?, url: String?) {
                    status.visibility = if (online()) View.GONE else View.VISIBLE
                    injectHistoryScript()
                    if (dark) applyWebDarkMode()
                }
                override fun onReceivedError(view: WebView?, request: WebResourceRequest?, error: WebResourceError?) {
                    if (request?.isForMainFrame == true) showOffline("${error?.errorCode}: ${error?.description}")
                }
            }
            webChromeClient = object : WebChromeClient() {
                override fun onProgressChanged(view: WebView?, newProgress: Int) {
                    this@MainActivity.progress.progress = newProgress
                    this@MainActivity.progress.visibility = if (newProgress in 1..99) View.VISIBLE else View.GONE
                }
            }        
        }
        root.addView(bar)
        root.addView(progress, LinearLayout.LayoutParams(-1, 4))
        root.addView(status)
        root.addView(web, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(root)
        applyTheme()
    }

    private fun injectHistoryScript() {
        val js = """
            (function(){
              if(window.__cekBerkasHooked) return;
              window.__cekBerkasHooked=true;
              document.querySelectorAll('select').forEach(function(s){
                try { var saved=localStorage.getItem('cekberkas_office_'+s.name); if(saved && Array.from(s.options).some(o=>o.value===saved)) s.value=saved; } catch(err){}
                s.addEventListener('change',function(){ try { if(s.name) localStorage.setItem('cekberkas_office_'+s.name,s.value); } catch(err){} });
              });
              document.addEventListener('submit', function(e){
                try {
                  var f=e.target, data={time:new Date().toLocaleString('id-ID'), url:location.href, fields:{}};
                  Array.from(f.elements).forEach(function(el){
                    if(!el.name || el.type==='password' || el.type==='hidden' || el.type==='submit') return;
                    if(el.value) data.fields[el.name]=el.value;
                  });
                  var h=JSON.parse(localStorage.getItem('cekberkas_history')||'[]');
                  h.unshift(data); localStorage.setItem('cekberkas_history',JSON.stringify(h.slice(0,30)));
                  var selects=Array.from(f.querySelectorAll('select'));
                  selects.forEach(function(s){ if(s.value) localStorage.setItem('cekberkas_office_'+s.name,s.value); });
                } catch(err){}
              }, true);
            })();
        """.trimIndent()
        web.evaluateJavascript(js, null)
    }

    private fun showHistory() {
        web.evaluateJavascript("localStorage.getItem('cekberkas_history') || '[]'") { raw ->
            val json = try { org.json.JSONTokener(raw).nextValue() as? String ?: "[]" } catch (_: Exception) { "[]" }
            val rows = try { org.json.JSONArray(json) } catch (_: Exception) { org.json.JSONArray() }
            val lines = mutableListOf<String>()
            for (i in 0 until rows.length()) {
                val item = rows.optJSONObject(i) ?: continue
                val fields = item.optJSONObject("fields")
                val details = mutableListOf<String>()
                if (fields != null) {
                    val it = fields.keys()
                    while (it.hasNext()) { val key = it.next(); details.add("$key: ${fields.optString(key)}") }
                }
                lines.add("${i + 1}. ${item.optString("time")}\\n${details.joinToString(" | ")}")
            }
            AlertDialog.Builder(this).setTitle("Riwayat pencarian")
                .setMessage(if (lines.isEmpty()) "Belum ada riwayat. Riwayat disimpan setelah formulir pencarian dikirim." else lines.joinToString("\\n\\n").take(3500))
                .setPositiveButton("Tutup", null)
                .setNeutralButton("Hapus riwayat") { _, _ -> web.evaluateJavascript("localStorage.removeItem('cekberkas_history')", null) }
                .show()
        }
    }

    private fun applyTheme() {
        val bg = if (dark) Color.rgb(28, 30, 33) else Color.WHITE
        val fg = if (dark) Color.WHITE else Color.BLACK
        root.setBackgroundColor(bg); bar.setBackgroundColor(if (dark) Color.rgb(40,43,48) else Color.rgb(245,246,248))
        for (i in 0 until bar.childCount) { (bar.getChildAt(i) as? TextView)?.setTextColor(fg) }
        status.setTextColor(fg); status.setBackgroundColor(if (dark) Color.DKGRAY else Color.LTGRAY)
    }

    private fun applyWebDarkMode() {
        web.evaluateJavascript("(function(){document.documentElement.style.filter='invert(0.88) hue-rotate(180deg)'; document.documentElement.style.background='#111';})()", null)
    }

    private fun showOffline(detail: String = "") {
        status.visibility = View.VISIBLE
        web.loadDataWithBaseURL(null, """
            <html><meta name="viewport" content="width=device-width,initial-scale=1"><body style="font-family:sans-serif;padding:28px;text-align:center">
            <h2>Halaman gagal dimuat</h2><p>Periksa koneksi internet atau tekan refresh.</p><p style="color:#666;font-size:12px">$detail</p>
            </body></html>
        """.trimIndent(), "text/html", "UTF-8", null)
    }

    private fun online(): Boolean {
        val cm = getSystemService(CONNECTIVITY_SERVICE) as ConnectivityManager
        val n = cm.activeNetwork ?: return false
        val c = cm.getNetworkCapabilities(n) ?: return false
        return c.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    override fun onSaveInstanceState(outState: Bundle) { web.saveState(outState); super.onSaveInstanceState(outState) }
    override fun onBackPressed() { if (::web.isInitialized && web.canGoBack()) web.goBack() else super.onBackPressed() }
}
