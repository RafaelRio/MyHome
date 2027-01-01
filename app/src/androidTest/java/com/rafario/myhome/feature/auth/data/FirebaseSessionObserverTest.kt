package com.rafario.myhome.feature.auth.data

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.google.android.gms.tasks.Tasks
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.auth.FirebaseAuth
import com.rafario.myhome.feature.auth.domain.AuthProfile
import com.rafario.myhome.feature.auth.domain.AuthSession
import java.util.UUID
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class FirebaseSessionObserverTest {
    private lateinit var app: FirebaseApp
    private lateinit var auth: FirebaseAuth
    private lateinit var observer: FirebaseSessionObserver

    @Before
    fun createIsolatedFirebaseApp() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val instanceId = UUID.randomUUID().toString()
        val options = FirebaseOptions.Builder()
            .setApplicationId("1:123456789:android:0123456789abcdef")
            // Firebase Auth keys its emulator callbacks by API key within the process.
            .setApiKey("fake-api-key-$instanceId")
            .setProjectId("demo-myhome-auth")
            .build()

        app = FirebaseApp.initializeApp(context, options, "observer-$instanceId")
        auth = FirebaseAuth.getInstance(app)
        auth.useEmulator("127.0.0.1", 9099)
        observer = FirebaseSessionObserver(auth)
    }

    @After
    fun deleteIsolatedFirebaseApp() {
        try {
            if (::auth.isInitialized) auth.signOut()
        } finally {
            if (::app.isInitialized) app.delete()
        }
    }

    @Test
    fun firstObservationResolvesAnEmptySession() = runBlocking {
        assertEquals(AuthSession.SignedOut, withTimeout(5_000) {
            observer.observeSession().first()
        })
    }

    @Test
    fun sessionChangesPreserveIncompleteProfileAndAllowRecollectionAfterCancellation() = runBlocking {
        val arguments = InstrumentationRegistry.getArguments()
        assumeTrue(arguments.getString("myhomeAuthEmulator") == "true")

        val sessions = Channel<AuthSession>(Channel.UNLIMITED)
        val collector = launch {
            observer.observeSession().collect { sessions.send(it) }
        }

        try {
            assertEquals(AuthSession.SignedOut, withTimeout(5_000) { sessions.receive() })
            val user = withContext(Dispatchers.IO) {
                checkNotNull(Tasks.await(auth.signInAnonymously(), 10, TimeUnit.SECONDS).user)
            }

            val expected = AuthSession.SignedIn(AuthProfile(user.uid, null, null, null))
            assertEquals(expected, withTimeout(5_000) { sessions.receive() })

            collector.cancelAndJoin()
            assertEquals(expected, withTimeout(5_000) { observer.observeSession().first() })

            val signedOutCollector = launch {
                observer.observeSession().collect { sessions.send(it) }
            }
            try {
                assertEquals(expected, withTimeout(5_000) { sessions.receive() })
                auth.signOut()
                assertEquals(AuthSession.SignedOut, withTimeout(5_000) { sessions.receive() })
            } finally {
                signedOutCollector.cancelAndJoin()
            }
        } finally {
            collector.cancelAndJoin()
            sessions.close()
        }
    }
}
