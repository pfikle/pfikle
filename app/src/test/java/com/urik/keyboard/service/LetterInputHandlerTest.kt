package com.urik.keyboard.service

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.mockito.Mockito.mock
import org.mockito.Mockito.verify
import org.mockito.MockitoAnnotations
import org.mockito.kotlin.any
import org.mockito.kotlin.inOrder
import org.mockito.kotlin.never
import org.mockito.kotlin.verifyBlocking
import org.mockito.kotlin.whenever

class LetterInputHandlerTest {
    private lateinit var handler: LetterInputHandler
    private lateinit var realInputState: InputStateManager
    private lateinit var mockOutputBridge: OutputBridge
    private lateinit var mockSuggestionPipeline: SuggestionPipeline
    private lateinit var mockSwipeSpaceManager: SwipeSpaceManager
    private lateinit var closeable: AutoCloseable
    private val coordinateStateClearCalls = mutableListOf<Unit>()
    private val autoCapArgs = mutableListOf<String>()

    @Before
    fun setUp() {
        closeable = MockitoAnnotations.openMocks(this)
        realInputState = InputStateManager(
            viewCallback = mock(ViewCallback::class.java),
            onShiftStateChanged = {},
            isCapsLockOn = { false },
            cancelDebounceJob = {}
        )
        mockOutputBridge = mock(OutputBridge::class.java)
        mockSuggestionPipeline = mock(SuggestionPipeline::class.java)
        mockSwipeSpaceManager = mock(SwipeSpaceManager::class.java)
        handler = LetterInputHandler(
            inputState = realInputState,
            outputBridge = mockOutputBridge,
            suggestionPipeline = mockSuggestionPipeline,
            swipeSpaceManager = mockSwipeSpaceManager,
            onCoordinateStateClear = {
                coordinateStateClearCalls.add(Unit)
                realInputState.clearInternalStateOnly()
            },
            onCheckAutoCapitalization = { autoCapArgs.add(it) }
        )
    }

    @After
    fun tearDown() {
        closeable.close()
    }

    @Test
    fun handle_constructsWithRealInputStateAndMockedDependencies() {
        assertEquals(0, coordinateStateClearCalls.size)
        assertEquals(0, autoCapArgs.size)
    }

    @Test
    fun handle_directCommitField_sendsCharacterDirectly() {
        realInputState.isDirectCommitField = true
        handler.handle("a")
        verify(mockOutputBridge).sendCharacter("a")
    }

    @Test
    fun handle_normalInput_updatesDisplayBuffer() {
        handler.handle("a")
        assertEquals("a", realInputState.displayBuffer)
    }

    @Test
    fun `handle isSuggestionsDisabled sends character directly without composing`() {
        realInputState.isSuggestionsDisabled = true
        handler.handle("a")
        verify(mockOutputBridge).sendCharacter("a")
        assertEquals("", realInputState.displayBuffer)
    }

    private fun pauseOn(word: String) {
        realInputState.displayBuffer = word
        realInputState.spellConfirmationState = SpellConfirmationState.AWAITING_CONFIRMATION
        realInputState.pendingWordForLearning = word
    }

    @Test
    fun `letter after a paused word adds the missing space and starts a new word`() {
        pauseOn("teh")
        whenever(mockOutputBridge.safeGetTextAfterCursor(any(), any())).thenReturn("")
        whenever(mockOutputBridge.safeGetTextBeforeCursor(any(), any())).thenReturn("teh ")

        handler.handle("q")

        inOrder(mockOutputBridge) {
            verify(mockOutputBridge).clearSpellConfirmationState()
            verify(mockOutputBridge).finishComposingText()
            verify(mockOutputBridge).commitText(" ", 1)
            verify(mockOutputBridge).setComposingText("q", 1)
        }
        assertEquals("q", realInputState.displayBuffer)
        assertEquals(SpellConfirmationState.NORMAL, realInputState.spellConfirmationState)
    }

    @Test
    fun `letter after a paused word does not learn the paused word`() {
        pauseOn("teh")
        whenever(mockOutputBridge.safeGetTextAfterCursor(any(), any())).thenReturn("")
        whenever(mockOutputBridge.safeGetTextBeforeCursor(any(), any())).thenReturn("teh ")

        handler.handle("q")

        verifyBlocking(mockSuggestionPipeline, never()) { learnWordAndInvalidateCache(any(), any()) }
        verifyBlocking(mockSuggestionPipeline, never()) { confirmAndLearnWord(any()) }
    }

    @Test
    fun `letter typed inside a paused word goes where the user tapped`() {
        pauseOn("teh")
        realInputState.composingRegionStart = 0
        whenever(mockOutputBridge.safeGetCursorPosition(any())).thenReturn(2)
        whenever(mockOutputBridge.safeGetTextAfterCursor(any(), any())).thenReturn("h")
        whenever(mockOutputBridge.safeGetTextBeforeCursor(any(), any())).thenReturn("te")

        handler.handle("x")

        inOrder(mockOutputBridge) {
            verify(mockOutputBridge).clearSpellConfirmationState()
            verify(mockOutputBridge).setSelection(2, 2)
        }
        verify(mockOutputBridge, never()).commitText(" ", 1)
        verify(mockOutputBridge, never()).finishComposingText()
        assertEquals("texh", realInputState.displayBuffer)
    }

    @Test
    fun `letter after an ordinary word continues that word`() {
        realInputState.displayBuffer = "th"
        whenever(mockOutputBridge.safeGetTextAfterCursor(any(), any())).thenReturn("")
        whenever(mockOutputBridge.safeGetTextBeforeCursor(any(), any())).thenReturn("th")

        handler.handle("e")

        verify(mockOutputBridge, never()).commitText(" ", 1)
        assertEquals("the", realInputState.displayBuffer)
    }
}
