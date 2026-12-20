package com.example.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AppLanguage
import com.example.data.model.DisplayCurrency
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "my_doctor_prefs")

class AppPreferences(private val context: Context) {
    private object Keys {
        val LANGUAGE = stringPreferencesKey("language_code")
        val CURRENCY = stringPreferencesKey("display_currency")
        val LOGGED_IN_USER_ID = stringPreferencesKey("logged_in_user_id")
    }

    val languageFlow: Flow<AppLanguage> = context.dataStore.data.map { prefs ->
        AppLanguage.fromCode(prefs[Keys.LANGUAGE] ?: "en")
    }

    val currencyFlow: Flow<DisplayCurrency> = context.dataStore.data.map { prefs ->
        DisplayCurrency.fromCode(prefs[Keys.CURRENCY] ?: "USD")
    }

    val loggedInUserIdFlow: Flow<String?> = context.dataStore.data.map { prefs ->
        prefs[Keys.LOGGED_IN_USER_ID]?.takeIf { it.isNotBlank() }
    }

    suspend fun setLanguage(lang: AppLanguage) {
        context.dataStore.edit { it[Keys.LANGUAGE] = lang.code }
    }

    suspend fun setCurrency(currency: DisplayCurrency) {
        context.dataStore.edit { it[Keys.CURRENCY] = currency.code }
    }

    suspend fun setLoggedInUserId(userId: String?) {
        context.dataStore.edit {
            if (userId.isNullOrBlank()) {
                it.remove(Keys.LOGGED_IN_USER_ID)
            } else {
                it[Keys.LOGGED_IN_USER_ID] = userId
            }
        }
    }
}
