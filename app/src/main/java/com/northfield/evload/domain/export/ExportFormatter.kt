package com.northfield.evload.domain.export

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.northfield.evload.domain.model.EvBidResult
import com.northfield.evload.domain.model.PanelLoadResult
import com.northfield.evload.domain.model.PanelSurveyInput
import com.northfield.evload.domain.model.WireSizingResult
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.io.FileOutputStream
import java.util.Locale

object ExportFormatter {
    private const val MAX_IMPORT_JSON_BYTES = 256 * 1024
    private val FORMULA_PREFIX_CHARS = setOf('=', '+', '-', '@', '\t', '\r')
    private val CSV_QUOTE_CHARS = setOf(',', '"', '\n', '\r')
    private val json = Json {
        ignoreUnknownKeys = true
        prettyPrint = true
        encodeDefaults = true
    }

    fun sanitizeCsvCell(raw: String): String {
        val trimmedStart = raw.trimStart()
        val needsPrefix = trimmedStart.firstOrNull()?.let { it in FORMULA_PREFIX_CHARS } ?: false
        val safe = if (needsPrefix) "'$raw" else raw
        val escaped = safe.replace("\"", "\"\"")
        return if (escaped.any { it in CSV_QUOTE_CHARS }) {
            "\"$escaped\""
        } else {
            escaped
        }
    }

    fun toCsv(
        survey: PanelSurveyInput,
        load: PanelLoadResult,
        wire: WireSizingResult,
        bid: EvBidResult,
    ): String {
        val rows = mutableListOf(
            listOf("Section", "Field", "Value", "Units/Notes"),
            listOf("Survey", "Project Name", survey.projectName, survey.address),
            listOf("Survey", "Service Bus Rating", "${load.serviceAmps}", "A @ 240V"),
            listOf("Load Calc", "Citation", load.necCitation, load.status.name),
            listOf("Load Calc", "General Subtotal", "${load.generalSubtotalVa}", "VA"),
            listOf("Load Calc", "General After Demand", "${load.generalAfterDemandVa}", "VA"),
            listOf("Load Calc", "Largest HVAC", "${load.hvacVa}", "VA"),
            listOf("Load Calc", "EVSE Demand (125%)", "${load.effectiveEvseVa}", "VA"),
            listOf(
                "Load Calc",
                "Total Calculated Load",
                String.format(Locale.US, "%.1f", load.totalCalculatedAmps),
                "A (${String.format(Locale.US, "%.1f", load.utilizationPercent)}%)",
            ),
            listOf("Wire Sizing", "EVSE Continuous Amps", "${wire.evseAmps}", "A"),
            listOf("Wire Sizing", "Required OCPD Breaker", "${wire.requiredBreakerAmps}", "A 2-Pole"),
            listOf(
                "Wire Sizing",
                "Selected Conductor",
                "${wire.selectedAwg} ${wire.conductorMaterial.name}",
                wire.conduitTradeSize,
            ),
            listOf(
                "Wire Sizing",
                "Voltage Drop",
                String.format(Locale.US, "%.2f%%", wire.voltageDropPercent),
                "${wire.oneWayRunFeet} ft run",
            ),
        )
        bid.lineItems.forEach { item ->
            rows += listOf(
                "Bid",
                item.labelKey,
                String.format(Locale.US, "%.2f", item.amountUsd),
                item.detail,
            )
        }
        rows += listOf("Bid", "Total Bid", String.format(Locale.US, "%.2f", bid.totalBidUsd), "USD")
        return rows.joinToString(separator = "\n") { cols ->
            cols.joinToString(separator = ",") { sanitizeCsvCell(it) }
        }
    }

