package com.example.ui.components

import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.isSpecified
import androidx.compose.ui.unit.sp

/**
 * Single-line responsive text that automatically scales down its font size within
 * [minFontSize]..[style.fontSize] so labels, headers, chips, and button texts fit cleanly
 * across narrow/compact screens and elevated user font scales without wrapping onto multiple lines.
 *
 * Uses plain [Text] with [onTextLayout] constraint inspection instead of `BoxWithConstraints`
 * so parent containers using `IntrinsicSize` or `TabRow` can measure intrinsics safely.
 */
@Composable
fun FitSingleLineText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = LocalTextStyle.current,
    color: Color = Color.Unspecified,
    fontWeight: FontWeight? = null,
    fontFamily: FontFamily? = null,
    textAlign: TextAlign? = null,
    minFontSize: TextUnit = 9.5.sp
) {
    val textMeasurer = rememberTextMeasurer()
    val density = LocalDensity.current
    var boundedWidthPx by remember { mutableIntStateOf(Int.MAX_VALUE) }

    val mergedStyle = remember(style, fontWeight, fontFamily, textAlign) {
        style.merge(
            TextStyle(
                fontWeight = fontWeight,
                fontFamily = fontFamily,
                textAlign = textAlign ?: TextAlign.Unspecified
            )
        )
    }

    val baseSp = if (mergedStyle.fontSize.isSpecified) mergedStyle.fontSize.value else 14f
    val minSp = minFontSize.value.coerceAtMost(baseSp)

    val fittedStyle = remember(
        text,
        mergedStyle,
        boundedWidthPx,
        minSp,
        density.density,
        density.fontScale
    ) {
        if (boundedWidthPx == Int.MAX_VALUE || boundedWidthPx <= 0 || text.isEmpty()) {
            mergedStyle
        } else {
            val baseMeasure = textMeasurer.measure(
                text = AnnotatedString(text),
                style = mergedStyle,
                maxLines = 1,
                softWrap = false,
                constraints = Constraints()
            )
            if (baseMeasure.size.width <= boundedWidthPx) {
                mergedStyle
            } else {
                var low = minSp
                var high = baseSp
                var best = minSp
                repeat(7) {
                    val mid = (low + high) / 2f
                    val candidate = mergedStyle.copy(
                        fontSize = mid.sp,
                        lineHeight = if (mergedStyle.lineHeight.isSpecified) {
                            (mergedStyle.lineHeight.value * (mid / baseSp)).sp
                        } else {
                            TextUnit.Unspecified
                        }
                    )
                    val measured = textMeasurer.measure(
                        text = AnnotatedString(text),
                        style = candidate,
                        maxLines = 1,
                        softWrap = false,
                        constraints = Constraints()
                    )
                    if (measured.size.width <= boundedWidthPx) {
                        best = mid
                        low = mid
                    } else {
                        high = mid
                    }
                }
                mergedStyle.copy(
                    fontSize = best.sp,
                    lineHeight = if (mergedStyle.lineHeight.isSpecified) {
                        (mergedStyle.lineHeight.value * (best / baseSp)).sp
                    } else {
                        TextUnit.Unspecified
                    }
                )
            }
        }
    }

    Text(
        text = text,
        modifier = modifier,
        style = fittedStyle,
        color = color,
        maxLines = 1,
        softWrap = false,
        overflow = TextOverflow.Ellipsis,
        textAlign = textAlign,
        onTextLayout = { result ->
            val maxW = if (result.layoutInput.constraints.hasBoundedWidth) {
                result.layoutInput.constraints.maxWidth
            } else {
                Int.MAX_VALUE
            }
            if (maxW != boundedWidthPx) {
                boundedWidthPx = maxW
            }
        }
    )
}
