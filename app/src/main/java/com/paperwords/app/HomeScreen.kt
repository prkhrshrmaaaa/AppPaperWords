package com.paperwords.app

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.withStyle
import androidx.compose.foundation.text.ClickableText
import com.paperwords.app.ui.theme.*

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    bookTitle: String,
    onBookTitleChange: (String) -> Unit,
    author: String,
    onAuthorChange: (String) -> Unit,
    quote: String,
    onQuoteChange: (String) -> Unit,
    showErrors: Boolean,
    onGenerate: () -> Unit,
) {
    val uriHandler = LocalUriHandler.current
    val footerText = buildAnnotatedString {
        append("Made with care by ")
        pushStringAnnotation(tag = "website", annotation = "https://sharmaprakhar.framer.website")
        withStyle(
            SpanStyle(
                fontStyle = FontStyle.Italic,
                textDecoration = TextDecoration.Underline
            )
        ) {
            append("Prakhar")
        }
        pop()
    }
    val headlineText = buildAnnotatedString {
        append("Turn words into ")
        withStyle(SpanStyle(fontStyle = FontStyle.Italic, color = Accent)) {
            append("art")
        }
        append(".")
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Bg),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
        // ---------- HEADER ----------
        Column(
            modifier = Modifier
                .padding(top = 56.dp, bottom = 32.dp, start = 24.dp, end = 24.dp)
                .widthIn(max = 480.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "BOOK QUOTE POSTER MAKER",
                color = Accent,
                fontSize = 11.sp,
                letterSpacing = 2.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(16.dp))
            Text(
                text = headlineText,
                fontFamily = HeadlineFont,
                fontSize = 34.sp,
                fontWeight = FontWeight.Bold,
                color = Ink,
                textAlign = TextAlign.Center,
                lineHeight = 40.sp
            )
            Spacer(Modifier.height(16.dp))
            Text(
                text = "Because some words deserve more than a screenshot",
                color = InkMuted,
                fontSize = 16.sp,
                textAlign = TextAlign.Center,
                lineHeight = 24.sp
            )
        }

        // ---------- FORM CARD ----------
        Column(
            modifier = Modifier
                .padding(horizontal = 24.dp)
                .widthIn(max = 520.dp)
                .fillMaxWidth()
                .shadow(elevation = 8.dp, shape = RoundedCornerShape(16.dp), ambientColor = Ink.copy(alpha = 0.12f))
                .background(SurfaceColor, RoundedCornerShape(16.dp))
                .border(1.dp, BorderColor, RoundedCornerShape(16.dp))
                .padding(28.dp)
        ) {
            // Book + Author row
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                LabeledField(
                    modifier = Modifier.weight(1f),
                    label = "BOOK TITLE",
                    value = bookTitle,
                    onValueChange = { if (it.length <= 80) onBookTitleChange(it) },
                    placeholder = "e.g. Meditations",
                    isError = showErrors && bookTitle.isBlank(),
                    imeAction = ImeAction.Next
                )
                LabeledField(
                    modifier = Modifier.weight(1f),
                    label = "AUTHOR",
                    value = author,
                    onValueChange = { if (it.length <= 60) onAuthorChange(it) },
                    placeholder = "e.g. Marcus Aurelius",
                    isError = showErrors && author.isBlank(),
                    imeAction = ImeAction.Next
                )
            }

            Spacer(Modifier.height(24.dp))

            // Quote field
            Column {
                FieldLabel("QUOTE")
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = quote,
                    onValueChange = { if (it.length <= 400) onQuoteChange(it) },
                    placeholder = { Text("Paste the quote you love...", color = InkMuted.copy(alpha = 0.7f)) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 120.dp),
                    isError = showErrors && quote.isBlank(),
                    colors = fieldColors(),
                    shape = RoundedCornerShape(10.dp)
                )
                Text(
                    text = "${quote.length} / 400",
                    fontSize = 12.sp,
                    color = InkMuted,
                    textAlign = TextAlign.End,
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
                )
            }

            Spacer(Modifier.height(8.dp))

            // Generate button
            Button(
                onClick = onGenerate,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = Color.White)
            ) {
                Text("Generate Poster  →", fontSize = 16.sp, fontWeight = FontWeight.Medium)
            }
        }

        Spacer(Modifier.height(24.dp))
        }

        ClickableText(
            text = footerText,
            onClick = { offset ->
                footerText.getStringAnnotations(tag = "website", start = offset, end = offset)
                    .firstOrNull()
                    ?.let { uriHandler.openUri(it.item) }
            },
            style = TextStyle(fontSize = 12.sp, color = InkMuted),
            modifier = Modifier.padding(bottom = 24.dp)
        )
    }
}

@Composable
private fun LabeledField(
    modifier: Modifier = Modifier,
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    isError: Boolean,
    imeAction: ImeAction
) {
    Column(modifier = modifier) {
        FieldLabel(label)
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = { Text(placeholder, color = InkMuted.copy(alpha = 0.7f), maxLines = 1) },
            singleLine = true,
            isError = isError,
            colors = fieldColors(),
            shape = RoundedCornerShape(10.dp),
            keyboardOptions = KeyboardOptions(imeAction = imeAction),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun FieldLabel(text: String) {
    Text(
        text = text,
        fontSize = 11.sp,
        letterSpacing = 1.5.sp,
        fontWeight = FontWeight.Medium,
        color = InkMuted
    )
}

@Composable
private fun fieldColors() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = Bg,
    unfocusedContainerColor = Bg,
    disabledContainerColor = Bg,
    focusedBorderColor = Accent,
    unfocusedBorderColor = BorderColor,
    errorBorderColor = Accent,
    cursorColor = Accent,
    focusedTextColor = Ink,
    unfocusedTextColor = Ink,
)
