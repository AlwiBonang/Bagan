package app.bagan

import android.annotation.SuppressLint
import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.util.AtomicFile
import android.util.Base64
import android.view.Gravity
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.view.ViewGroup.LayoutParams.WRAP_CONTENT
import android.webkit.RenderProcessGoneDetail
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.webkit.WebViewAssetLoader
import androidx.webkit.WebViewCompat
import androidx.webkit.WebViewFeature
import org.json.JSONObject
import org.json.JSONTokener
import java.io.File

private const val ORIGIN = "https://appassets.androidplatform.net"

class MainActivity : ComponentActivity() {
    private lateinit var web: WebView
    private lateinit var title: TextView
    private lateinit var undo: ImageButton
    private lateinit var redo: ImageButton

    private val prefs by lazy { getSharedPreferences("state", MODE_PRIVATE) }
    private val draft by lazy { AtomicFile(File(filesDir, "draft.drawio")) }

    private var fileUri: Uri? = null
    private var fileName = "Tanpa judul.drawio"
    private var dirty = false
    private var ready = false
    private var pendingLoad: String? = null
    private var pendingPng: ByteArray? = null
    private var chooser: ValueCallback<Array<Uri>>? = null

    private val openDocument =
        registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            if (uri != null) open(uri)
        }

    private val createDocument =
        registerForActivityResult(ActivityResultContracts.CreateDocument("application/octet-stream")) { uri ->
            if (uri != null) {
                keepPermission(uri)
                fileUri = uri
                fileName = displayName(uri)
                save()
            }
        }

    private val createPng =
        registerForActivityResult(ActivityResultContracts.CreateDocument("image/png")) { uri ->
            val bytes = pendingPng
            pendingPng = null
            if (uri != null && bytes != null) {
                runCatching { contentResolver.openOutputStream(uri, "wt")!!.use { it.write(bytes) } }
                    .onSuccess { toast("PNG tersimpan") }
                    .onFailure { toast("Gagal menyimpan PNG: ${it.message}") }
            }
        }

    private val pickFile =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            chooser?.onReceiveValue(
                WebChromeClient.FileChooserParams.parseResult(result.resultCode, result.data)
            )
            chooser = null
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        fileUri = prefs.getString("uri", null)?.let(Uri::parse)
        fileName = prefs.getString("name", fileName)!!
        dirty = prefs.getBoolean("dirty", false)
        // Pulihkan draf terakhir, termasuk setelah aplikasi dimatikan sistem.
        pendingLoad = runCatching { String(draft.readFully()) }.getOrNull()

        // Tanpa draf, jangan kaitkan ke berkas lama agar tidak tertimpa diagram kosong.
        if (pendingLoad == null) {
            fileUri = null
            fileName = "Tanpa judul.drawio"
            dirty = false
        }

        buildUi()
        setupWeb()

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() = confirmDiscard { finish() }
        })

        if (savedInstanceState == null) handleIntent(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent) {
        val uri = intent.data ?: return
        if (intent.action == Intent.ACTION_VIEW) confirmDiscard { open(uri) }
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()

    private fun button(icon: Int, label: String, onClick: () -> Unit) = ImageButton(this).apply {
        setImageResource(icon)
        setColorFilter(getColor(R.color.text))
        setBackgroundColor(Color.TRANSPARENT)
        contentDescription = label
        tooltipText = label
        layoutParams = LinearLayout.LayoutParams(dp(48), dp(48))
        setOnClickListener { if (ready) onClick() }
    }

    private fun buildUi() {
        title = TextView(this).apply {
            setTextColor(getColor(R.color.text))
            textSize = 16f
            maxLines = 1
            setPadding(dp(12), 0, dp(4), 0)
        }
        undo = button(R.drawable.ic_undo, "Urungkan") { command("undo") }
        redo = button(R.drawable.ic_redo, "Ulangi") { command("redo") }
        enable(undo, false)
        enable(redo, false)

        val bar = LinearLayout(this).apply {
            gravity = Gravity.CENTER_VERTICAL
            addView(title, LinearLayout.LayoutParams(0, WRAP_CONTENT, 1f))
            addView(undo)
            addView(redo)
            addView(button(R.drawable.ic_new, "Diagram baru") { confirmDiscard { newDiagram() } })
            addView(button(R.drawable.ic_open, "Buka") {
                confirmDiscard { openDocument.launch(arrayOf("*/*")) }
            })
            addView(button(R.drawable.ic_save, "Simpan") { save() })
            addView(button(R.drawable.ic_image, "Ekspor PNG") {
                web.evaluateJavascript("Bagan.exportPng()", null)
            })
        }

        web = WebView(this)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            addView(bar, LinearLayout.LayoutParams(MATCH_PARENT, dp(56)))
            addView(web, LinearLayout.LayoutParams(MATCH_PARENT, 0, 1f))
        }
        ViewCompat.setOnApplyWindowInsetsListener(root) { view, insets ->
            val i = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime()
            )
            view.setPadding(i.left, i.top, i.right, i.bottom)
            WindowInsetsCompat.CONSUMED
        }
        setContentView(root)
        updateTitle()
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun setupWeb() {
        if (!WebViewFeature.isFeatureSupported(WebViewFeature.WEB_MESSAGE_LISTENER)) {
            toast("Perbarui Android System WebView lalu buka lagi")
            return
        }
        web.settings.javaScriptEnabled = true
        web.settings.domStorageEnabled = true
        web.settings.allowFileAccess = false
        web.settings.allowContentAccess = false

        val loader = WebViewAssetLoader.Builder()
            .addPathHandler("/assets/", WebViewAssetLoader.AssetsPathHandler(this))
            .build()

        web.webViewClient = object : WebViewClient() {
            override fun shouldInterceptRequest(
                view: WebView, request: WebResourceRequest
            ): WebResourceResponse? = loader.shouldInterceptRequest(request.url)

            // Tidak ada navigasi ke luar aset lokal.
            override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest) =
                !request.url.toString().startsWith("$ORIGIN/")

            override fun onRenderProcessGone(view: WebView, detail: RenderProcessGoneDetail): Boolean {
                recreate()
                return true
            }
        }

        web.webChromeClient = object : WebChromeClient() {
            override fun onShowFileChooser(
                view: WebView, callback: ValueCallback<Array<Uri>>, params: FileChooserParams
            ): Boolean {
                chooser?.onReceiveValue(null)
                chooser = callback
                return runCatching { pickFile.launch(params.createIntent()) }
                    .onFailure { chooser = null }
                    .isSuccess
            }
        }

        WebViewCompat.addWebMessageListener(web, "baganNative", setOf(ORIGIN)) { _, message, _, isMainFrame, _ ->
            if (isMainFrame) message.data?.let(::onEditorMessage)
        }

        web.loadUrl("$ORIGIN/assets/host/index.html")
    }

    private fun onEditorMessage(text: String) {
        val msg = JSONObject(text)
        when (msg.getString("type")) {
            "ready" -> {
                ready = true
                pendingLoad?.let(::load)
                pendingLoad = null
            }
            "state" -> {
                enable(undo, msg.getBoolean("canUndo"))
                enable(redo, msg.getBoolean("canRedo"))
            }
            "xml" -> {
                writeDraft(msg.getString("xml"))
                setDirty(true)
            }
            "png" -> {
                val data = msg.getString("data").substringAfter("base64,")
                pendingPng = Base64.decode(data, Base64.DEFAULT)
                createPng.launch(fileName.substringBeforeLast('.') + ".png")
            }
        }
    }

    private fun command(name: String) = web.evaluateJavascript("Bagan.command('$name')", null)

    private fun load(content: String) =
        web.evaluateJavascript("Bagan.load(${JSONObject.quote(content)})", null)

    private fun newDiagram() {
        fileUri = null
        fileName = "Tanpa judul.drawio"
        draft.delete()
        setDirty(false)
        load("")
    }

    private fun open(uri: Uri) {
        runCatching {
            val bytes = contentResolver.openInputStream(uri)!!.use { it.readBytes() }
            require(bytes.size <= 20 * 1024 * 1024) { "Berkas lebih dari 20 MB" }
            val isPng = bytes.size > 4 && bytes[1] == 'P'.code.toByte() && bytes[2] == 'N'.code.toByte()
            val text = if (isPng) "" else String(bytes).removePrefix("\uFEFF").trim()
            val isSvg = !isPng && text.contains("<svg")
                    && !text.startsWith("<mxfile") && !text.startsWith("<mxGraphModel")
            val content = when {
                isPng -> "data:image/png;base64," + Base64.encodeToString(bytes, Base64.NO_WRAP)
                isSvg -> "data:image/svg+xml;base64," + Base64.encodeToString(bytes, Base64.NO_WRAP)
                else -> text.also {
                    require(it.contains("<mxfile") || it.contains("<mxGraphModel")) { "Bukan berkas diagram" }
                }
            }
            keepPermission(uri)
            val name = displayName(uri)
            // PNG/SVG tidak ditimpa dengan XML; simpan sebagai berkas .drawio baru.
            val embedded = isPng || isSvg
            fileUri = if (embedded) null else uri
            fileName = if (embedded) name.substringBefore('.') + ".drawio" else name
            if (!embedded) writeDraft(content) else draft.delete()
            setDirty(false)
            if (ready) load(content) else pendingLoad = content
        }.onFailure { toast("Gagal membuka: ${it.message}") }
    }

    private fun save(then: (() -> Unit)? = null) {
        val uri = fileUri ?: return createDocument.launch(fileName)
        web.evaluateJavascript("Bagan.getXml()") { result ->
            val xml = JSONTokener(result).nextValue() as? String
            if (xml == null) {
                toast("Editor belum siap")
                return@evaluateJavascript
            }
            writeDraft(xml)
            runCatching { contentResolver.openOutputStream(uri, "wt")!!.use { it.write(xml.toByteArray()) } }
                .onSuccess {
                    setDirty(false)
                    toast("Tersimpan")
                    then?.invoke()
                }
                .onFailure {
                    // Izin tulis tidak ada atau berkas hilang: minta lokasi baru.
                    fileUri = null
                    toast("Tidak bisa menulis ke berkas asal, pilih lokasi lain")
                    createDocument.launch(fileName)
                }
        }
    }

    private fun writeDraft(xml: String) {
        val stream = draft.startWrite()
        try {
            stream.write(xml.toByteArray())
            draft.finishWrite(stream)
        } catch (e: Exception) {
            draft.failWrite(stream)
            toast("Draf gagal disimpan: ${e.message}")
        }
    }

    private fun confirmDiscard(action: () -> Unit) {
        if (!dirty) return action()
        AlertDialog.Builder(this)
            .setTitle("Perubahan belum disimpan")
            .setPositiveButton("Simpan") { _, _ -> save(action) }
            .setNegativeButton("Buang") { _, _ ->
                draft.delete()
                setDirty(false)
                action()
            }
            .setNeutralButton("Batal", null)
            .show()
    }

    private fun setDirty(value: Boolean) {
        dirty = value
        prefs.edit()
            .putString("uri", fileUri?.toString())
            .putString("name", fileName)
            .putBoolean("dirty", value)
            .apply()
        updateTitle()
    }

    private fun updateTitle() {
        title.text = if (dirty) "* $fileName" else fileName
    }

    private fun enable(button: ImageButton, on: Boolean) {
        button.isEnabled = on
        button.alpha = if (on) 1f else 0.35f
    }

    private fun keepPermission(uri: Uri) {
        val read = Intent.FLAG_GRANT_READ_URI_PERMISSION
        val write = Intent.FLAG_GRANT_WRITE_URI_PERMISSION
        runCatching { contentResolver.takePersistableUriPermission(uri, read or write) }
            .onFailure { runCatching { contentResolver.takePersistableUriPermission(uri, read) } }
    }

    private fun displayName(uri: Uri): String =
        contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use {
            if (it.moveToFirst()) it.getString(0) else null
        } ?: "Diagram.drawio"

    private fun toast(message: String) = Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
}
