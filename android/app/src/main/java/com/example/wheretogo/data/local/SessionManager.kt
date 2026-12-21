package com.example.wheretogo.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.wheretogo.data.remote.dto.LoginResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.security.GeneralSecurityException

/** Хранилище состояния входа используется при восстановлении сессии. */
private val Context.dataStore by preferencesDataStore(name = "user_session")

object SessionManager {

    private val IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
    private val USER_LOGIN = stringPreferencesKey("user_login")
    private val USER_ID = longPreferencesKey("user_id")

    private val USER_TOKEN = stringPreferencesKey("user_token")

    private val REFRESH_TOKEN =
        stringPreferencesKey("refresh_token")

    private val SESSION_ID =
        stringPreferencesKey("session_id")

    class Tokens(
        val sessionId: String,
        val access: String,
        val refresh: String
    )

    suspend fun readTokens(context: Context): Tokens? =
        withContext(Dispatchers.IO) {

            val data = context.dataStore.data.first()

            val sessionId = data[SESSION_ID]
                ?: return@withContext null

            val access = data[USER_TOKEN]
                ?: return@withContext null

            val refresh = data[REFRESH_TOKEN]
                ?: return@withContext null

            try {
                Tokens(
                    sessionId,
                    TokenCipher.decrypt(access),
                    TokenCipher.decrypt(refresh)
                )
            } catch (e: GeneralSecurityException) {
                null
            } catch (e: IllegalArgumentException) {
                null
            }
        }
    fun isLoggedIn(context: Context): Flow<Boolean> =
        context.dataStore.data.map {
            it[IS_LOGGED_IN] == true &&
                    !it[USER_TOKEN].isNullOrBlank() &&
                    !it[REFRESH_TOKEN].isNullOrBlank() &&
                    !it[SESSION_ID].isNullOrBlank()
        }

    fun getUserLogin(context: Context): Flow<String?> =
        context.dataStore.data.map { it[USER_LOGIN] }

    fun getUserId(context: Context): Flow<Long?> =
        context.dataStore.data.map { it[USER_ID] }

    suspend fun saveSession(
        context: Context,
        result: LoginResponse
    ) = withContext(Dispatchers.IO) {

        val access = TokenCipher.encrypt(result.token)
        val refresh = TokenCipher.encrypt(result.refreshToken)

        context.dataStore.edit {
            it[IS_LOGGED_IN] = true
            it[USER_ID] = result.idUser
            it[USER_LOGIN] = result.login
            it[USER_TOKEN] = access
            it[REFRESH_TOKEN] = refresh
            it[SESSION_ID] = java.util.UUID.randomUUID().toString()
        }

        Unit
    }

    suspend fun clearSession(
        context: Context,
        expectedSessionId: String? = null
    ) {
        context.dataStore.edit {

            if (expectedSessionId == null ||
                it[SESSION_ID] == expectedSessionId
            ) {
                it[IS_LOGGED_IN] = false
                it.remove(USER_LOGIN)
                it.remove(USER_ID)
                it.remove(USER_TOKEN)
                it.remove(REFRESH_TOKEN)
                it.remove(SESSION_ID)
            }
        }
    }

    // Обновление логина без изменения токена и ID пользователя
    suspend fun updateLogin(
        context: Context,
        login: String
    ) {
        context.dataStore.edit {
            it[USER_LOGIN] = login
        }
    }
    suspend fun updateTokens(
        context: Context,
        sessionId: String,
        result: LoginResponse
    ): Boolean = withContext(Dispatchers.IO) {

        val access = TokenCipher.encrypt(result.token)
        val refresh = TokenCipher.encrypt(result.refreshToken)

        var updated = false

        context.dataStore.edit {

            if (it[SESSION_ID] == sessionId &&
                it[USER_ID] == result.idUser
            ) {
                it[USER_TOKEN] = access
                it[REFRESH_TOKEN] = refresh
                updated = true
            }
        }

        updated
    }
}
