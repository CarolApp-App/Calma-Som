package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.example.data.DiaryEntryEntity
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ReportExporter {
    private val dateTimeFmt = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.forLanguageTag("pt-BR"))
    private val shortDateFmt = SimpleDateFormat("dd/MM", Locale.forLanguageTag("pt-BR"))

    fun buildTextSummary(entries: List<DiaryEntryEntity>): String {
        val sb = StringBuilder()
        sb.appendLine("RELATÓRIO RESUMIDO — DIÁRIO DO ZUMBIDO (Calma Som)")
        sb.appendLine("Gerado em: ${dateTimeFmt.format(Date())}")
        sb.appendLine("--------------------------------------------------")
        sb.appendLine("Aviso: Ferramenta de apoio educacional e autorregulação.")
        sb.appendLine("Este resumo auxilia a conversa clínica com seu otorrinolaringologista.")
        sb.appendLine()

        if (entries.isEmpty()) {
            sb.appendLine("Nenhum registro salvo ainda.")
            return sb.toString()
        }

        val avgAnnoyance = entries.map { it.annoyanceScore }.average()
        val avgSleep = entries.map { it.sleepQuality }.average()
        val triggerCounts = entries
            .flatMap { it.triggersList }
            .groupingBy { it }
            .eachCount()
            .entries
            .sortedByDescending { it.value }

        sb.appendLine("RESUMO GERAL (${entries.size} registros)")
        sb.appendLine("• Média de incômodo (0–10): ${String.format(Locale.forLanguageTag("pt-BR"), "%.1f", avgAnnoyance)}")
        sb.appendLine("• Média de sono (1–5): ${String.format(Locale.forLanguageTag("pt-BR"), "%.1f", avgSleep)}")
        if (triggerCounts.isNotEmpty()) {
            sb.appendLine("• Moduladores mais frequentes:")
            triggerCounts.take(5).forEach { (tag, count) ->
                sb.appendLine("  - $tag: ${count}x")
            }
        }
        sb.appendLine()
        sb.appendLine("HISTÓRICO DETALHADO (mais recentes)")
        entries.take(30).forEach { entry ->
            sb.appendLine(
                "[${dateTimeFmt.format(Date(entry.timestamp))}] " +
                    "Incômodo: ${entry.annoyanceScore}/10 | Sono: ${entry.sleepQuality}/5"
            )
            if (entry.triggersList.isNotEmpty()) {
                sb.appendLine("  Fatores: ${entry.triggersList.joinToString(", ")}")
            }
            if (entry.note.isNotBlank()) {
                sb.appendLine("  Obs: ${entry.note}")
            }
        }
        return sb.toString()
    }

    fun shareTextReport(context: Context, entries: List<DiaryEntryEntity>) {
        val text = buildTextSummary(entries)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Relatório do Zumbido — Calma Som")
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(intent, "Compartilhar relatório em texto"))
    }

    fun sharePdfReport(context: Context, entries: List<DiaryEntryEntity>): Boolean {
        return runCatching {
            val pdfDoc = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4
            var page = pdfDoc.startPage(pageInfo)
            var canvas = page.canvas

            val titlePaint = Paint().apply {
                color = Color.parseColor("#0D2A30")
                textSize = 18f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                isAntiAlias = true
            }
            val subPaint = Paint().apply {
                color = Color.parseColor("#4C6270")
                textSize = 10.5f
                isAntiAlias = true
            }
            val headingPaint = Paint().apply {
                color = Color.parseColor("#134A4B")
                textSize = 12.5f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                isAntiAlias = true
            }
            val bodyPaint = Paint().apply {
                color = Color.parseColor("#1F2A33")
                textSize = 10.5f
                isAntiAlias = true
            }
            val linePaint = Paint().apply {
                color = Color.parseColor("#D4E1E6")
                strokeWidth = 1f
            }

            var y = 56f
            canvas.drawText("Calma Som — Relatório do Diário do Zumbido", 44f, y, titlePaint)
            y += 18f
            canvas.drawText("Gerado em ${dateTimeFmt.format(Date())} · Uso de apoio à consulta otorrinolaringológica", 44f, y, subPaint)
            y += 14f
            canvas.drawLine(44f, y, 551f, y, linePaint)
            y += 24f

            if (entries.isEmpty()) {
                canvas.drawText("Nenhum registro disponível para exportação.", 44f, y, bodyPaint)
            } else {
                val avgAnnoyance = entries.map { it.annoyanceScore }.average()
                val avgSleep = entries.map { it.sleepQuality }.average()
                val triggerCounts = entries
                    .flatMap { it.triggersList }
                    .groupingBy { it }
                    .eachCount()
                    .entries
                    .sortedByDescending { it.value }

                canvas.drawText("Resumo Geral (${entries.size} registros)", 44f, y, headingPaint)
                y += 18f
                canvas.drawText(
                    "Média de incômodo: ${String.format(Locale.forLanguageTag("pt-BR"), "%.1f", avgAnnoyance)} / 10   |   " +
                        "Média de qualidade do sono: ${String.format(Locale.forLanguageTag("pt-BR"), "%.1f", avgSleep)} / 5",
                    44f,
                    y,
                    bodyPaint
                )
                y += 20f

                if (triggerCounts.isNotEmpty()) {
                    canvas.drawText("Principais moduladores observados:", 44f, y, headingPaint)
                    y += 16f
                    triggerCounts.take(6).forEach { (tag, count) ->
                        canvas.drawText("• $tag — ${count}x", 54f, y, bodyPaint)
                        y += 14f
                    }
                    y += 10f
                }

                // Simple mini trend line of up to last 7 entries
                val last7 = entries.take(7).reversed()
                if (last7.size >= 2) {
                    canvas.drawText("Evolução do incômodo (últimos ${last7.size} registros)", 44f, y, headingPaint)
                    y += 14f
                    val chartTop = y
                    val chartHeight = 80f
                    val chartLeft = 64f
                    val chartRight = 530f
                    val chartW = chartRight - chartLeft

                    val gridPaint = Paint().apply {
                        color = Color.parseColor("#E3ECEF")
                        strokeWidth = 1f
                    }
                    val dataPaint = Paint().apply {
                        color = Color.parseColor("#2A9D96")
                        strokeWidth = 2.5f
                        isAntiAlias = true
                    }
                    val dotPaint = Paint().apply {
                        color = Color.parseColor("#134A4B")
                        isAntiAlias = true
                    }

                    listOf(0, 5, 10).forEach { v ->
                        val gy = chartTop + chartHeight - (v / 10f) * chartHeight
                        canvas.drawLine(chartLeft, gy, chartRight, gy, gridPaint)
                        canvas.drawText("$v", chartLeft - 20f, gy + 4f, subPaint)
                    }

                    last7.forEachIndexed { idx, entry ->
                        val x = chartLeft + (idx.toFloat() / (last7.size - 1)) * chartW
                        val py = chartTop + chartHeight - (entry.annoyanceScore / 10f) * chartHeight
                        if (idx > 0) {
                            val prev = last7[idx - 1]
                            val px = chartLeft + ((idx - 1).toFloat() / (last7.size - 1)) * chartW
                            val ppy = chartTop + chartHeight - (prev.annoyanceScore / 10f) * chartHeight
                            canvas.drawLine(px, ppy, x, py, dataPaint)
                        }
                        canvas.drawCircle(x, py, 3.5f, dotPaint)
                        canvas.drawText(shortDateFmt.format(Date(entry.timestamp)), x - 14f, chartTop + chartHeight + 14f, subPaint)
                    }
                    y = chartTop + chartHeight + 36f
                }

                canvas.drawLine(44f, y, 551f, y, linePaint)
                y += 20f
                canvas.drawText("Registros detalhados", 44f, y, headingPaint)
                y += 18f

                var pageNumber = 1
                entries.take(40).forEach { entry ->
                    if (y > 760f) {
                        pdfDoc.finishPage(page)
                        pageNumber++
                        page = pdfDoc.startPage(PdfDocument.PageInfo.Builder(595, 842, pageNumber).create())
                        canvas = page.canvas
                        y = 52f
                    }
                    val header = "${dateTimeFmt.format(Date(entry.timestamp))}  —  Incômodo: ${entry.annoyanceScore}/10  |  Sono: ${entry.sleepQuality}/5"
                    canvas.drawText(header, 44f, y, bodyPaint)
                    y += 13f
                    if (entry.triggersList.isNotEmpty()) {
                        canvas.drawText("Fatores: ${entry.triggersList.joinToString(", ")}", 54f, y, subPaint)
                        y += 12f
                    }
                    if (entry.note.isNotBlank()) {
                        canvas.drawText("Obs: ${entry.note.take(100)}", 54f, y, subPaint)
                        y += 12f
                    }
                    y += 8f
                }
            }

            // Footer clinical disclaimer
            canvas.drawLine(44f, 792f, 551f, 792f, linePaint)
            canvas.drawText(
                "Nota clínica: este aplicativo não realiza diagnóstico nem substitui avaliação médica otorrinolaringológica.",
                44f,
                808f,
                subPaint
            )

            pdfDoc.finishPage(page)

            val reportsDir = File(context.cacheDir, "reports").apply { mkdirs() }
            val outFile = File(reportsDir, "relatorio_zumbido_calmasom.pdf")
            FileOutputStream(outFile).use { fos ->
                pdfDoc.writeTo(fos)
            }
            pdfDoc.close()

            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                outFile
            )
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "Relatório do Zumbido (PDF) — Calma Som")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(shareIntent, "Compartilhar relatório em PDF"))
            true
        }.getOrDefault(false)
    }
}
