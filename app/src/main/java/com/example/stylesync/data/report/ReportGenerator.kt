package com.example.stylesync.data.report

import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import com.example.stylesync.data.local.entity.GarmentEntity
import java.io.OutputStream

object ReportGenerator {

    fun inventoryCsv(items: List<GarmentEntity>, language: String): String = buildString {
        append('\uFEFF')
        val headers = if (language == "es") "Nombre,Categoría,Color" else "Name,Category,Color"
        append(headers).append("\r\n")
        items.sortedWith(compareBy({ it.category }, { it.name })).forEach {
            append(csv(it.name)).append(',')
                .append(csv(localizedCategory(it.category, language))).append(',')
                .append(csv(it.colorHex)).append("\r\n")
        }
    }

    private fun csv(v: String) = "\"" + v.replace("\"", "\"\"") + "\""

    private fun localizedCategory(category: String, language: String): String {
        if (language != "en") return when (category) {
            "Top" -> "Parte superior"
            "Bottom" -> "Parte inferior"
            else -> category
        }
        return when (category) {
            "Calzado" -> "Footwear"
            "Accesorio" -> "Accessory"
            else -> category
        }
    }

    fun weeklyPdf(
        out: OutputStream,
        title: String,
        week: List<Pair<String, List<GarmentEntity>>>,
        emptyDayMessage: String,
        language: String
    ) {
        val pageW = 595
        val pageH = 842
        val margin = 40f
        val titlePaint = Paint().apply { textSize = 20f; isFakeBoldText = true }
        val dayPaint = Paint().apply { textSize = 14f; isFakeBoldText = true }
        val textPaint = Paint().apply { textSize = 12f }
        val grayPaint = Paint().apply { textSize = 12f; color = Color.GRAY }
        val swatch = Paint()

        val pdf = PdfDocument()
        var pageNum = 1
        var page = pdf.startPage(PdfDocument.PageInfo.Builder(pageW, pageH, pageNum).create())
        var canvas = page.canvas
        var y = margin + 20f
        canvas.drawText(title, margin, y, titlePaint)
        y += 36f

        for ((day, items) in week) {
            val needed = 26f + maxOf(1, items.size) * 20f + 12f
            if (y + needed > pageH - margin) {
                pdf.finishPage(page)
                pageNum++
                page = pdf.startPage(PdfDocument.PageInfo.Builder(pageW, pageH, pageNum).create())
                canvas = page.canvas
                y = margin + 20f
            }
            canvas.drawText(day, margin, y, dayPaint)
            y += 22f
            if (items.isEmpty()) {
                canvas.drawText(emptyDayMessage, margin + 16f, y, grayPaint)
                y += 20f
            } else {
                items.forEach { g ->
                    swatch.color = runCatching { Color.parseColor(g.colorHex) }.getOrDefault(Color.LTGRAY)
                    canvas.drawRect(margin + 16f, y - 10f, margin + 26f, y, swatch)
                    canvas.drawText("${g.name}  (${localizedCategory(g.category, language)})", margin + 34f, y, textPaint)
                    y += 20f
                }
            }
            y += 12f
        }
        pdf.finishPage(page)
        pdf.writeTo(out)
        pdf.close()
    }
}