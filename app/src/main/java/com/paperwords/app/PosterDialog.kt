package com.paperwords.app

import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.paperwords.app.ui.theme.*
import kotlinx.coroutines.launch
import kotlin.math.*

@Composable
fun PosterDialog(
    bookTitle: String,
    author: String,
    quote: String,
    palette: PosterPalette,
    customColor: Color?,
    fontIndex: Int,
    onFontChange: (Int) -> Unit,
    onReshuffle: () -> Unit,
    onCustomColor: (Color) -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val graphicsLayer = rememberGraphicsLayer()

    val effective = customColor?.let { deriveColorsFromBackground(it) } ?: palette
    var hexText by remember(customColor) { mutableStateOf((customColor ?: palette.background).toHexString()) }
    var hexError by remember { mutableStateOf(false) }
    var saving by remember { mutableStateOf(false) }
    var showColorPicker by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = SurfaceColor,
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .heightIn(max = 680.dp)
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp)
            ) {
                // ---------- HEADER ----------
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "YOUR POSTER PREVIEW",
                        fontSize = 12.sp,
                        letterSpacing = 2.sp,
                        fontWeight = FontWeight.Medium,
                        color = Accent
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "Close", tint = InkMuted)
                    }
                }

                Spacer(Modifier.height(12.dp))

                // ---------- POSTER (captured for PNG export) ----------
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .drawWithContent {
                            graphicsLayer.record { this@drawWithContent.drawContent() }
                            drawLayer(graphicsLayer)
                        }
                ) {
                    PosterContent(
                        bookTitle = bookTitle,
                        author = author,
                        quote = quote,
                        palette = effective,
                        fontIndex = fontIndex
                    )
                }

                Spacer(Modifier.height(20.dp))

                // ---------- FONT PICKER ----------
                Text(
                    "QUOTE FONT",
                    fontSize = 11.sp,
                    letterSpacing = 1.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = InkMuted
                )
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(quoteFonts.size) { i ->
                        val font = quoteFonts[i]
                        val active = i == fontIndex
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(if (active) Ink else Color.Transparent)
                                .border(1.5.dp, if (active) Ink else BorderColor, RoundedCornerShape(999.dp))
                                .clickableNoRipple { onFontChange(i) }
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text(
                                font.label,
                                fontFamily = font.family,
                                fontStyle = font.style,
                                fontWeight = font.weight,
                                fontSize = 13.sp,
                                color = if (active) Bg else InkMuted
                            )
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                // ---------- CUSTOM COLOUR ----------
                Text(
                    "CUSTOM COLOUR",
                    fontSize = 11.sp,
                    letterSpacing = 1.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = InkMuted
                )
                Spacer(Modifier.height(12.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Bg, RoundedCornerShape(10.dp))
                        .border(1.5.dp, BorderColor, RoundedCornerShape(10.dp))
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val swatchColor = parseHexColor(hexText) ?: effective.background
                    Box {
                        Box(
                            modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(swatchColor)
                            .border(1.5.dp, BorderColor, RoundedCornerShape(6.dp))
                            .clickable { showColorPicker = !showColorPicker }
                        )

                        DropdownMenu(
                            expanded = showColorPicker,
                            onDismissRequest = { showColorPicker = false },
                            modifier = Modifier
                                .background(SurfaceColor)
                                .padding(12.dp)
                        ) {
                            ColorPickerSquare(
                                selectedColor = swatchColor,
                                onColorSelected = { color ->
                                    hexText = color.toHexString()
                                    hexError = false
                                    onCustomColor(color)
                                },
                                modifier = Modifier.size(200.dp)
                            )
                        }
                    }
                    OutlinedTextField(
                        value = hexText,
                        onValueChange = {
                            hexText = it
                            hexError = false
                        },
                        singleLine = true,
                        isError = hexError,
                        placeholder = { Text("#000000") },
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = SurfaceColor,
                            unfocusedContainerColor = SurfaceColor,
                            focusedBorderColor = Accent,
                            unfocusedBorderColor = BorderColor,
                        ),
                        shape = RoundedCornerShape(8.dp),
                        textStyle = androidx.compose.ui.text.TextStyle(fontSize = 14.sp)
                    )
                    TextButton(
                        onClick = {
                            val parsed = parseHexColor(hexText)
                            if (parsed == null) {
                                hexError = true
                            } else {
                                onCustomColor(parsed)
                            }
                        },
                        colors = ButtonDefaults.textButtonColors(containerColor = Accent, contentColor = Color.White),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text("Apply", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    }
                }

                Spacer(Modifier.height(12.dp))

                // ---------- RESHUFFLE ----------
                OutlinedButton(
                    onClick = onReshuffle,
                    modifier = Modifier.fillMaxWidth().height(46.dp),
                    shape = RoundedCornerShape(10.dp),
                    border = androidx.compose.foundation.BorderStroke(1.5.dp, BorderColor),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = InkMuted)
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Try another colour", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                }

                Spacer(Modifier.height(10.dp))

                // ---------- DOWNLOAD ----------
                Button(
                    onClick = {
                        if (saving) return@Button
                        saving = true
                        scope.launch {
                            val bitmap = graphicsLayer.toImageBitmap().asAndroidBitmap()
                            val ok = saveBitmapToGallery(context, bitmap)
                            saving = false
                            Toast.makeText(
                                context,
                                if (ok) "Saved to Pictures/PaperWords" else "Couldn't save — try again",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = Color.White)
                ) {
                    if (saving) {
                        Text("Preparing…", fontSize = 15.sp, fontWeight = FontWeight.Medium)
                    } else {
                        Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Download as PNG", fontSize = 15.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }
        }
    }
}

/** The poster itself — this composable is what gets captured and exported as a PNG. */
@Composable
private fun PosterContent(
    bookTitle: String,
    author: String,
    quote: String,
    palette: PosterPalette,
    fontIndex: Int,
) {
    val font = quoteFonts[fontIndex]
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 240.dp)
            .background(palette.background)
    ) {
        // Decorative giant opening quote mark
        Text(
            text = "\u201C",
            fontFamily = DecoFont,
            fontWeight = FontWeight.Black,
            fontStyle = FontStyle.Italic,
            fontSize = 100.sp,
            color = palette.decoColor,
            modifier = Modifier
                .align(Alignment.TopStart)
                .offset(x = 20.dp, y = (-18).dp)
        )

        Column(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(horizontal = 28.dp)
                .padding(top = 64.dp, bottom = 32.dp)
        ) {
            Text(
                text = "\u201C$quote\u201D",
                fontFamily = font.family,
                fontStyle = font.style,
                fontWeight = font.weight,
                fontSize = 18.sp,
                lineHeight = 28.sp,
                color = palette.quoteColor,
            )

            Spacer(Modifier.height(24.dp))

            Box(
                modifier = Modifier
                    .width(40.dp)
                    .height(1.dp)
                    .background(palette.ruleColor)
            )

            Spacer(Modifier.height(16.dp))

            Text(
                text = bookTitle.uppercase(),
                fontFamily = DMSansFont,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp,
                letterSpacing = 1.5.sp,
                color = palette.quoteColor.copy(alpha = 0.9f)
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "\u2014 ${author.uppercase()}",
                fontFamily = DMSansFont,
                fontSize = 12.sp,
                letterSpacing = 1.5.sp,
                color = palette.metaColor
            )
        }
    }
}

