package com.urik.keyboard.ui.keyboard.components

import android.view.View
import android.widget.Button
import com.urik.keyboard.theme.Default
import com.urik.keyboard.theme.KeyboardTheme
import com.urik.keyboard.theme.ThemeManager
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
class ClipboardPanelConsentTest {
    private lateinit var panel: ClipboardPanel

    @Before
    fun setup() {
        val context = RuntimeEnvironment.getApplication()
        val themeManager: ThemeManager = mock()
        val themeFlow = MutableStateFlow<KeyboardTheme>(Default)
        whenever(themeManager.currentTheme).thenReturn(themeFlow)
        panel = ClipboardPanel(context, themeManager)
    }

    private fun findButtonByText(text: String): Button? {
        fun search(view: View): Button? {
            if (view is Button && view.text?.toString() == text) return view
            if (view is android.view.ViewGroup) {
                for (i in 0 until view.childCount) {
                    search(view.getChildAt(i))?.let { return it }
                }
            }
            return null
        }
        return search(panel)
    }

    private fun isVisibleInPanel(view: View): Boolean {
        var current: View? = view
        while (current != null && current !== panel) {
            if (current.visibility != View.VISIBLE) return false
            current = current.parent as? View
        }
        return true
    }

    private fun showContent() {
        panel.showClipboardContent(
            pinnedItems = emptyList(),
            recentItems = emptyList(),
            onItemClick = {},
            onPinToggle = {},
            onDelete = {},
            onDeleteAll = {},
            onClose = {}
        )
    }

    @Test
    fun `opt-in screen is showing but history list is not`() {
        panel.showConsentScreen(onAccepted = {}, onDeclined = {})

        assertTrue(isVisibleInPanel(findButtonByText("Turn on")!!))
        assertTrue(panel.isShowing)
        assertFalse(panel.isShowingContent)
    }

    @Test
    fun `turn on and not now buttons call their callbacks`() {
        var accepted = 0
        var declined = 0
        panel.showConsentScreen(onAccepted = { accepted++ }, onDeclined = { declined++ })

        findButtonByText("Turn on")!!.performClick()
        findButtonByText("Not now")!!.performClick()

        assertEquals(1, accepted)
        assertEquals(1, declined)
    }

    @Test
    fun `showing content after opt-in replaces the opt-in screen`() {
        panel.showConsentScreen(onAccepted = {}, onDeclined = {})

        showContent()

        assertTrue(panel.isShowingContent)
        assertFalse(isVisibleInPanel(findButtonByText("Turn on")!!))
        assertTrue(isVisibleInPanel(findButtonByText("Recent")!!))
    }

    @Test
    fun `hidden panel is not showing content`() {
        showContent()
        panel.hide()

        assertFalse(panel.isShowingContent)
    }
}
