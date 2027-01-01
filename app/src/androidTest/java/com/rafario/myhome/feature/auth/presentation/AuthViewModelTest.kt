package com.rafario.myhome.feature.auth.presentation

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.rafario.myhome.MainActivity
import com.rafario.myhome.feature.auth.domain.AuthProfile
import com.rafario.myhome.feature.auth.domain.AuthRepository
import com.rafario.myhome.feature.auth.domain.AuthSession
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.onCompletion
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.receiveAsFlow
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
class AuthViewModelTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val repository = ControlledAuthRepository()
    private val owner = object : ViewModelStoreOwner {
        override val viewModelStore = ViewModelStore()
    }
    private lateinit var viewModel: AuthViewModel

    @Before
    fun createViewModel() {
        instrumentation.runOnMainSync {
            val factory = viewModelFactory { initializer { AuthViewModel(repository) } }
            viewModel = ViewModelProvider(owner, factory)[AuthViewModel::class.java]
        }
    }

    @After
    fun clearViewModel() {
        instrumentation.runOnMainSync { owner.viewModelStore.clear() }
    }

    @Test
    fun sessionIsLoadingUntilTheFirstEmission() = runBlocking {
        withTimeout(5_000) { repository.started.await() }

        assertSame(AuthSession.Loading, viewModel.session.value)
    }

    @Test
    fun firstObservationCanResolveToSignedOut() = runBlocking {
        repository.sessions.send(AuthSession.SignedOut)

        assertSession(AuthSession.SignedOut)
    }

    @Test
    fun firstObservationCanRestoreSignedInAndSubsequentChangesArePublished() = runBlocking {
        val restored = AuthSession.SignedIn(AuthProfile("first", null, null, null))
        val changed = AuthSession.SignedIn(AuthProfile("second", "Alex", null, null))

        repository.sessions.send(restored)
        assertSession(restored)
        repository.sessions.send(AuthSession.SignedOut)
        assertSession(AuthSession.SignedOut)
        repository.sessions.send(changed)
        assertSession(changed)
    }

    @Test
    fun clearingTheViewModelStoreCancelsTheRepositoryCollection() = runBlocking {
        withTimeout(5_000) { repository.started.await() }
        clearViewModel()

        assertTrue(withTimeout(5_000) { repository.completed.await() } is CancellationException)
    }

    @Test
    fun activityDefaultFactoryResolvesAuthViewModelAndKeepsItAfterRecreation() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            lateinit var initial: AuthViewModel
            scenario.onActivity { activity ->
                initial = ViewModelProvider(activity)[AuthViewModel::class.java]
            }
            scenario.recreate()
            scenario.onActivity { activity ->
                assertSame(initial, ViewModelProvider(activity)[AuthViewModel::class.java])
            }
        }
    }

    private suspend fun assertSession(expected: AuthSession) {
        assertEquals(expected, withTimeout(5_000) { viewModel.session.first { it == expected } })
    }

    private class ControlledAuthRepository : AuthRepository {
        val sessions = Channel<AuthSession>(Channel.UNLIMITED)
        val started = CompletableDeferred<Unit>()
        val completed = CompletableDeferred<Throwable?>()

        override fun observeSession() = sessions.receiveAsFlow()
            .onStart { started.complete(Unit) }
            .onCompletion { completed.complete(it) }

        override suspend fun signIn(googleIdToken: String) = error("Unexpected sign-in")
        override suspend fun signOut() = error("Unexpected sign-out")
    }
}
