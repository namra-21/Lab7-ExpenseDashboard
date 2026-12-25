package com.example.expensedashboard.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.expensedashboard.CURRENCY_KHR
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

enum class ThemeMode { SYSTEM, LIGHT, DARK }

/** Everything the Settings screen saves. */
data class AppSettings(
    val defaultCurrency: String = CURRENCY_KHR,
    val theme: ThemeMode = ThemeMode.SYSTEM,
    val monthlyBudgetUsd: Double = DEFAULT_BUDGET_USD,
    val lastExportMillis: Long? = null
)

const val DEFAULT_BUDGET_USD = 100.0

/** One DataStore file for the whole app, "settings.preferences_pb". */
private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

/**
 * Saves the settings with DataStore, so they are still there after the app restarts.
 */
class SettingsRepository(context: Context) {

    private val dataStore = context.applicationContext.settingsDataStore

    private object Keys {
        val CURRENCY = stringPreferencesKey("default_currency")
        val THEME = stringPreferencesKey("theme")
        val BUDGET_USD = doublePreferencesKey("monthly_budget_usd")
        val LAST_EXPORT = longPreferencesKey("last_export_millis")
    }

    val settings: Flow<AppSettings> = dataStore.data.map { prefs ->
        AppSettings(
            defaultCurrency = prefs[Keys.CURRENCY] ?: CURRENCY_KHR,
            theme = prefs[Keys.THEME]
                ?.let { saved -> ThemeMode.entries.firstOrNull { it.name == saved } }
                ?: ThemeMode.SYSTEM,
            monthlyBudgetUsd = prefs[Keys.BUDGET_USD] ?: DEFAULT_BUDGET_USD,
            lastExportMillis = prefs[Keys.LAST_EXPORT]
        )
    }

    suspend fun setDefaultCurrency(currency: String) {
        dataStore.edit { it[Keys.CURRENCY] = currency }
    }

    suspend fun setTheme(theme: ThemeMode) {
        dataStore.edit { it[Keys.THEME] = theme.name }
    }

    suspend fun setMonthlyBudgetUsd(budgetUsd: Double) {
        dataStore.edit { it[Keys.BUDGET_USD] = budgetUsd }
    }

    suspend fun setLastExport(millis: Long) {
        dataStore.edit { it[Keys.LAST_EXPORT] = millis }
    }
}
