package com.northfield.evload

import androidx.test.core.app.ApplicationProvider
import com.northfield.evload.data.ai.PanelAiParserRepository
import com.northfield.evload.domain.calc.EvBidEstimator
import com.northfield.evload.domain.calc.NecLoadCalculator
import com.northfield.evload.domain.calc.WireAndVoltageDropCalculator
import com.northfield.evload.domain.export.ExportFormatter
import com.northfield.evload.domain.model.PanelSurveyInput
import com.northfield.evload.domain.model.QuoteOptionType
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class EvBidEstimatorAndExportTest {
    @Test
    fun `bid estimator computes itemized total and 3-option quote matrix`() {
        val survey = PanelSurveyInput(
            laborHours = 4.0,
            hourlyLaborRate = 125.0,
            permitFee = 150.0,
            materialMarkupPercent = 20.0,
        )
        val load = NecLoadCalculator.calculate(survey)
        val wire = WireAndVoltageDropCalculator.calculate(survey)
        val bid = EvBidEstimator.calculate(survey, load, wire)

        assertEquals(500.0, bid.laborUsd, 0.01)
        assertEquals(150.0, bid.permitUsd, 0.01)
        assertEquals(3, bid.quoteMatrix.size)
        assertTrue(bid.quoteMatrix.any { it.type == QuoteOptionType.HARDWIRED && it.recommended })
        assertTrue(bid.totalBidUsd > bid.laborUsd + bid.permitUsd)
    }

    @Test
    fun `csv sanitizer prefixes formula injection characters`() {
        assertEquals("'=CMD()", ExportFormatter.sanitizeCsvCell("=CMD()"))
        assertEquals("'+1+2", ExportFormatter.sanitizeCsvCell("+1+2"))
        assertEquals("'-SUM(A1)", ExportFormatter.sanitizeCsvCell("-SUM(A1)"))
        assertEquals("'@evil", ExportFormatter.sanitizeCsvCell("@evil"))
        assertEquals("'  =1+1", ExportFormatter.sanitizeCsvCell("  =1+1"))
        assertEquals("Normal Text", ExportFormatter.sanitizeCsvCell("Normal Text"))
    }

    @Test
    fun `json import rejects oversized payloads and clamps extreme bounds`() {
        val oversized = "{ \"projectName\": \"" + "A".repeat(270_000) + "\" }"
        assertTrue(ExportFormatter.fromSurveyJson(oversized).isFailure)

        val roundTrip = ExportFormatter.toSurveyJson(PanelSurveyInput(id = "../../evil/doc", projectName = "Test Oak"))
        val decoded = ExportFormatter.fromSurveyJson(roundTrip)
        assertTrue(decoded.isSuccess)
        assertEquals("Test Oak", decoded.getOrThrow().projectName)
        assertEquals("evildoc", decoded.getOrThrow().id)
    }

    @Test
    fun `ai parser gracefully returns offline preview when firebase is uninitialized`() = runTest {
        val context = ApplicationProvider.getApplicationContext<android.app.Application>()
        val repo = PanelAiParserRepository(context)
        val parsed = repo.analyzePanelOrBillImage(null)
        assertTrue(parsed.isOfflinePreview)
        assertEquals(150, parsed.mainBreakerAmps)
        assertTrue(parsed.evemsRecommended)
    }
}
