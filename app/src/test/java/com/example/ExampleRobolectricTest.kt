package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.domain.SmartBillItem
import com.example.domain.SmartTextEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.math.BigDecimal

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertTrue("Expected non-blank app_name", appName.isNotBlank())
  }

  @Test
  fun `smart bill json round trip preserves hindi and bigdecimal values`() {
    val items = listOf(
      SmartBillItem(name = "चावल", quantity = BigDecimal("50"), unit = "kg", unitPrice = BigDecimal("40")),
      SmartBillItem(name = "Rice", quantity = BigDecimal("2.5"), unit = "kg", unitPrice = BigDecimal("65.50"))
    )
    val json = SmartTextEngine.itemsToJson(items)
    val decoded = SmartTextEngine.itemsFromJson(json)
    assertEquals(2, decoded.size)
    assertEquals("चावल", decoded[0].name)
    assertEquals(0, decoded[0].amount.compareTo(BigDecimal("2000.00")))
    assertEquals("Rice", decoded[1].name)
    assertEquals(0, decoded[1].amount.compareTo(BigDecimal("163.75")))
  }
}
