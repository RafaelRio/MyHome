package com.rafario.myhome.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.rafario.myhome.MainActivity
import org.junit.Assert.assertSame
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AppearanceActivityScopeTest {

    @Test
    fun activityRecreationReusesTheWiredAppearanceViewModel() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            lateinit var original: AppearanceViewModel
            val lookupOnlyFactory = object : ViewModelProvider.Factory {
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    error("MainActivity should have already created ${modelClass.name}")
            }

            scenario.onActivity { activity ->
                original = ViewModelProvider(activity, lookupOnlyFactory)[AppearanceViewModel::class.java]
            }
            scenario.recreate()
            scenario.onActivity { activity ->
                val recreated =
                    ViewModelProvider(activity, lookupOnlyFactory)[AppearanceViewModel::class.java]
                assertSame(original, recreated)
            }
        }
    }
}
