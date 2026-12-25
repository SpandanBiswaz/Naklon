package com.spandan.naklon.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.CheckBoxOutlineBlank
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.spandan.naklon.ui.theme.NaklonBorder
import com.spandan.naklon.ui.theme.NaklonSurface
import com.spandan.naklon.ui.theme.NaklonSurfaceElevated
import com.spandan.naklon.ui.theme.NaklonTextMuted
import com.spandan.naklon.ui.theme.NaklonTextPrimary

/**
 * Lightweight, offline-first Markdown + LaTeX math previewer tailored for student notes.
 * Supports headings, checklists (`- [ ]` / `- [x]`), bullet lists, fenced code blocks,
 * block LaTeX (`$$...$$`), inline LaTeX (`$...$`), bold, italic, and inline code.
 */
@Composable
fun MarkdownLatexPreview(
    markdown: String,
    modifier: Modifier = Modifier,
    onToggleChecklist: ((lineIndex: Int, checked: Boolean) -> Unit)? = null
) {
    val lines = markdown.lines()
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        var i = 0
        while (i < lines.size) {
            val line = lines[i]
            val trimmed = line.trim()

            when {
                // Fenced code block ```
                trimmed.startsWith("```") -> {
                    val lang = trimmed.removePrefix("```").trim()
                    val codeLines = mutableListOf<String>()
                    i++
                    while (i < lines.size && !lines[i].trim().startsWith("```")) {
                        codeLines.add(lines[i])
                        i++
                    }
                    Surface(
                        color = NaklonSurface,
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.dp, NaklonBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            if (lang.isNotEmpty()) {
                                Text(
                                    text = lang.uppercase(),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = NaklonTextMuted,
                                    modifier = Modifier.padding(bottom = 6.dp)
                                )
                            }
                            Text(
                                text = codeLines.joinToString("\n"),
                                fontFamily = FontFamily.Monospace,
                                fontSize = 13.sp,
                                lineHeight = 19.sp,
                                color = NaklonTextPrimary,
                                modifier = Modifier.horizontalScroll(rememberScrollState())
                            )
                        }
                    }
                }

                // Block LaTeX math $$...$$
                trimmed.startsWith("$$") -> {
                    val mathLines = mutableListOf<String>()
                    if (trimmed.length > 2 && trimmed.endsWith("$$")) {
                        mathLines.add(trimmed.removeSurrounding("$$").trim())
                    } else {
                        i++
                        while (i < lines.size && !lines[i].trim().startsWith("$$")) {
                            mathLines.add(lines[i].trim())
                            i++
                        }
                    }
                    LatexBlock(expression = mathLines.joinToString("\n"))
                }

                // Headings
                trimmed.startsWith("### ") -> Text(
                    text = formatInline(trimmed.removePrefix("### ")),
                    style = MaterialTheme.typography.titleMedium,
                    color = NaklonTextPrimary
                )

                trimmed.startsWith("## ") -> Text(
                    text = formatInline(trimmed.removePrefix("## ")),
                    style = MaterialTheme.typography.headlineSmall.copy(fontSize = 19.sp),
                    color = NaklonTextPrimary,
                    modifier = Modifier.padding(top = 6.dp)
                )

                trimmed.startsWith("# ") -> Text(
                    text = formatInline(trimmed.removePrefix("# ")),
                    style = MaterialTheme.typography.headlineSmall,
                    color = NaklonTextPrimary,
                    modifier = Modifier.padding(top = 8.dp)
                )

                // Checklists
                trimmed.startsWith("- [ ] ") || trimmed.startsWith("- [x] ") || trimmed.startsWith("- [X] ") -> {
                    val lineIndex = i
                    val checked = trimmed.startsWith("- [x] ") || trimmed.startsWith("- [X] ")
                    val label = trimmed.substring(6)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = onToggleChecklist != null) {
                                onToggleChecklist?.invoke(lineIndex, !checked)
                            }
                            .padding(vertical = 2.dp)
                    ) {
                        Icon(
                            imageVector = if (checked) Icons.Default.CheckBox else Icons.Default.CheckBoxOutlineBlank,
                            contentDescription = if (checked) "Completed" else "Incomplete",
                            tint = if (checked) NaklonTextPrimary else NaklonTextMuted,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = formatInline(label),
                            style = MaterialTheme.typography.bodyLarge.copy(
                                color = if (checked) NaklonTextMuted else NaklonTextPrimary,
                                textDecoration = if (checked) TextDecoration.LineThrough else TextDecoration.None
                            ),
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    }
                }

                // Bullet item
                trimmed.startsWith("- ") || trimmed.startsWith("* ") -> {
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "•",
                            color = NaklonTextMuted,
                            modifier = Modifier.padding(end = 8.dp)
                        )
                        Text(
                            text = formatInline(trimmed.substring(2)),
                            style = MaterialTheme.typography.bodyLarge,
                            color = NaklonTextPrimary
                        )
                    }
                }

                // Horizontal rule
                trimmed == "---" || trimmed == "***" -> {
                    HorizontalDivider(color = NaklonBorder, thickness = 1.dp)
                }

                // Blank line
                trimmed.isEmpty() -> Unit

                // Regular paragraph
                else -> Text(
                    text = formatInline(trimmed),
                    style = MaterialTheme.typography.bodyLarge,
                    color = NaklonTextPrimary
                )
            }
            i++
        }
    }
}

