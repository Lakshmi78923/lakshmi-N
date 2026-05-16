package com.shilpakala.admin

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.shilpakala.data.Sculpture

object AdminPrefs {

    private const val PREF_NAME        = "shilpakala_admin"
    private const val KEY_SCULPTURES   = "all_sculptures"
    private const val KEY_INITIALIZED  = "is_initialized"

    private const val ADMIN_USERNAME   = "admin"
    private const val ADMIN_PASSWORD   = "shilpakala@2024"

    private val gson = Gson()

    // ── Auth ──────────────────────────────────────────────────────────────
    fun verifyCredentials(username: String, password: String): Boolean =
        username.trim().lowercase() == ADMIN_USERNAME && password == ADMIN_PASSWORD

    // ── Initialization guard ──────────────────────────────────────────────
    fun isInitialized(context: Context): Boolean {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_INITIALIZED, false)
    }

    // ── CRUD ──────────────────────────────────────────────────────────────
    fun getAllSculptures(context: Context): MutableList<Sculpture> {
        val json = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .getString(KEY_SCULPTURES, null) ?: return mutableListOf()
        return try {
            val type = object : TypeToken<MutableList<Sculpture>>() {}.type
            gson.fromJson(json, type) ?: mutableListOf()
        } catch (e: Exception) {
            mutableListOf()
        }
    }

    fun saveAllSculptures(context: Context, sculptures: List<Sculpture>) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE).edit()
            .putString(KEY_SCULPTURES, gson.toJson(sculptures))
            .putBoolean(KEY_INITIALIZED, true)
            .apply()
    }
}
