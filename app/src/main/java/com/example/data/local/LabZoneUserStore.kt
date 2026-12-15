package com.example.data.local

import android.content.Context
import org.json.JSONObject

val LABZONE_CLASS_LEVELS = listOf(
  "S1",
  "S2",
  "S3",
  "S4",
  "University",
  "Medical Student",
  "Other"
)

data class LabZoneUser(
  val fullName: String,
  val schoolName: String = "",
  val classLevel: String,
  val phoneNumber: String = "",
  val createdAtMs: Long = System.currentTimeMillis()
)

object LabZoneUserStore {
  private const val PREFS_NAME = "labzone_prefs"
  const val KEY_LABZONE_USER = "labzone_user"
  const val VALIDATION_ERROR_MESSAGE = "Please enter your name and select your class to continue."

  fun validateProfileInput(fullName: String, classLevel: String): String? {
    val cleanName = fullName.trim()
    val cleanClass = classLevel.trim()
    if (cleanName.isEmpty() || cleanClass.isEmpty() || cleanClass !in LABZONE_CLASS_LEVELS) {
      return VALIDATION_ERROR_MESSAGE
    }
    return null
  }

  fun toJsonString(user: LabZoneUser): String {
    return JSONObject().apply {
      put("fullName", user.fullName.trim())
      put("schoolName", user.schoolName.trim())
      put("classLevel", user.classLevel.trim())
      put("phoneNumber", user.phoneNumber.trim())
      put("createdAtMs", user.createdAtMs)
    }.toString()
  }

  fun fromJsonString(raw: String?): LabZoneUser? {
    if (raw.isNullOrBlank()) return null
    return try {
      val obj = JSONObject(raw)
      val fullName = obj.optString("fullName", "").trim()
      val classLevel = obj.optString("classLevel", "").trim()
      if (fullName.isEmpty() || classLevel.isEmpty()) return null
      LabZoneUser(
        fullName = fullName,
        schoolName = obj.optString("schoolName", "").trim(),
        classLevel = classLevel,
        phoneNumber = obj.optString("phoneNumber", "").trim(),
        createdAtMs = obj.optLong("createdAtMs", System.currentTimeMillis())
      )
    } catch (_: Exception) {
      null
    }
  }

  fun loadUser(context: Context): LabZoneUser? {
    return try {
      val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
      fromJsonString(prefs.getString(KEY_LABZONE_USER, null))
    } catch (_: Exception) {
      null
    }
  }

  fun saveUser(context: Context, user: LabZoneUser): LabZoneUser {
    val normalized = user.copy(
      fullName = user.fullName.trim().take(120),
      schoolName = user.schoolName.trim().take(160),
      classLevel = user.classLevel.trim(),
      phoneNumber = user.phoneNumber.trim().take(40)
    )
    val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    prefs.edit().putString(KEY_LABZONE_USER, toJsonString(normalized)).commit()
    return normalized
  }

  fun clearUser(context: Context) {
    val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    prefs.edit().remove(KEY_LABZONE_USER).commit()
  }
}
