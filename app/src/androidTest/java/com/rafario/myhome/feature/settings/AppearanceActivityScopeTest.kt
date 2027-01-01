package com.rafario.myhome.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.rafario.myhome.MainActivity
import com.rafario.myhome.feature.settings.presentation.AppearanceViewModel
import com.rafario.myhome.navigation.MyHomeNavigationViewModel
import org.junit.Assert.assertSame
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AppearanceActivityScopeTest {

    @Test
    fun activityRecreationReusesTheAppearanceAndNavigationViewModels() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            lateinit var originalAppearance: AppearanceViewModel
            lateinit var originalNavigation: MyHomeNavigationViewModel
            val lookupOnlyFactory = object : ViewModelProvider.Factory {
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    error("MainActivity should have already created ${modelClass.name}")
            }

            scenario.onActivity { activity ->
                val provider = ViewModelProvider(activity, lookupOnlyFactory)
                originalAppearance = provider[AppearanceViewModel::class.java]
                originalNavigation = provider[MyHomeNavigationViewModel::class.java]
            }
            scenario.recreate()
            scenario.onActivity { activity ->
                val provider = ViewModelProvider(activity, lookupOnlyFactory)
                assertSame(originalAppearance, provider[AppearanceViewModel::class.java])
                assertSame(originalNavigation, provider[MyHomeNavigationViewModel::class.java])
            }
        }
    }
}
