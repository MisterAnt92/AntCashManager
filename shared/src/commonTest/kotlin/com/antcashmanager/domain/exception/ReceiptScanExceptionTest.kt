package com.antcashmanager.domain.exception

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class ReceiptScanExceptionTest {
    @Test
    fun ocrFailed_shouldNotContainRootCauseMessage_whenCauseHasText() {
        val extractedText = "TOTALE 42,50 EUR presso Mario Rossi"
        val exception = ReceiptScanException.OcrFailed(IllegalStateException(extractedText))

        assertFalse(exception.message.orEmpty().contains(extractedText))
        assertFalse(exception.message.orEmpty().contains("Mario Rossi"))
    }

    @Test
    fun ocrFailed_shouldNameCauseType_whenCauseProvided() {
        val exception = ReceiptScanException.OcrFailed(IllegalStateException("secret"))

        assertEquals("OCR processing failed: IllegalStateException", exception.message)
    }
}
