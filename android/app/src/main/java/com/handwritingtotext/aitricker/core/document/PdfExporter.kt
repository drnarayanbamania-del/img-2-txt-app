package com.handwritingtotext.aitricker.core.document

import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import java.io.File
import java.io.FileOutputStream

/**
 * Renders recognised pages to an A4 PDF with the platform's [PdfDocument], so no extra
 * library is needed. Long text flows onto continuation sheets, and every sheet is
 * numbered.
 */
object PdfExporter {

    data class Page(val title: String, val body: String)

    private const val PAGE_WIDTH = 595
    private const val PAGE_HEIGHT = 842
    private const val MARGIN = 40f
    private const val TITLE_SIZE = 14f
    private const val BODY_SIZE = 11f
    private const val FOOTER_SIZE = 9f
    private const val LINE_SPACING = 1.45f

    fun export(context: Context, pages: List<Page>, fileName: String): File {
        require(pages.isNotEmpty()) { "A PDF needs at least one page." }

        val document = PdfDocument()
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = TITLE_SIZE
            color = Color.BLACK
            isFakeBoldText = true
        }
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = BODY_SIZE
            color = Color.BLACK
        }
        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = FOOTER_SIZE
            color = Color.GRAY
        }

        val bodyLineHeight = BODY_SIZE * LINE_SPACING
        val textWidth = PAGE_WIDTH - MARGIN * 2
        var sheet = 0

        pages.forEach { page ->
            val lines = wrap(page.body, bodyPaint, textWidth)
            var cursor = 0
            var continuation = false
            do {
                sheet++
                val info = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, sheet).create()
                val pdfPage = document.startPage(info)
                val canvas = pdfPage.canvas

                val heading = if (continuation) "${page.title} (cont.)" else page.title
                var y = MARGIN + TITLE_SIZE
                canvas.drawText(heading, MARGIN, y, titlePaint)
                y += bodyLineHeight * 1.8f

                val bottom = PAGE_HEIGHT - MARGIN
                while (cursor < lines.size && y <= bottom) {
                    canvas.drawText(lines[cursor], MARGIN, y, bodyPaint)
                    cursor++
                    y += bodyLineHeight
                }

                val number = sheet.toString()
                canvas.drawText(
                    number,
                    PAGE_WIDTH - MARGIN - footerPaint.measureText(number),
                    PAGE_HEIGHT - MARGIN / 2,
                    footerPaint,
                )
                document.finishPage(pdfPage)
                continuation = true
            } while (cursor < lines.size)
        }

        val directory = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(directory, fileName)
        FileOutputStream(file).use { document.writeTo(it) }
        document.close()
        return file
    }

    /** Greedy word wrap that keeps blank lines, so paragraphs survive into the PDF. */
    private fun wrap(text: String, paint: Paint, maxWidth: Float): List<String> {
        val lines = ArrayList<String>()
        text.split('\n').forEach { paragraph ->
            val words = paragraph.trim().split(WHITESPACE).filter { it.isNotEmpty() }
            if (words.isEmpty()) {
                lines.add("")
                return@forEach
            }
            var line = StringBuilder()
            words.forEach { word ->
                val candidate = if (line.isEmpty()) word else "$line $word"
                if (paint.measureText(candidate) <= maxWidth) {
                    line = StringBuilder(candidate)
                } else {
                    if (line.isNotEmpty()) lines.add(line.toString())
                    line = StringBuilder(word)
                }
            }
            if (line.isNotEmpty()) lines.add(line.toString())
        }
        return lines
    }

    private val WHITESPACE = Regex("\\s+")
}