    fun toPermitSummaryText(
        survey: PanelSurveyInput,
        load: PanelLoadResult,
        wire: WireSizingResult,
        bid: EvBidResult,
    ): String = buildString {
        appendLine("EVLOAD — NEC 220.82 & EVSE INSTALLATION SUMMARY")
        appendLine("Project: ${survey.projectName}")
        if (survey.address.isNotBlank()) {
            appendLine("Site: ${survey.address}")
        }
        appendLine("Method: ${load.necCitation}")
        appendLine("--------------------------------------------------")
        appendLine("Service Panel: ${load.serviceAmps}A (80% Cont. Limit: ${load.continuousThresholdAmps.toInt()}A)")
        appendLine("General Loads (100% / 40%): ${load.generalAfterDemandVa} VA")
        appendLine("Largest HVAC / Heat: ${load.hvacVa} VA")
        appendLine(
            "EVSE Load (${wire.evseAmps}A Cont.): ${load.effectiveEvseVa} VA " +
                if (load.evemsEnabled) "(EVEMS Active)" else "(125% Rule)",
        )
        appendLine(
            String.format(
                Locale.US,
                "Total Calculated: %.1fA (%.1f%% bus) -> %s",
                load.totalCalculatedAmps,
                load.utilizationPercent,
                load.status.name,
            ),
        )
        appendLine("--------------------------------------------------")
        appendLine("OCPD Breaker: ${wire.requiredBreakerAmps}A 2-Pole")
        appendLine("Conductor: ${wire.selectedAwg} ${wire.conductorMaterial.name} + ${wire.groundAwg} EGC")
        appendLine("Raceway: ${wire.conduitTradeSize} (${wire.oneWayRunFeet} ft)")
        appendLine(
            String.format(
                Locale.US,
                "Voltage Drop: %.2fV (%.2f%%)",
                wire.voltageDropVolts,
                wire.voltageDropPercent,
            ),
        )
        appendLine("--------------------------------------------------")
        bid.lineItems.forEach { item ->
            appendLine(
                String.format(Locale.US, "%-20s $%8.2f  (%s)", item.labelKey, item.amountUsd, item.detail),
            )
        }
        appendLine(String.format(Locale.US, "ESTIMATED TOTAL: $%.2f", bid.totalBidUsd))
    }

    fun toSurveyJson(survey: PanelSurveyInput): String = json.encodeToString(survey)

    fun fromSurveyJson(rawJson: String): Result<PanelSurveyInput> {
        val bytes = rawJson.toByteArray(Charsets.UTF_8)
        if (bytes.size > MAX_IMPORT_JSON_BYTES) {
            return Result.failure(IllegalArgumentException("Survey JSON exceeds 256 KB limit"))
        }
        return runCatching {
            val decoded = json.decodeFromString<PanelSurveyInput>(rawJson)
            val safeId = decoded.id
                .replace(Regex("[^A-Za-z0-9_-]"), "")
                .take(48)
                .ifBlank { "imported-survey" }
            decoded.copy(
                id = safeId,
                projectName = decoded.projectName.take(120),
                address = decoded.address.take(200),
                notes = decoded.notes.take(2000),
                homeSqFt = decoded.homeSqFt.coerceIn(0, 25_000),
                smallApplianceCircuits = decoded.smallApplianceCircuits.coerceIn(0, 10),
                electricRangeVa = decoded.electricRangeVa.coerceIn(0, 25_000),
                electricDryerVa = decoded.electricDryerVa.coerceIn(0, 15_000),
                waterHeaterVa = decoded.waterHeaterVa.coerceIn(0, 15_000),
                poolSpaVa = decoded.poolSpaVa.coerceIn(0, 25_000),
                customApplianceVa = decoded.customApplianceVa.coerceIn(0, 40_000),
                hvacCoolingVa = decoded.hvacCoolingVa.coerceIn(0, 50_000),
                electricHeatVa = decoded.electricHeatVa.coerceIn(0, 50_000),
                historicalPeakKw = decoded.historicalPeakKw.coerceIn(0.0, 250.0),
                oneWayRunFeet = decoded.oneWayRunFeet.coerceIn(1, 500),
                laborHours = decoded.laborHours.coerceIn(0.5, 40.0),
                hourlyLaborRate = decoded.hourlyLaborRate.coerceIn(25.0, 450.0),
                permitFee = decoded.permitFee.coerceIn(0.0, 2500.0),
                materialMarkupPercent = decoded.materialMarkupPercent.coerceIn(0.0, 100.0),
            )
        }
    }

    data class ProposalData(
        val survey: PanelSurveyInput,
        val load: PanelLoadResult,
        val wire: WireSizingResult,
        val bid: EvBidResult,
        val brandTitle: String,
    )

    fun writeProposalPdf(
        outputFile: File,
        data: ProposalData,
    ): Result<File> = runCatching {
        outputFile.parentFile?.mkdirs()
        val document = PdfDocument()
        try {
            val pageInfo = PdfDocument.PageInfo.Builder(612, 792, 1).create()
            val page = document.startPage(pageInfo)
            drawProposalPage(page.canvas, data)
            document.finishPage(page)
            FileOutputStream(outputFile).use { stream ->
                document.writeTo(stream)
            }
        } finally {
            document.close()
        }
        outputFile
    }

