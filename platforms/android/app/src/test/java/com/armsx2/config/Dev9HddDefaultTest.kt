package com.armsx2.config

import com.armsx2.runtime.MainActivityRuntime
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/** Covers the Android virtual PS2 HDD opt-in default and saved user choices. */
class Dev9HddDefaultTest {
    private lateinit var prefs: FakeSharedPreferences

    @Before
    fun freshStore() {
        prefs = FakeSharedPreferences()
        MainActivityRuntime.prefs = prefs
    }

    private fun savedSettings(hddEnabled: Boolean): String =
        Settings().toJson().put("dev9HddEnable", hddEnabled).toString()

    @Test
    fun aFreshSettingsProfileStartsWithTheVirtualHddDisabled() {
        assertFalse(Settings().network.dev9HddEnable)
        assertFalse(ConfigStore.loadGlobal().network.dev9HddEnable)
    }

    @Test
    fun anExistingDisabledProfileStaysDisabled() {
        prefs.edit().putString("config.global", savedSettings(hddEnabled = false)).apply()

        assertFalse(ConfigStore.loadGlobal().network.dev9HddEnable)
    }

    @Test
    fun anExistingExplicitlyEnabledProfileStaysEnabled() {
        prefs.edit().putString("config.global", savedSettings(hddEnabled = true)).apply()

        assertTrue(ConfigStore.loadGlobal().network.dev9HddEnable)
    }

    @Test
    fun aUserCanEnableTheHddAndThatChoicePersists() {
        val defaults = ConfigStore.loadGlobal()
        assertFalse(defaults.network.dev9HddEnable)

        ConfigStore.saveGlobal(
            defaults.copy(network = defaults.network.copy(dev9HddEnable = true)),
        )

        assertTrue(ConfigStore.loadGlobal().network.dev9HddEnable)
    }

    @Test
    fun anExplicitPerGameHddOverrideRemainsInForce() {
        prefs.edit()
            .putString("config.global", savedSettings(hddEnabled = false))
            .putString("config.game.SLUS-20001", """{"dev9HddEnable":true}""")
            .apply()

        assertFalse(ConfigStore.loadGlobal().network.dev9HddEnable)
        assertTrue(ConfigStore.resolveForGame("SLUS-20001").network.dev9HddEnable)
    }
}
