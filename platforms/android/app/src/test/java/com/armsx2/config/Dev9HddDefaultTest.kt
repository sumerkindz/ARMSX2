package com.armsx2.config

import com.armsx2.runtime.MainActivityRuntime
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/** Covers the Android virtual PS2 HDD default and its one-time upgrade migration. */
class Dev9HddDefaultTest {
    private lateinit var prefs: FakeSharedPreferences

    @Before
    fun freshStore() {
        prefs = FakeSharedPreferences()
        MainActivityRuntime.prefs = prefs
    }

    private fun oldSave(hddEnabled: Boolean = false): String =
        Settings().toJson().put("dev9HddEnable", hddEnabled).toString()

    @Test
    fun aFreshSettingsProfileStartsWithTheVirtualHddEnabled() {
        assertTrue(Settings().network.dev9HddEnable)
        assertTrue(ConfigStore.loadGlobal().network.dev9HddEnable)
    }

    @Test
    fun anExistingGlobalProfileMovesFromTheOldOffDefaultToOn() {
        prefs.edit().putString("config.global", oldSave()).apply()

        val migrated = ConfigStore.loadGlobal()

        assertTrue(migrated.network.dev9HddEnable)
        assertTrue(prefs.getBoolean("config.migrated.dev9HddDefaultOn", false))
        assertTrue(
            org.json.JSONObject(prefs.getString("config.global", null)!!)
                .getBoolean("dev9HddEnable"),
        )
    }

    @Test
    fun anExistingEnabledProfileStaysEnabled() {
        prefs.edit().putString("config.global", oldSave(hddEnabled = true)).apply()

        assertTrue(ConfigStore.loadGlobal().network.dev9HddEnable)
    }

    @Test
    fun aUserCanTurnTheHddOffAfterMigrationAndThatChoiceSticks() {
        prefs.edit().putString("config.global", oldSave()).apply()
        val migrated = ConfigStore.loadGlobal()
        assertTrue(migrated.network.dev9HddEnable)

        ConfigStore.saveGlobal(
            migrated.copy(network = migrated.network.copy(dev9HddEnable = false)),
        )

        assertFalse(ConfigStore.loadGlobal().network.dev9HddEnable)
    }

    @Test
    fun anExplicitPerGameHddOverrideRemainsInForce() {
        prefs.edit()
            .putString("config.global", oldSave())
            .putString("config.game.SLUS-20001", """{"dev9HddEnable":false}""")
            .apply()

        assertTrue(ConfigStore.loadGlobal().network.dev9HddEnable)
        assertFalse(ConfigStore.resolveForGame("SLUS-20001").network.dev9HddEnable)
    }
}
