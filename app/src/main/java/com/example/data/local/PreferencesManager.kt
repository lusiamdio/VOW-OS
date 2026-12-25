package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.CorporatePlan
import com.example.model.NotificationSettings
import com.example.model.ThemeMode
import com.example.model.UserProfileData
import com.example.model.UserRole
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.vowDataStore: DataStore<Preferences> by preferencesDataStore(name = "vow_os_prefs")

data class AppPreferences(
    val themeMode: ThemeMode = ThemeMode.PERSONAL_LIGHT,
    val userRole: UserRole = UserRole.NONE,
    val onboardingCompleted: Boolean = false,
    val userProfile: UserProfileData = UserProfileData(),
    val corporatePlan: CorporatePlan = CorporatePlan.PROFESSIONAL,
    val notificationSettings: NotificationSettings = NotificationSettings(),
    val focusModeEnabled: Boolean = false,
    val waterCups: Int = 5,
    val notificationBannerDismissed: Boolean = false
)

class PreferencesManager(private val context: Context) {
    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val USER_ROLE = stringPreferencesKey("user_role")
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
        val USER_NAME = stringPreferencesKey("user_name")
        val USER_AGE = intPreferencesKey("user_age")
        val USER_PHOTO = stringPreferencesKey("user_photo")
        val CORP_PLAN = stringPreferencesKey("corp_plan")
        val NOTIF_DAILY = booleanPreferencesKey("notif_daily")
        val NOTIF_MOTIVATION = booleanPreferencesKey("notif_motivation")
        val NOTIF_ACTIVITY = booleanPreferencesKey("notif_activity")
        val FOCUS_MODE = booleanPreferencesKey("focus_mode")
        val WATER_CUPS = intPreferencesKey("water_cups")
        val NOTIF_BANNER_DISMISSED = booleanPreferencesKey("notif_banner_dismissed")
    }

    val preferencesFlow: Flow<AppPreferences> = context.vowDataStore.data.map { prefs ->
        AppPreferences(
            themeMode = runCatching {
                ThemeMode.valueOf(prefs[Keys.THEME_MODE] ?: ThemeMode.PERSONAL_LIGHT.name)
            }.getOrDefault(ThemeMode.PERSONAL_LIGHT),
            userRole = runCatching {
                UserRole.valueOf(prefs[Keys.USER_ROLE] ?: UserRole.NONE.name)
            }.getOrDefault(UserRole.NONE),
            onboardingCompleted = prefs[Keys.ONBOARDING_DONE] ?: false,
            userProfile = UserProfileData(
                name = prefs[Keys.USER_NAME] ?: "Alex Rivera",
                age = prefs[Keys.USER_AGE] ?: 32,
                photoUri = prefs[Keys.USER_PHOTO]
            ),
            corporatePlan = runCatching {
                CorporatePlan.valueOf(prefs[Keys.CORP_PLAN] ?: CorporatePlan.PROFESSIONAL.name)
            }.getOrDefault(CorporatePlan.PROFESSIONAL),
            notificationSettings = NotificationSettings(
                dailyReminder = prefs[Keys.NOTIF_DAILY] ?: true,
                motivation = prefs[Keys.NOTIF_MOTIVATION] ?: true,
                activity = prefs[Keys.NOTIF_ACTIVITY] ?: true
            ),
            focusModeEnabled = prefs[Keys.FOCUS_MODE] ?: false,
            waterCups = prefs[Keys.WATER_CUPS] ?: 5,
            notificationBannerDismissed = prefs[Keys.NOTIF_BANNER_DISMISSED] ?: false
        )
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.vowDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setUserRole(role: UserRole) {
        context.vowDataStore.edit {
            it[Keys.USER_ROLE] = role.name
            if (role == UserRole.CORPORATE) {
                it[Keys.THEME_MODE] = ThemeMode.CORPORATE.name
            } else if (role == UserRole.PERSONAL && it[Keys.THEME_MODE] == ThemeMode.CORPORATE.name) {
                it[Keys.THEME_MODE] = ThemeMode.PERSONAL_LIGHT.name
            }
        }
    }

    suspend fun setOnboardingCompleted(done: Boolean) {
        context.vowDataStore.edit { it[Keys.ONBOARDING_DONE] = done }
    }

    suspend fun updateProfile(profile: UserProfileData) {
        context.vowDataStore.edit {
            it[Keys.USER_NAME] = profile.name
            it[Keys.USER_AGE] = profile.age
            if (profile.photoUri != null) {
                it[Keys.USER_PHOTO] = profile.photoUri
            }
        }
    }

    suspend fun setCorporatePlan(plan: CorporatePlan) {
        context.vowDataStore.edit { it[Keys.CORP_PLAN] = plan.name }
    }

    suspend fun updateNotificationSettings(settings: NotificationSettings) {
        context.vowDataStore.edit {
            it[Keys.NOTIF_DAILY] = settings.dailyReminder
            it[Keys.NOTIF_MOTIVATION] = settings.motivation
            it[Keys.NOTIF_ACTIVITY] = settings.activity
        }
    }

    suspend fun setFocusMode(enabled: Boolean) {
        context.vowDataStore.edit { it[Keys.FOCUS_MODE] = enabled }
    }

    suspend fun incrementWater() {
        context.vowDataStore.edit {
            val current = it[Keys.WATER_CUPS] ?: 5
            it[Keys.WATER_CUPS] = (current + 1).coerceAtMost(20)
        }
    }

    suspend fun dismissNotificationBanner() {
        context.vowDataStore.edit { it[Keys.NOTIF_BANNER_DISMISSED] = true }
    }

    suspend fun logout() {
        context.vowDataStore.edit {
            it[Keys.USER_ROLE] = UserRole.NONE.name
            it[Keys.ONBOARDING_DONE] = false
            it[Keys.THEME_MODE] = ThemeMode.PERSONAL_LIGHT.name
            it[Keys.FOCUS_MODE] = false
        }
    }
}
