package com.rafario.myhome.feature.settings

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.onCompletion
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AppearanceViewModelTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val repository = ControlledAppearanceRepository()
    private val owner = object : ViewModelStoreOwner {
        override val viewModelStore = ViewModelStore()
    }
    private lateinit var viewModel: AppearanceViewModel

    @Before
    fun createViewModel() {
        instrumentation.runOnMainSync {
            val factory = AppearanceViewModelFactory(repository)
            viewModel = ViewModelProvider(owner, factory)[AppearanceViewModel::class.java]
        }
    }

    @After
    fun clearViewModel() {
        instrumentation.runOnMainSync { owner.viewModelStore.clear() }
    }

    @Test
    fun stateStartsLoadingBeforeFirstRead() = runBlocking {
        withTimeout(5_000) {
            repository.collectionStarted.await()
            assertSame(AppearanceUiState.Loading, viewModel.appearanceUiState.value)
        }
    }

    @Test
    fun successfulReadExposesThePreferences() = runBlocking {
        val preferences = AppearancePreferences(ThemeMode.Light, ColorSource.Dynamic)

        repository.reads.send(Result.success(preferences))

        assertPreferences(preferences)
    }

    @Test
    fun newReadUpdatesTheExposedPreferences() = runBlocking {
        val initial = AppearancePreferences(ThemeMode.Dark, ColorSource.Own)
        val changed = initial.copy(colorSource = ColorSource.Dynamic)
        repository.reads.send(Result.success(initial))
        assertPreferences(initial)

        repository.reads.send(Result.success(changed))

        assertPreferences(changed)
    }

    @Test
    fun failedReadPreservesTheOriginalCause() = runBlocking {
        val failure = IOException("Read failed")

        repository.reads.send(Result.failure(failure))

        val state = withTimeout(5_000) {
            viewModel.appearanceUiState.first { it is AppearanceUiState.Error }
        } as AppearanceUiState.Error
        assertSame(failure, state.cause)
    }

    @Test
    fun clearingTheViewModelCancelsTheReadWithoutReportingAnError() = runBlocking {
        withTimeout(5_000) {
            repository.collectionStarted.await()

            instrumentation.runOnMainSync { owner.viewModelStore.clear() }

            assertTrue(repository.collectionFinished.await() is CancellationException)
            assertSame(AppearanceUiState.Loading, viewModel.appearanceUiState.value)
        }
    }

    private suspend fun assertPreferences(expected: AppearancePreferences) {
        val state = AppearanceUiState.Success(expected)
        val observed = withTimeout(5_000) {
            viewModel.appearanceUiState.first { it == state }
        }
        assertEquals(state, observed)
    }

    private class ControlledAppearanceRepository : AppearancePreferencesRepository {
        val reads = Channel<Result<AppearancePreferences>>(Channel.UNLIMITED)
        val collectionStarted = CompletableDeferred<Unit>()
        val collectionFinished = CompletableDeferred<Throwable?>()

        override fun observeAppearancePreferences() = reads.receiveAsFlow()
            .onStart { collectionStarted.complete(Unit) }
            .onCompletion { cause -> collectionFinished.complete(cause) }

        override suspend fun updateThemeMode(themeMode: ThemeMode): Result<Unit> =
            error("Read-state tests do not write preferences")

        override suspend fun updateColorSource(colorSource: ColorSource): Result<Unit> =
            error("Read-state tests do not write preferences")
    }
}
