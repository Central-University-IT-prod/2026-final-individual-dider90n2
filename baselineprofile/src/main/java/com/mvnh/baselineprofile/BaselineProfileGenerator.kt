package com.mvnh.baselineprofile

import androidx.benchmark.macro.junit4.BaselineProfileRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.LargeTest
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.BySelector
import androidx.test.uiautomator.Direction
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.Until
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Generates a Baseline Profile for LoanHub, covering all critical user journeys:
 *
 * 1. **Cold startup** — wait for the Loans dashboard grid to fully render.
 * 2. **Loans dashboard** — scroll the product grid.
 * 3. **Loan application form** — open each loan product and walk through every
 *    visible step (Product Info → Loan Params → Personal Data → Passport →
 *    Employment → Summary), then exit cleanly back to the dashboard.
 * 4. **Bottom-nav tab switching** — Loans ↔ Applications.
 * 5. **Applications list** — scroll, open the filter sheet, interact with it.
 *
 * Run with:
 * ```
 * ./gradlew :app:generateReleaseBaselineProfile
 * ```
 */
@RunWith(AndroidJUnit4::class)
@LargeTest
class BaselineProfileGenerator {

    @get:Rule
    val rule = BaselineProfileRule()

    // ── Timing constants ────────────────────────────────────────────────────────
    companion object {
        private const val WAIT_TIMEOUT = 6_000L
        private const val STEP_DELAY   = 700L
        private const val ANIM_DELAY   = 400L
    }

    // ── Resource-id selectors (match testTagsAsResourceId = true in RootScreen) ─
    private val navBarSel = By.res("AppNavBar")
    private val gridSel   = By.res("LoanDashboardGrid")

    // ── Exact nav-bar label text from strings.xml ───────────────────────────────
    private val navTabLoans        = "Loans"         // R.string.loans
    private val navTabApplications = "Applications"  // R.string.applications

    // ── Other UI text from strings.xml ──────────────────────────────────────────
    private val continueText  = "Continue"           // R.string.continue_label
    private val applyText     = "Apply"              // R.string.apply_label
    private val startScratch  = "Start from scratch" // R.string.start_from_scratch
    private val discardText   = "Discard"            // R.string.save_draft_discard

    // ────────────────────────────────────────────────────────────────────────────

    @Test
    fun generate() {
        rule.collect(
            packageName = InstrumentationRegistry.getArguments().getString("targetAppId")
                ?: error("targetAppId not passed as instrumentation runner arg"),
            includeInStartupProfile = true,
            maxIterations = 5
        ) {
            // ── Journey 1: Cold startup ─────────────────────────────────
            pressHome()
            startActivityAndWait()

            device.waitFor(navBarSel)
            device.waitFor(gridSel)
            Thread.sleep(ANIM_DELAY)

            // ── Journey 2: Scroll the loans dashboard grid ──────────────
            device.scrollIfPresent(gridSel)

            // ── Journey 3: Loan application form – one product per step ─
            // Re-read the card count once; we open each product in order.
            val gridCardCount = device.findObject(gridSel)
                ?.findObjects(By.clickable(true))
                ?.size ?: 0

            for (cardIndex in 0 until gridCardCount) {
                openFormAndWalkSteps(device, cardIndex)
                device.waitFor(gridSel)
                Thread.sleep(STEP_DELAY)
            }

            // ── Journey 4: Switch to Applications tab ───────────────────
            // The nav bar is only visible on root routes, so wait for it
            // before trying to tap its items.
            device.waitFor(navBarSel)

            // Target the "Applications" label text directly — more reliable
            // than counting child nodes inside NavigationBar.
            val appsTab = device.findObject(
                By.hasAncestor(navBarSel).text(navTabApplications)
            )
            if (appsTab != null) {
                appsTab.click()
                Thread.sleep(STEP_DELAY)

                // Scroll the applications list
                device.scrollIfPresent(By.scrollable(true))

                // ── Journey 5: Open filter sheet ────────────────────────
                val filterBtn = device.findObject(By.desc("Filter"))
                if (filterBtn != null) {
                    filterBtn.click()
                    Thread.sleep(STEP_DELAY)
                    device.scrollIfPresent(By.scrollable(true))
                    device.pressBack()    // close sheet
                    Thread.sleep(STEP_DELAY)
                }

                // Switch back to Loans tab by text label
                val loansTab = device.findObject(
                    By.hasAncestor(navBarSel).text(navTabLoans)
                )
                loansTab?.click()
                Thread.sleep(STEP_DELAY)
                device.waitFor(gridSel)
            }
        }
    }

    // ────────────────────────────────────────────────────────────────────────────
    // Helpers
    // ────────────────────────────────────────────────────────────────────────────

    /**
     * Opens the loan card at [cardIndex], walks through as many form steps as
     * possible (stopping when Continue/Apply is disabled = real data required),
     * then navigates back to the dashboard, discarding any draft.
     */
    private fun openFormAndWalkSteps(device: UiDevice, cardIndex: Int) {
        val cards = device.findObject(gridSel)
            ?.findObjects(By.clickable(true))
            ?: return

        if (cardIndex >= cards.size) return

        cards[cardIndex].click()
        Thread.sleep(STEP_DELAY)

        // Dismiss "Unfinished applications" dialog if it appears
        device.findObject(By.text(startScratch))?.click()
        Thread.sleep(ANIM_DELAY)

        // Walk each step: scroll to warm composables, then advance if possible
        for (_ignored in 0 until 6) {
            device.scrollIfPresent(By.scrollable(true))

            val nextBtn = device.findObject(By.text(continueText))
                ?: device.findObject(By.text(applyText))
                ?: break    // no advance button visible — bail

            if (nextBtn.isEnabled) {
                nextBtn.click()
                Thread.sleep(STEP_DELAY)
            } else {
                // Step requires real input — composables are warmed, stop here
                break
            }
        }

        exitFormToDashboard(device)
    }

    /**
     * Presses back until the dashboard grid is visible, discarding any
     * "Save draft?" dialog that appears along the way.
     * Caps at 8 back-presses to prevent infinite loops.
     */
    private fun exitFormToDashboard(device: UiDevice) {
        var attempts = 0
        while (!device.hasObject(gridSel) && attempts < 8) {
            device.pressBack()
            Thread.sleep(STEP_DELAY)

            // "Save draft?" dialog → tap Discard
            val discard = device.findObject(By.text(discardText))
            if (discard != null) {
                discard.click()
                Thread.sleep(ANIM_DELAY)
            }
            attempts++
        }
        Thread.sleep(ANIM_DELAY)
    }

    /**
     * Scrolls the first element matching [selector] down then back up to warm
     * up lazy composables. Silently does nothing if no match is found.
     */
    private fun UiDevice.scrollIfPresent(selector: BySelector) {
        val view = findObject(selector) ?: return
        view.fling(Direction.DOWN)
        Thread.sleep(STEP_DELAY)
        view.fling(Direction.UP)
        Thread.sleep(STEP_DELAY)
    }

    private fun UiDevice.waitFor(selector: BySelector, timeout: Long = WAIT_TIMEOUT) {
        wait(Until.hasObject(selector), timeout)
    }
}