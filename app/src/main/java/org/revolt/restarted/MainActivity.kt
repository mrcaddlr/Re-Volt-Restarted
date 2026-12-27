package org.revolt.restarted

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.provider.DocumentsContract
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private val pageColor = Color.rgb(12, 16, 23)
    private val cardColor = Color.rgb(25, 33, 45)
    private val accentColor = Color.rgb(255, 119, 54)
    private val textMuted = Color.rgb(164, 176, 192)
    private val prefs by lazy { getSharedPreferences("revolt_setup", MODE_PRIVATE) }

    private lateinit var dataStatus: TextView
    private lateinit var dataDetail: TextView
    private lateinit var chooseButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = pageColor
        window.navigationBarColor = pageColor

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(22), dp(28), dp(22), dp(28))
            setBackgroundColor(pageColor)
        }

        content.addView(text("RVGL / ANDROID", 12, accentColor, true))
        content.addView(gap(16))
        content.addView(text("RE-VOLT\nRESTARTED", 36, Color.WHITE, true))
        content.addView(gap(10))
        content.addView(text(
            "The original RC racing experience, rebuilt around a cleaner Android home.",
            16,
            textMuted,
            false
        ))
        content.addView(gap(26))

        val engineCard = card()
        engineCard.addView(text("ENGINE", 11, accentColor, true))
        engineCard.addView(gap(8))
        engineCard.addView(text("RVGL runtime not connected", 19, Color.WHITE, true))
        engineCard.addView(gap(7))
        engineCard.addView(text(
            "The Android interface is ready for the matching RVGL engine package. The game will stay unavailable until that native runtime is present.",
            14,
            textMuted,
            false
        ))
        content.addView(engineCard, matchWrap())

        content.addView(gap(16))
        val dataCard = card()
        dataCard.addView(text("YOUR GAME DATA", 11, accentColor, true))
        dataCard.addView(gap(8))
        dataStatus = text("No game folder selected", 18, Color.WHITE, true)
        dataCard.addView(dataStatus)
        dataCard.addView(gap(7))
        dataDetail = text(
            "Choose the folder containing your RVGL / Re-Volt files. Nothing is uploaded or bundled.",
            14,
            textMuted,
            false
        )
        dataCard.addView(dataDetail)
        dataCard.addView(gap(14))
        chooseButton = actionButton("Choose game folder") { chooseGameFolder() }
        dataCard.addView(chooseButton, matchWrap())
        content.addView(dataCard, matchWrap())

        content.addView(gap(16))
        val sourcesCard = card()
        sourcesCard.addView(text("CONTENT SOURCES", 11, accentColor, true))
        sourcesCard.addView(gap(8))
        sourcesCard.addView(text("Get the files from Re-Volt I/O", 19, Color.WHITE, true))
        sourcesCard.addView(gap(7))
        sourcesCard.addView(text(
            "These open the source-hosted downloads in your browser. After downloading, extract the archives into your selected game folder. The app does not rehost or bundle game files.",
            14,
            textMuted,
            false
        ))
        sourcesCard.addView(gap(14))
        sourcesCard.addView(actionButton("Download core game assets") {
            openDownload(CORE_ASSETS_URL)
        }, matchWrap())
        sourcesCard.addView(gap(8))
        sourcesCard.addView(actionButton("Download Dreamcast extras") {
            openDownload(DREAMCAST_PACK_URL)
        }, matchWrap())
        sourcesCard.addView(gap(8))
        sourcesCard.addView(actionButton("Download PSX soundtrack") {
            openDownload(PSX_SOUNDTRACK_URL)
        }, matchWrap())
        sourcesCard.addView(gap(10))
        sourcesCard.addView(text(
            "The PSX soundtrack archive is about 160 MB. Keep enough free storage before downloading.",
            12,
            textMuted,
            false
        ))
        content.addView(sourcesCard, matchWrap())

        content.addView(gap(20))
        content.addView(text("BUILD NOTES", 11, accentColor, true))
        content.addView(gap(10))
        content.addView(text("01   Original handling stays the baseline", 15, Color.WHITE, false))
        content.addView(gap(9))
        content.addView(text("02   Game files stay on your device", 15, Color.WHITE, false))
        content.addView(gap(9))
        content.addView(text("03   Visual upgrades follow real-device profiling", 15, Color.WHITE, false))
        content.addView(gap(24))
        content.addView(text(
            "This build is the setup shell, not a playable game yet. The native RVGL runtime still needs to be integrated before launch can be enabled.",
            12,
            textMuted,
            false
        ))

        val scroll = ScrollView(this).apply {
            isFillViewport = true
            clipToPadding = false
            addView(content)
        }
        setContentView(scroll)
        restoreSavedFolder()
    }

    private fun chooseGameFolder() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT_TREE).apply {
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
            addFlags(Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)
        }
        startActivityForResult(intent, REQUEST_GAME_FOLDER)
    }

    private fun openDownload(url: String) {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(this, "No browser is available to open this download.", Toast.LENGTH_LONG).show()
        }
    }

    @Deprecated("Handled for compatibility with the platform document picker")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != REQUEST_GAME_FOLDER || resultCode != RESULT_OK) return
        val uri = data?.data ?: return
        val flags = data.flags and
            (Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
        try {
            contentResolver.takePersistableUriPermission(uri, flags)
        } catch (_: SecurityException) {
            dataStatus.text = "Folder permission wasn't saved"
            dataDetail.text = "Please choose the folder again and allow access."
            return
        }
        prefs.edit().putString(KEY_GAME_FOLDER, uri.toString()).apply()
        showFolderResult(uri)
    }

    private fun restoreSavedFolder() {
        val saved = prefs.getString(KEY_GAME_FOLDER, null) ?: return
        runCatching { Uri.parse(saved) }
            .onSuccess(::showFolderResult)
            .onFailure {
                dataStatus.text = "Choose your game folder again"
                dataDetail.text = "The saved folder permission is no longer available."
            }
    }

    private fun showFolderResult(uri: Uri) {
        val result = inspectGameFolder(uri)
        dataStatus.text = if (result.valid) "Game data folder selected" else "Folder needs attention"
        dataDetail.text = buildString {
            append(result.summary)
            if (result.missing.isNotEmpty()) {
                append("\nMissing folders: ")
                append(result.missing.joinToString(", "))
            }
        }
        chooseButton.text = "Change game folder"
    }

    private fun inspectGameFolder(treeUri: Uri): FolderCheck {
        return try {
            val rootId = DocumentsContract.getTreeDocumentId(treeUri)
            val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, rootId)
            val names = mutableSetOf<String>()
            contentResolver.query(
                childrenUri,
                arrayOf(
                    DocumentsContract.Document.COLUMN_DISPLAY_NAME,
                    DocumentsContract.Document.COLUMN_MIME_TYPE
                ),
                null,
                null,
                null
            )?.use { cursor ->
                val nameColumn = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DISPLAY_NAME)
                val typeColumn = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_MIME_TYPE)
                while (cursor.moveToNext()) {
                    if (nameColumn >= 0 && typeColumn >= 0 &&
                        cursor.getString(typeColumn) == DocumentsContract.Document.MIME_TYPE_DIR) {
                        cursor.getString(nameColumn)?.let(names::add)
                    }
                }
            }
            val missing = GameDataValidator.missingRequiredDirectories(names)
            if (missing.isEmpty()) {
                FolderCheck(
                    true,
                    "The expected game folders are present. The native engine still needs to be integrated before this data can be used in-game.",
                    emptyList()
                )
            } else {
                FolderCheck(false, "This doesn't look like a complete RVGL game-data root.", missing)
            }
        } catch (_: Exception) {
            FolderCheck(false, "Couldn't read this folder. Try selecting the game-data root itself.", emptyList())
        }
    }

    private fun card() = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(18), dp(18), dp(18), dp(18))
        background = rounded(cardColor, 20)
    }

    private fun actionButton(label: String, onClick: () -> Unit) = Button(this).apply {
        text = label
        isAllCaps = false
        textSize = 15f
        setTextColor(Color.WHITE)
        background = rounded(accentColor, 14)
        setPadding(dp(18), dp(10), dp(18), dp(10))
        setOnClickListener { onClick() }
    }

    private fun text(value: String, size: Int, color: Int, bold: Boolean) =
        TextView(this).apply {
            text = value
            textSize = size.toFloat()
            setTextColor(color)
            typeface = if (bold) Typeface.create("sans-serif", Typeface.BOLD)
                else Typeface.create("sans-serif", Typeface.NORMAL)
            letterSpacing = if (bold) 0.025f else 0f
            gravity = Gravity.START
            setLineSpacing(dp(3).toFloat(), 1f)
        }

    private fun gap(height: Int) = View(this).apply {
        layoutParams = LinearLayout.LayoutParams(1, dp(height))
    }

    private fun matchWrap() = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT,
        ViewGroup.LayoutParams.WRAP_CONTENT
    )

    private fun rounded(color: Int, radius: Int) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(radius).toFloat()
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    private data class FolderCheck(val valid: Boolean, val summary: String, val missing: List<String>)

    companion object {
        private const val REQUEST_GAME_FOLDER = 4102
        private const val KEY_GAME_FOLDER = "game_folder_uri"
        private const val CORE_ASSETS_URL = "https://distribute.re-volt.io/packs/game_files.zip"
        private const val DREAMCAST_PACK_URL = "https://distribute.re-volt.io/packs/rvgl_dcpack.zip"
        private const val PSX_SOUNDTRACK_URL = "https://files.re-volt.io/soundtracks/rv_soundtrack_psx.7z"
    }
}