    private fun drawProposalPage(
        canvas: Canvas,
        data: ProposalData,
    ) {
        val survey = data.survey
        val load = data.load
        val wire = data.wire
        val bid = data.bid
        val brandTitle = data.brandTitle
        val titlePaint = Paint().apply {
            color = Color.rgb(12, 23, 19)
            textSize = 20f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            isAntiAlias = true
        }
        val headerPaint = Paint().apply {
            color = Color.rgb(0, 122, 51)
            textSize = 13f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            isAntiAlias = true
        }
        val bodyPaint = Paint().apply {
            color = Color.rgb(32, 46, 40)
            textSize = 11f
            typeface = Typeface.MONOSPACE
            isAntiAlias = true
        }
        val rulePaint = Paint().apply {
            color = Color.rgb(200, 215, 208)
            strokeWidth = 1.5f
        }

        var y = 52f
        canvas.drawText(brandTitle, 44f, y, titlePaint)
        y += 22f
        canvas.drawText("Project: ${survey.projectName} | ${survey.address}", 44f, y, bodyPaint)
        y += 16f
        canvas.drawLine(44f, y, 568f, y, rulePaint)
        y += 24f

        canvas.drawText("1. NEC 220.82 / 625 LOAD CALCULATION", 44f, y, headerPaint)
        y += 18f
        val loadLines = listOf(
            "Service Bus: ${load.serviceAmps}A (80% Cont. Limit: ${load.continuousThresholdAmps.toInt()}A)",
            "Method: ${load.necCitation}",
            "General Loads After Demand: ${load.generalAfterDemandVa} VA",
            "Largest HVAC / Heat: ${load.hvacVa} VA",
            "EVSE Load (${wire.evseAmps}A): ${load.effectiveEvseVa} VA",
            String.format(
                Locale.US,
                "Total Calculated: %.1fA (%.1f%%) -> %s",
                load.totalCalculatedAmps,
                load.utilizationPercent,
                load.status.name,
            ),
        )
        loadLines.forEach { line ->
            canvas.drawText(line, 44f, y, bodyPaint)
            y += 16f
        }

        y += 10f
        canvas.drawText("2. CONDUCTOR, BREAKER & VOLTAGE DROP", 44f, y, headerPaint)
        y += 18f
        val wireLines = listOf(
            "OCPD Breaker: ${wire.requiredBreakerAmps}A 2-Pole",
            "Conductor: ${wire.selectedAwg} ${wire.conductorMaterial.name} + ${wire.groundAwg} EGC",
            "Wiring Method: ${wire.wiringMethod.name} (${wire.conduitTradeSize})",
            String.format(
                Locale.US,
                "Run: %d ft | Drop: %.2fV (%.2f%%)",
                wire.oneWayRunFeet,
                wire.voltageDropVolts,
                wire.voltageDropPercent,
            ),
        )
        wireLines.forEach { line ->
            canvas.drawText(line, 44f, y, bodyPaint)
            y += 16f
        }

        y += 10f
        canvas.drawText("3. ITEMIZED INSTALLATION BID & QUOTE MATRIX", 44f, y, headerPaint)
        y += 18f
        bid.lineItems.forEach { item ->
            val line = String.format(
                Locale.US,
                "%-18s $%8.2f  %s",
                item.labelKey,
                item.amountUsd,
                item.detail,
            )
            canvas.drawText(line, 44f, y, bodyPaint)
            y += 16f
        }
        y += 8f
        canvas.drawLine(44f, y, 568f, y, rulePaint)
        y += 20f
        canvas.drawText(
            String.format(Locale.US, "TOTAL INSTALLATION BID: $%.2f USD", bid.totalBidUsd),
            44f,
            y,
            titlePaint,
        )
        y += 22f
        bid.quoteMatrix.forEach { opt ->
            val recTag = if (opt.recommended) " [RECOMMENDED]" else ""
            canvas.drawText(
                String.format(Locale.US, "Option %-14s $%.2f%s", opt.type.name, opt.totalUsd, recTag),
                44f,
                y,
                bodyPaint,
            )
            y += 16f
        }
    }
}