@Composable
private fun LatexBlock(expression: String) {
    Surface(
        color = NaklonSurface,
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(1.dp, NaklonBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Text(
                text = prettyLatex(expression),
                fontFamily = FontFamily.Serif,
                fontStyle = FontStyle.Italic,
                fontSize = 17.sp,
                lineHeight = 24.sp,
                color = NaklonTextPrimary,
                modifier = Modifier.horizontalScroll(rememberScrollState())
            )
        }
    }
}

private fun formatInline(text: String): AnnotatedString = buildAnnotatedString {
    var i = 0
    while (i < text.length) {
        when {
            text.startsWith("**", i) -> {
                val end = text.indexOf("**", i + 2)
                if (end > i + 2) {
                    pushStyle(SpanStyle(fontWeight = FontWeight.Bold, color = NaklonTextPrimary))
                    append(text.substring(i + 2, end))
                    pop()
                    i = end + 2
                } else {
                    append(text[i++])
                }
            }

            text[i] == '`' -> {
                val end = text.indexOf('`', i + 1)
                if (end > i + 1) {
                    pushStyle(
                        SpanStyle(
                            fontFamily = FontFamily.Monospace,
                            background = NaklonSurfaceElevated,
                            color = NaklonTextPrimary
                        )
                    )
                    append(" ${text.substring(i + 1, end)} ")
                    pop()
                    i = end + 1
                } else {
                    append(text[i++])
                }
            }

            text[i] == '$' -> {
                val end = text.indexOf('$', i + 1)
                if (end > i + 1) {
                    pushStyle(
                        SpanStyle(
                            fontFamily = FontFamily.Serif,
                            fontStyle = FontStyle.Italic,
                            color = NaklonTextPrimary,
                            background = NaklonSurface
                        )
                    )
                    append(" ${prettyLatex(text.substring(i + 1, end))} ")
                    pop()
                    i = end + 1
                } else {
                    append(text[i++])
                }
            }

            else -> append(text[i++])
        }
    }
}

/**
 * Converts common LaTeX commands into crisp Unicode glyphs for zero-dependency offline rendering.
 */
private fun prettyLatex(raw: String): String = raw
    .replace(Regex("""\\frac\{([^}]*)\}\{([^}]*)\}""")) { "(${it.groupValues[1]}) / (${it.groupValues[2]})" }
    .replace(Regex("""\\sqrt\{([^}]*)\}""")) { "√(${it.groupValues[1]})" }
    .replace("\\pm", "±")
    .replace("\\times", "×")
    .replace("\\cdot", "·")
    .replace("\\div", "÷")
    .replace("\\neq", "≠")
    .replace("\\leq", "≤")
    .replace("\\geq", "≥")
    .replace("\\approx", "≈")
    .replace("\\infty", "∞")
    .replace("\\sum", "∑")
    .replace("\\int", "∫")
    .replace("\\pi", "π")
    .replace("\\theta", "θ")
    .replace("\\alpha", "α")
    .replace("\\beta", "β")
    .replace("\\gamma", "γ")
    .replace("\\Delta", "Δ")
    .replace("\\lambda", "λ")
    .replace("\\sigma", "σ")
    .replace("\\rightarrow", "→")
    .replace("^2", "²")
    .replace("^3", "³")
