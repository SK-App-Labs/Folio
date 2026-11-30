package com.folioledger.app.macrobenchmark

import androidx.benchmark.macro.junit4.BaselineProfileRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.LargeTest
import androidx.test.uiautomator.By
import androidx.test.uiautomator.Direction
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
@LargeTest
class BaselineProfileGenerator {

    @get:Rule
    val baselineProfileRule = BaselineProfileRule()

    @Test
    fun generateBaselineProfile() {
        exerciseVersion19Classes()

        baselineProfileRule.collect(
            packageName = PACKAGE_NAME,
            includeInStartupProfile = true,
        ) {
            // 1. Cold launch the app
            pressHome()
            startActivityAndWait()

            // 2. Wait until main screen UI loads
            device.waitForIdle()

            // 3. Dismiss welcome sheet / enter demo mode if present
            try {
                device.findObject(By.text("Explore with Demo Data"))?.click()
                device.waitForIdle()
                device.findObject(By.text("Preview App with Live Demo Data"))?.click()
                device.waitForIdle()
            } catch (_: Throwable) {
                // Sheet might already be dismissed or not present
            }

            // 4. Perform fling scroll journey on transaction feed safely
            try {
                device.waitForIdle()
                val scrollableList = device.findObject(By.scrollable(true))
                scrollableList?.let {
                    it.setGestureMargin(device.displayWidth / 10)
                    it.fling(Direction.DOWN)
                    device.waitForIdle()
                    it.fling(Direction.UP)
                    device.waitForIdle()
                }
            } catch (_: Throwable) {
                // Ignore transient UI stale object exceptions during fling
            }

            // 5. Visit Stats tab to compile charts and canvas widgets
            try {
                device.findObject(By.text("Stats"))?.click()
                device.waitForIdle()
            } catch (_: Throwable) {
            }

            // 6. Visit Accounts tab to compile passbook hero cards
            try {
                device.findObject(By.text("Accounts"))?.click()
                device.waitForIdle()
            } catch (_: Throwable) {
            }

            // 7. Visit Settings tab to compile settings, backup, reminder & tip jar views
            try {
                device.findObject(By.text("Settings"))?.click()
                device.waitForIdle()
            } catch (_: Throwable) {
            }

            // 8. Return to Transactions tab
            try {
                device.findObject(By.text("Trans."))?.click()
                device.waitForIdle()
            } catch (_: Throwable) {
            }
        }
    }

    private fun exerciseVersion19Classes() {
        try {
            Class.forName("com.folioledger.app.data.backup.SafBackupMirrorEngine")
            Class.forName("com.folioledger.app.data.backup.SafBackupMirrorScheduler")
            Class.forName("com.folioledger.app.data.backup.SafBackupMirrorWorker")
            Class.forName("com.folioledger.app.data.notification.DailyLogReminderActionReceiver")
            Class.forName("com.folioledger.app.data.notification.DailyLogReminderScheduler")
            Class.forName("com.folioledger.app.data.notification.DailyLogReminderWorker")
            Class.forName("com.folioledger.app.domain.util.DailyLogReminderCalculator")
            Class.forName("com.folioledger.app.domain.util.BudgetWindowAndRolloverCalculator")
            Class.forName("com.folioledger.app.domain.util.CompetitorCsvParser")
            Class.forName("com.folioledger.app.ui.settings.sheets.TipJarBottomSheet")
            Class.forName("com.folioledger.app.ui.settings.sheets.DailyLogReminderBottomSheet")
        } catch (_: Throwable) {
            // Best-effort class reference preloading
        }
    }

    companion object {
        private const val PACKAGE_NAME = "com.skal.folio"
    }
}
