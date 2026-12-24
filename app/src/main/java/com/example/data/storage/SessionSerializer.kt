package com.example.data.storage

import com.example.data.model.AppSettings
import com.example.data.model.GameConfig
import com.example.data.model.GameSession
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

object SessionSerializer {
    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val sessionAdapter = moshi.adapter(GameSession::class.java)
    private val settingsAdapter = moshi.adapter(AppSettings::class.java)
    private val configAdapter = moshi.adapter(GameConfig::class.java)

    private fun migrateLegacyEnums(json: String): String {
        return json
            .replace("\"SERBIAN\"", "\"SERBIAN_LATIN\"")
            .replace("\"DOUBLE_AGENT\"", "\"CLASSIC_IMPOSTER\"")
            .replace("\"QUESTION_MODE\"", "\"CLASSIC_IMPOSTER\"")
            .replace("\"EVERYDAY_LIFE\"", "\"HOME_EVERYDAY\"")
            .replace("\"COUNTRIES_CITIES\"", "\"CITIES_PLACES\"")
            .replace("\"OBJECTS\"", "\"HOME_EVERYDAY\"")
            .replace("\"CLUE_ROUND\"", "\"GUIDED_QUESTION\"")
            .replace("\"QUESTION_ROUND_1\"", "\"GUIDED_QUESTION\"")
            .replace("\"QUESTION_ROUND_2\"", "\"GUIDED_QUESTION\"")
            .replace("\"DISCUSSION\"", "\"GUIDED_QUESTION\"")
            .replace("\"GUIDED_QUESTION_PASS\"", "\"GUIDED_QUESTION\"")
            .replace("\"TIE_DISCUSSION\"", "\"READY_TO_VOTE\"")
    }

    fun encodeSession(session: GameSession): String = sessionAdapter.toJson(session)
    fun decodeSession(json: String): GameSession? = runCatching {
        sessionAdapter.fromJson(migrateLegacyEnums(json))
    }.getOrNull()

    fun encodeSettings(settings: AppSettings): String = settingsAdapter.toJson(settings)
    fun decodeSettings(json: String): AppSettings? = runCatching {
        settingsAdapter.fromJson(migrateLegacyEnums(json))
    }.getOrNull()

    fun encodeConfig(config: GameConfig): String = configAdapter.toJson(config)
    fun decodeConfig(json: String): GameConfig? = runCatching {
        configAdapter.fromJson(migrateLegacyEnums(json))
    }.getOrNull()
}
