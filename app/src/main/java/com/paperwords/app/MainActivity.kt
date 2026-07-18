package com.paperwords.app

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.paperwords.app.ui.theme.Bg
import com.paperwords.app.ui.theme.PaperWordsTheme

class MainActivity : ComponentActivity() {

    private var sharedQuote by mutableStateOf<String?>(null)
    private var shareRequestId by mutableStateOf(0)

    // Only needed on Android 9 (API 28) and below — Android 10+ uses scoped storage
    // and doesn't require this permission to save into MediaStore.
    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (!granted) {
            Toast.makeText(this, "Storage permission is needed to save posters", Toast.LENGTH_LONG).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        receiveSharedText(intent)

        if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.P) {
            requestPermissionLauncher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
        }

        setContent {
            PaperWordsTheme {
                PaperWordsApp(
                    sharedQuote = sharedQuote,
                    shareRequestId = shareRequestId
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        receiveSharedText(intent)
    }

    private fun receiveSharedText(intent: Intent?) {
        if (intent?.action != Intent.ACTION_SEND || intent.type != "text/plain") return

        val text = intent.getCharSequenceExtra(Intent.EXTRA_TEXT)
            ?.toString()
            ?.removeWrappingQuotationMarks()
            ?.take(MAX_QUOTE_LENGTH)
            ?: return

        if (text.isNotBlank()) {
            sharedQuote = text
            shareRequestId++
        }
    }

    private companion object {
        const val MAX_QUOTE_LENGTH = 400
    }
}

private fun String.removeWrappingQuotationMarks(): String {
    val text = trim()
    if (text.length < 2) return text

    val quotePairs = listOf(
        '"' to '"',
        '\u201C' to '\u201D',
        '\u2018' to '\u2019',
        '\u00AB' to '\u00BB',
        '\u201E' to '\u201C',
        '\u2039' to '\u203A'
    )
    return if (quotePairs.any { (opening, closing) -> text.first() == opening && text.last() == closing }) {
        text.substring(1, text.length - 1).trim()
    } else {
        text
    }
}

@Composable
fun PaperWordsApp(
    sharedQuote: String? = null,
    shareRequestId: Int = 0
) {
    var bookTitle by remember { mutableStateOf("") }
    var author by remember { mutableStateOf("") }
    var quote by remember { mutableStateOf("") }
    var showErrors by remember { mutableStateOf(false) }

    var showPoster by remember { mutableStateOf(false) }
    var paletteIndex by remember { mutableStateOf(0) }
    var fontIndex by remember { mutableStateOf(0) }
    var customColor by remember { mutableStateOf<Color?>(null) }

    LaunchedEffect(shareRequestId) {
        sharedQuote?.let {
            quote = it
            showErrors = false
        }
    }

    Scaffold(containerColor = Bg) {
        HomeScreen(
            modifier = Modifier.fillMaxSize(),
            bookTitle = bookTitle,
            onBookTitleChange = { bookTitle = it },
            author = author,
            onAuthorChange = { author = it },
            quote = quote,
            onQuoteChange = { quote = it },
            showErrors = showErrors,
            onGenerate = {
                if (bookTitle.isBlank() || author.isBlank() || quote.isBlank()) {
                    showErrors = true
                } else {
                    showErrors = false
                    customColor = null
                    paletteIndex = randomPaletteIndex(excludeIndex = paletteIndex)
                    fontIndex = 0
                    showPoster = true
                }
            }
        )
        // Note: HomeScreen supplies its own top padding to sit under the status bar,
        // so Scaffold's inner padding is intentionally not applied here to avoid
        // doubling up the spacing.
    }

    if (showPoster) {
        PosterDialog(
            bookTitle = bookTitle,
            author = author,
            quote = quote,
            palette = posterPalettes[paletteIndex],
            customColor = customColor,
            fontIndex = fontIndex,
            onFontChange = { fontIndex = it },
            onReshuffle = {
                customColor = null
                paletteIndex = randomPaletteIndex(excludeIndex = paletteIndex)
            },
            onCustomColor = { customColor = it },
            onDismiss = { showPoster = false }
        )
    }
}
