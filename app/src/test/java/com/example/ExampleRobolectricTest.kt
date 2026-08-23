package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.repository.SalaryRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("WORKER SINU", appName)
  }

  @Test
  fun `verify accurate salary calculation logic`() {
    // 26 working days, 26 days present, 15000 wage, 0 OT
    val result = SalaryRepository.calculateSalary(
      monthlyWage = 15000.0,
      totalWorkingDays = 26,
      presentDays = 26,
      otHours = 10.0,
      otMultiplier = 2.0,
      standardHoursPerDay = 8,
      bonus = 1000.0,
      otherDeductions = 0.0,
      deductPf = true,
      deductEsi = true
    )

    // Basic is 50% = 7500. PF (12% of 7500) = 900. ESI (0.75% of gross) = 119.25
    assertTrue(result.grossSalary > 15000.0)
    assertEquals(900.0, result.pfDeduction, 0.01)
    assertTrue(result.netTakeHomeSalary > 0)
  }
}
