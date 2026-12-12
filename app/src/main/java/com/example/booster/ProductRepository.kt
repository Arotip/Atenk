package com.example.booster

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.example.ReminderReceiver
import java.util.Calendar
import java.util.Locale
import org.json.JSONArray
import org.json.JSONObject

interface ProductStore {
  fun loadProducts(): List<Product>

  fun saveProducts(products: List<Product>)

  fun loadReminderTime(): String?

  fun saveReminderTime(timeLabel: String?)

  fun scheduleReminderAlarm(hour: Int, minute: Int): String
}

class SharedPrefsProductStore(private val context: Context) : ProductStore {
  private val prefs by lazy { context.getSharedPreferences("arotip_data", Context.MODE_PRIVATE) }

  override fun loadProducts(): List<Product> {
    val raw = prefs.getString(KEY_PRODUCTS, "[]") ?: "[]"
    return try {
      val arr = JSONArray(raw)
      buildList {
        for (i in 0 until arr.length()) {
          val obj = arr.getJSONObject(i)
          add(
            Product(
              id = obj.getLong("id"),
              name = obj.getString("name"),
              price = obj.getInt("price"),
              link = obj.optString("link"),
              note = obj.optString("note"),
            )
          )
        }
      }
    } catch (_: Exception) {
      emptyList()
    }
  }

  override fun saveProducts(products: List<Product>) {
    val arr = JSONArray()
    products.forEach { product ->
      arr.put(
        JSONObject()
          .put("id", product.id)
          .put("name", product.name)
          .put("price", product.price)
          .put("link", product.link)
          .put("note", product.note)
      )
    }
    prefs.edit().putString(KEY_PRODUCTS, arr.toString()).apply()
  }

  override fun loadReminderTime(): String? = prefs.getString(KEY_REMINDER_TIME, null)

  override fun saveReminderTime(timeLabel: String?) {
    prefs.edit().putString(KEY_REMINDER_TIME, timeLabel).apply()
  }

  override fun scheduleReminderAlarm(hour: Int, minute: Int): String {
    val alarmTime =
      Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, hour)
        set(Calendar.MINUTE, minute)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
        if (timeInMillis <= System.currentTimeMillis()) {
          add(Calendar.DAY_OF_YEAR, 1)
        }
      }
    val intent = Intent(context, ReminderReceiver::class.java)
    val pending =
      PendingIntent.getBroadcast(
        context,
        REMINDER_REQUEST_CODE,
        intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
      )
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, alarmTime.timeInMillis, pending)

    val formatted = String.format(Locale.US, "%02d:%02d", hour, minute)
    saveReminderTime(formatted)
    return formatted
  }

  companion object {
    private const val KEY_PRODUCTS = "products"
    private const val KEY_REMINDER_TIME = "reminder_time"
    private const val REMINDER_REQUEST_CODE = 700
  }
}
