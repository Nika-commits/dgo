package dgo.exercise

import dgo.exercise.state.PreviewStatus
import dgo.exercise.utils.TimeBudget
import dgo.exercise.viewmodels.MainViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MainViewModelTest {

    private val clipA = catalogue.first { it.id == "A" }
    private val clipB = catalogue.first { it.id == "B" }

    @Test
    fun `late response from earlier slow request does not overwrite newer selection`() {
        val gate = ManualGate()
        val viewModel = MainViewModel(gate)

        // 1. Tap A with Slow next
        viewModel.setSlow(true)
        viewModel.select(clipA)
        assertEquals(PreviewStatus.Checking(clipA), viewModel.uiState.value.status)

        // 2. Tap B before A completes
        viewModel.select(clipB)
        assertEquals(PreviewStatus.Checking(clipB), viewModel.uiState.value.status)

        // 3. B finishes first -> Ready(B)
        gate.pending[1].finish()
        assertEquals(PreviewStatus.Ready(clipB), viewModel.uiState.value.status)

        // 4. Slow A finishes late -> ignored, B remains active
        gate.pending[0].finish()
        assertEquals(PreviewStatus.Ready(clipB), viewModel.uiState.value.status)
    }

    @Test
    fun `late failure from earlier request does not overwrite newer selection`() {
        val gate = ManualGate()
        val viewModel = MainViewModel(gate)

        viewModel.setFail(true)
        viewModel.select(clipA)
        viewModel.select(clipB)

        gate.pending[1].finish()
        assertEquals(PreviewStatus.Ready(clipB), viewModel.uiState.value.status)

        // Earlier failing request completes late -> ignored
        gate.pending[0].finish()
        assertEquals(PreviewStatus.Ready(clipB), viewModel.uiState.value.status)
    }

    @Test
    fun `failed request enters Failed state and retry succeeds`() {
        val gate = ManualGate()
        val viewModel = MainViewModel(gate)

        viewModel.setFail(true)
        viewModel.select(clipA)
        gate.pending[0].finish()
        assertEquals(PreviewStatus.Failed(clipA), viewModel.uiState.value.status)

        // Retry (failNext was automatically cleared after the previous tap)
        viewModel.select(clipA)
        assertEquals(PreviewStatus.Checking(clipA), viewModel.uiState.value.status)

        gate.pending[1].finish()
        assertEquals(PreviewStatus.Ready(clipA), viewModel.uiState.value.status)
    }

    @Test
    fun `slowNext and failNext flags reset after a single selection`() {
        val gate = ManualGate()
        val viewModel = MainViewModel(gate)

        viewModel.setSlow(true)
        viewModel.setFail(true)
        assertTrue(viewModel.uiState.value.slowNext)
        assertTrue(viewModel.uiState.value.failNext)

        viewModel.select(clipA)

        assertFalse(viewModel.uiState.value.slowNext)
        assertFalse(viewModel.uiState.value.failNext)
    }

    @Test
    fun `changing time budget updates budget and recommendations`() {
        val gate = ManualGate()
        val viewModel = MainViewModel(gate)

        assertEquals(TimeBudget.TWELVE, viewModel.uiState.value.budget)

        viewModel.setBudget(TimeBudget.FOUR)

        assertEquals(TimeBudget.FOUR, viewModel.uiState.value.budget)
        assertEquals(
            picks(catalogue, TimeBudget.FOUR.duration),
            viewModel.uiState.value.recommendations
        )
    }
}