/** Simple clickable modifier without a ripple, used for the font pills. */
@Composable
private fun Modifier.clickableNoRipple(onClick: () -> Unit): Modifier = this.then(
    Modifier.clickable(
        interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
        indication = null,
        onClick = onClick
    )
)

@Composable
fun ColorPickerSquare(
    selectedColor: Color,
    onColorSelected: (Color) -> Unit,
    modifier: Modifier = Modifier
) {
    val hsv = remember(selectedColor) {
        val hsv = FloatArray(3)
        android.graphics.Color.colorToHSV(selectedColor.toArgb(), hsv)
        hsv
    }

    BoxWithConstraints(modifier = modifier.aspectRatio(1f)) {
        val width = constraints.maxWidth.toFloat()
        val height = constraints.maxHeight.toFloat()
        val selectedOffset = colorPickerOffset(hsv, width, height)

        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectDragGestures { change, _ ->
                        onColorSelected(getColorFromPickerOffset(change.position, width, height))
                    }
                }
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        onColorSelected(getColorFromPickerOffset(offset, width, height))
                    }
                }
        ) {
            val hueGradient = Brush.horizontalGradient(
                listOf(
                    Color.Red, Color.Yellow, Color.Green, Color.Cyan, Color.Blue, Color.Magenta, Color.Red
                )
            )
            drawRect(brush = hueGradient)
            drawRect(
                brush = Brush.verticalGradient(
                    colorStops = arrayOf(
                        0f to Color.White,
                        0.5f to Color.Transparent,
                        1f to Color.Black
                    )
                )
            )

            drawCircle(
                color = Color.White,
                radius = 6.dp.toPx(),
                center = selectedOffset,
                style = Stroke(width = 2.dp.toPx())
            )
            drawCircle(
                color = Color.Black,
                radius = 7.dp.toPx(),
                center = selectedOffset,
                style = Stroke(width = 1.dp.toPx())
            )
        }
    }
}

private fun getColorFromPickerOffset(offset: Offset, width: Float, height: Float): Color {
    val hue = (offset.x.coerceIn(0f, width) / width) * 360f
    val verticalPosition = offset.y.coerceIn(0f, height) / height
    return if (verticalPosition <= 0.5f) {
        Color.hsv(hue, verticalPosition * 2f, 1f)
    } else {
        Color.hsv(hue, 1f, (1f - verticalPosition) * 2f)
    }
}

private fun colorPickerOffset(hsv: FloatArray, width: Float, height: Float): Offset {
    val x = (hsv[0] / 360f) * width
    val y = if (hsv[2] >= 0.99f) {
        (hsv[1] / 2f) * height
    } else {
        (1f - hsv[2] / 2f) * height
    }
    return Offset(x.coerceIn(0f, width), y.coerceIn(0f, height))
}
