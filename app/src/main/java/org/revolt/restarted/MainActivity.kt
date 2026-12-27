package org.revolt.restarted

import android.app.Activity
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
            "Your existing RVGL game files are detected separately. The native RVGL engine still has to be connected before racing can start.",
            14,
            textMuted,
            false
        ))
        content.addView(engineCard, matchWrap())

        content.addView(gap(16))
        val dataCard = card()
        dataCard.addView(text("YOUR GAME DATA", 11, accentColor, true))
        dataCard.addView(gap(8))
        dataStatus = text("Looking for RVGL", 18, Color.WHITE, true)
        dataCard.addView(dataStatus)
        dataCard.addView(gap(7))
        dataDetail = text(
            "We look for your existing files in Internal storage/RVGL. Android will ask you to confirm access once. Your files stay where they are.",
            14,
            textMuted,
            false
        )
        dataCard.addView(dataDetail)
        dataCard.addView(gap(14))
        chooseButton = actionButton("Locate RVGL folder") { chooseGameFolder() }
        dataCard.addView(chooseButton, matchWrap())
        content.addView(dataCard, matchWrap())

        content.addView(gap(20))
        content.addView(text("BUILT AROUND RVGL", 11, accentColor, true))
        content.addView(gap(10))
        content.addView(text("01   Existing RVGL folder, no duplicate data", 15, Color.WHITE, false))
        content.addView(gap(9))
        content.addView(text("02   Original driving physics remain the target", 15, Color.WHITE, false))
        content.addView(gap(9))
        content.addView(text("03   Visual upgrades must preserve performance", 15, Color.WHITE, false))
        content.addView(gap(24))
        content.addView(text(
            "This build locates and checks your game data. It is not playable yet because the matching RVGL native engine has not been integrated.",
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

        if (prefs.getString(KEY_GAME_FOLDER, null) == null) {
            content.post { chooseGameFolder() }
        }
    }

    private fun chooseGameFolder() {
        val initialFolder = DocumentsContract.buildDocumentUri(
            EXTERNAL_STORAGE_PROVIDER,
            INTERNAL_RVGL_DOCUMENT_ID
        )
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT_TREE).apply {
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)
            putExtra(DocumentsContract.EXTRA_INITIAL_URI, initialFolder)
        }
        try {
            startActivityForResult(intent, REQUEST_GAME_FOLDER)
        } catch (_: Exception) {
            dataStatus.text = "Couldn't open the folder picker"
            dataDetail.text = "Open your Files app and make sure Internal storage/RVGL exists, then try again."
        }
    }

    @Deprecated("Handled for compatibility with the platform document picker")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != REQUEST_GAME_FOLDER) return
        if (resultCode != RESULT_OK) {
            if (prefs.getString(KEY_GAME_FOLDER, null) == null) {
                dataStatus.text = "RVGL folder not connected"
                dataDetail.text = "Create or locate Internal storage/RVGL, then tap Locate RVGL folder."
            }
            return
        }

        val uri = data?.data ?: return
        val rootId = runCatching { DocumentsContract.getTreeDocumentId(uri) }.getOrNull()
        if (!isInternalRvglFolder(rootId)) {
            dataStatus.text = "Select Internal storage/RVGL"
            dataDetail.text = "Choose the folder named RVGL directly inside Internal storage, not a parent folder or a different copy."
            return
        }

        val flags = data.flags and Intent.FLAG_GRANT_READ_URI_PERMISSION
        try {
            contentResolver.takePersistableUriPermission(uri, flags)
        } catch (_: SecurityException) {
            dataStatus.text = "Folder access wasn't saved"
            dataDetail.text = "Please choose Internal storage/RVGL again and allow read access."
            return
        }
        prefs.edit().putString(KEY_GAME_FOLDER, uri.toString()).apply()
        showFolderResult(uri)
    }

    private fun restoreSavedFolder() {
        val saved = prefs.getString(KEY_GAME_FOLDER, null) ?: return
        val uri = runCatching { Uri.parse(saved) }.getOrNull()
        if (uri == null) {
            prefs.edit().remove(KEY_GAME_FOLDER).apply()
            return
        }
        val rootId = runCatching { DocumentsContract.getTreeDocumentId(uri) }.getOrNull()
        if (!isInternalRvglFolder(rootId)) {
            prefs.edit().remove(KEY_GAME_FOLDER).apply()
            return
        }
        showFolderResult(uri)
    }

    private fun isInternalRvglFolder(documentId: String?): Boolean {
        if (documentId == null) return false
        val volume = documentId.substringBefore(':', "")
        val path = documentId.substringAfter(':', "")
        return volume.equals("primary", ignoreCase = true) &&
            path.trimEnd('/').substringAfterLast('/').equals("RVGL", ignoreCase = true)
    }

    private fun showFolderResult(uri: Uri) {
        val result = inspectGameFolder(uri)
        dataStatus.text = if (result.valid) "RVGL folder found" else "RVGL folder is incomplete"
        dataDetail.text = buildString {
            append(result.summary)
            if (result.missing.isNotEmpty()) {
                append("\nMissing folders: ")
                append(result.missing.joinToString(", "))
            }
        }
        chooseButton.text = "Rescan RVGL folder"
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
                    "RVGL's expected game folders are present in Internal storage/RVGL. The native engine still needs to be connected before the data can be used in-game.",
                    emptyList()
                )
            } else {
                FolderCheck(false, "Found Internal storage/RVGL, but its game-data structure is incomplete.", missing)
            }
        } catch (_: Exception) {
            FolderCheck(false, "Android couldn't read this folder. Check that it still exists and rescan.", emptyList())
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
        private const val EXTERNAL_STORAGE_PROVIDER = "com.android.externalstorage.documents"
        private const val INTERNAL_RVGL_DOCUMENT_ID = "primary:RVGL"
    }
}
