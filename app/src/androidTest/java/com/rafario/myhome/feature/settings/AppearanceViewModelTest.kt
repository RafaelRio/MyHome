package com.rafario.myhome.feature.settings

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.onCompletion
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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

    @Test
    fun serializesBothActionsAndOnlyPublishesPreferencesFromReadFlow() = runBlocking {
        withTimeout(5_000) {
            val initial = AppearancePreferences()
            repository.reads.send(Result.success(initial))
            assertPreferences(initial)

            instrumentation.runOnMainSync {
                viewModel.updateThemeMode(ThemeMode.Dark)
                assertTrue(viewModel.isSaving.value)
                viewModel.updateColorSource(ColorSource.Dynamic)
            }
            assertEquals(ThemeMode.Dark, repository.writes.receive())
            assertTrue(repository.writes.tryReceive().isFailure)
            assertPreferences(initial)

            repository.writeResults.send(Result.success(Unit))
            viewModel.isSaving.first { !it }
            assertPreferences(initial)

            val confirmed = initial.copy(themeMode = ThemeMode.Dark)
            repository.reads.send(Result.success(confirmed))
            assertPreferences(confirmed)

            instrumentation.runOnMainSync { viewModel.updateColorSource(ColorSource.Dynamic) }
            assertEquals(ColorSource.Dynamic, repository.writes.receive())
            repository.writeResults.send(Result.failure(IOException("Write failed")))
            viewModel.isSaving.first { !it }
            assertPreferences(confirmed)
        }
    }

    @Test
    fun rejectsWritesWhileLoadingOrAfterReadFailure() = runBlocking {
        withTimeout(5_000) {
            instrumentation.runOnMainSync { viewModel.updateThemeMode(ThemeMode.Dark) }
            val failure = IOException("Read failed")
            repository.reads.send(Result.failure(failure))
            viewModel.appearanceUiState.first { it is AppearanceUiState.Error }
            instrumentation.runOnMainSync { viewModel.updateColorSource(ColorSource.Dynamic) }
            assertFalse(viewModel.isSaving.value)
            assertTrue(repository.writes.tryReceive().isFailure)
        }
    }

    @Test
    fun clearingViewModelCancelsAnInFlightWriteAndReleasesSavingState() = runBlocking {
        withTimeout(5_000) {
            val initial = AppearancePreferences()
            repository.reads.send(Result.success(initial))
            assertPreferences(initial)
            instrumentation.runOnMainSync { viewModel.updateColorSource(ColorSource.Dynamic) }
            assertEquals(ColorSource.Dynamic, repository.writes.receive())

            instrumentation.runOnMainSync { owner.viewModelStore.clear() }

            repository.writeCancelled.await()
            viewModel.isSaving.first { !it }
            assertPreferences(initial)
        }
    }

    @Test
    fun retryWaitsForPreviousCancellationAndCoalescesRepeatedRequestsBeforeSuccess() = runBlocking {
        withTimeout(5_000) {
            assertEquals(1, repository.subscriptions.receive())
            val finishCleanup = CompletableDeferred<Unit>()
            repository.finishReadCleanup = finishCleanup
            try {
                repository.reads.send(Result.failure(IOException("First read failed")))
                viewModel.appearanceUiState.first { it is AppearanceUiState.Error }

                instrumentation.runOnMainSync {
                    viewModel.retryRead()
                    assertSame(AppearanceUiState.Loading, viewModel.appearanceUiState.value)
                    viewModel.retryRead()
                }
                assertTrue(repository.collectionFinished.await() is CancellationException)
                assertTrue(repository.subscriptions.tryReceive().isFailure)
            } finally {
                finishCleanup.complete(Unit)
            }
            assertEquals(2, repository.subscriptions.receive())
            instrumentation.runOnMainSync { viewModel.retryRead() }

            val confirmed = AppearancePreferences(ThemeMode.Dark, ColorSource.Dynamic)
            repository.reads.send(Result.success(confirmed))
            assertPreferences(confirmed)
            instrumentation.runOnMainSync { viewModel.retryRead() }
            assertTrue(repository.subscriptions.tryReceive().isFailure)
        }
    }

    @Test
    fun retryExposesTheNewReadFailure() = runBlocking {
        withTimeout(5_000) {
            assertEquals(1, repository.subscriptions.receive())
            instrumentation.runOnMainSync { viewModel.retryRead() }
            assertTrue(repository.subscriptions.tryReceive().isFailure)

            repository.reads.send(Result.failure(IOException("First read failed")))
            viewModel.appearanceUiState.first { it is AppearanceUiState.Error }
            instrumentation.runOnMainSync {
                viewModel.retryRead()
                assertSame(AppearanceUiState.Loading, viewModel.appearanceUiState.value)
            }

            assertEquals(2, repository.subscriptions.receive())
            val secondFailure = IOException("Retry failed")
            repository.reads.send(Result.failure(secondFailure))
            val state = viewModel.appearanceUiState.first { it is AppearanceUiState.Error }
                as AppearanceUiState.Error
            assertSame(secondFailure, state.cause)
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

        val subscriptions = Channel<Int>(Channel.UNLIMITED)
        var finishReadCleanup: CompletableDeferred<Unit>? = null
        private var subscriptionCount = 0

        override fun observeAppearancePreferences() = reads.receiveAsFlow()
            .onStart {
                subscriptions.send(++subscriptionCount)
                collectionStarted.complete(Unit)
            }
            .onCompletion { cause ->
                if (collectionFinished.complete(cause)) {
                    finishReadCleanup?.let { withContext(NonCancellable) { it.await() } }
                }
            }

        val writes = Channel<Any>(Channel.UNLIMITED)
        val writeResults = Channel<Result<Unit>>(Channel.UNLIMITED)
        val writeCancelled = CompletableDeferred<Unit>()

        override suspend fun updateThemeMode(themeMode: ThemeMode): Result<Unit> =
            completeWrite(themeMode)

        override suspend fun updateColorSource(colorSource: ColorSource): Result<Unit> =
            completeWrite(colorSource)

        private suspend fun completeWrite(value: Any): Result<Unit> {
            writes.send(value)
            return try {
                writeResults.receive()
            } catch (cancelled: CancellationException) {
                writeCancelled.complete(Unit)
                throw cancelled
            }
        }
    }
}
