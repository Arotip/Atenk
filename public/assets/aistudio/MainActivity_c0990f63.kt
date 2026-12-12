package com.arotip.productbooster

import android.app.Activity
import android.app.AlarmManager
import android.app.AlertDialog
import android.app.PendingIntent
import android.app.TimePickerDialog
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.*
import org.json.JSONArray
import org.json.JSONObject
import java.text.NumberFormat
import java.util.Calendar
import java.util.Locale

class MainActivity : Activity() {
    private val bg = Color.rgb(13, 18, 28)
    private val panel = Color.rgb(25, 33, 47)
    private val green = Color.rgb(66, 211, 151)
    private val white = Color.rgb(240, 244, 250)
    private val muted = Color.rgb(157, 170, 190)
    private val prefs by lazy { getSharedPreferences("arotip_data", Context.MODE_PRIVATE) }
    private val products = mutableListOf<Product>()
    private lateinit var listBox: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        loadProducts()
        requestNotificationPermission()
        render()
    }

    private fun render() {
        val scroll = ScrollView(this).apply { setBackgroundColor(bg) }
        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(20), dp(18), dp(28))
        }
        scroll.addView(page)
        page.addView(label("AROTIP PRODUCT BOOSTER", 22f, white, true))
        page.addView(label("SHOPEE SELLER ASSISTANT  •  DARK PRO", 11f, muted, true))
        page.addView(space(18))

        val summary = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(16), dp(16), dp(16))
            setBackgroundColor(panel)
        }
        summary.addView(label("DASHBOARD TOKO", 12f, green, true))
        summary.addView(label("${products.size} produk tersimpan", 21f, white, true))
        summary.addView(label("Kelola katalog, buka produk di Shopee, dan pasang pengingat manual.", 13f, muted))
        page.addView(summary)
        page.addView(space(14))

        page.addView(actionButton("+ TAMBAH PRODUK", green) { showAddProductDialog() })
        page.addView(space(8))
        page.addView(actionButton("PASANG PENGINGAT BOOSTER", Color.rgb(50, 67, 91)) { showReminderPicker() })
        page.addView(space(8))
        page.addView(actionButton("KALKULATOR LABA & ROAS", Color.rgb(50, 67, 91)) { showCalculator() })
        page.addView(space(20))
        page.addView(label("PRODUK TOKO", 16f, white, true))
        page.addView(space(8))

        listBox = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        page.addView(listBox)
        refreshProductList()

        page.addView(space(20))
        page.addView(label("CATATAN", 12f, green, true))
        page.addView(label("Aplikasi ini adalah asisten pengingat dan analisis. Penaikan produk tetap dilakukan sendiri melalui fitur resmi di aplikasi Shopee. Aplikasi tidak login ke akun Shopee dan tidak menjalankan klik/bot otomatis.", 12f, muted))
        setContentView(scroll)
    }

    private fun refreshProductList() {
        listBox.removeAllViews()
        if (products.isEmpty()) {
            listBox.addView(label("Belum ada produk. Tekan Tambah Produk untuk mulai.", 13f, muted))
            return
        }
        products.forEach { p ->
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(14), dp(13), dp(14), dp(13))
                setBackgroundColor(panel)
            }
            card.addView(label(p.name, 16f, white, true))
            card.addView(label("Harga: ${money(p.price)}", 13f, green, true))
            if (p.note.isNotBlank()) card.addView(label(p.note, 12f, muted))
            val actions = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
            val open = smallButton("BUKA SHOPEE") { openProduct(p.link) }
            val del = smallButton("HAPUS") { confirmDelete(p) }
            actions.addView(open, LinearLayout.LayoutParams(0, dp(42), 1f))
            actions.addView(del, LinearLayout.LayoutParams(0, dp(42), 1f).apply { leftMargin = dp(8) })
            card.addView(space(8))
            card.addView(actions)
            listBox.addView(card)
            listBox.addView(space(10))
        }
    }

    private fun showAddProductDialog() {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(8), dp(20), 0)
        }
        val name = edit("Nama produk, contoh: Daster Rayon Motif Bunga")
        val price = edit("Harga jual (angka), contoh: 50000").apply { inputType = 2 }
        val link = edit("Link produk Shopee (opsional)")
        val note = edit("Catatan / motif / ukuran (opsional)")
        listOf(name, price, link, note).forEach { box.addView(it); box.addView(space(7)) }
        AlertDialog.Builder(this).setTitle("Tambah produk")
            .setView(box)
            .setNegativeButton("Batal", null)
            .setPositiveButton("Simpan") { _, _ ->
                val n = name.text.toString().trim()
                val pr = price.text.toString().toIntOrNull() ?: 0
                if (n.isBlank() || pr <= 0) {
                    toast("Nama dan harga produk wajib diisi.")
                } else {
                    products.add(Product(System.currentTimeMillis(), n, pr, link.text.toString().trim(), note.text.toString().trim()))
                    saveProducts()
                    render()
                }
            }.show()
    }

    private fun showReminderPicker() {
        val now = Calendar.getInstance()
        TimePickerDialog(this, { _, hour, minute ->
            val alarmTime = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, hour)
                set(Calendar.MINUTE, minute)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
                if (timeInMillis <= System.currentTimeMillis()) add(Calendar.DAY_OF_YEAR, 1)
            }
            val intent = Intent(this, ReminderReceiver::class.java)
            val pending = PendingIntent.getBroadcast(
                this, 700, intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val alarm = getSystemService(ALARM_SERVICE) as AlarmManager
            alarm.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, alarmTime.timeInMillis, pending)
            toast("Pengingat dipasang untuk ${String.format("%02d:%02d", hour, minute)}.")
        }, now.get(Calendar.HOUR_OF_DAY), now.get(Calendar.MINUTE), true).show()
    }

    private fun showCalculator() {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(8), dp(20), 0)
        }
        val sell = edit("Harga jual (contoh 50000)").apply { setText("50000"); inputType = 2 }
        val cost = edit("Modal produk (contoh 38000)").apply { setText("38000"); inputType = 2 }
        val fee = edit("Potongan Shopee (%) contoh 8").apply { setText("8"); inputType = 8194 }
        val ad = edit("Biaya iklan per pesanan (contoh 5000)").apply { setText("5000"); inputType = 2 }
        listOf(sell, cost, fee, ad).forEach { box.addView(it); box.addView(space(7)) }
        val result = TextView(this).apply { setTextColor(green); textSize = 14f }
        box.addView(result)
        val update = {
            val s = sell.text.toString().toDoubleOrNull() ?: 0.0
            val c = cost.text.toString().toDoubleOrNull() ?: 0.0
            val f = fee.text.toString().toDoubleOrNull() ?: 0.0
            val a = ad.text.toString().toDoubleOrNull() ?: 0.0
            val net = s - c - (s * f / 100.0) - a
            val breakEven = if (s - c - (s * f / 100.0) > 0) s / (s - c - (s * f / 100.0)) else 0.0
            result.text = "Laba setelah iklan: ${money(net.toInt())}\\nROAS impas: ${if (breakEven > 0) String.format(Locale.US, "%.2fx", breakEven) else "Tidak tersedia"}"
        }
        val watcher = object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) { update() }
            override fun afterTextChanged(s: android.text.Editable?) {}
        }
        listOf(sell, cost, fee, ad).forEach { it.addTextChangedListener(watcher) }
        update()
        AlertDialog.Builder(this).setTitle("Kalkulator laba & ROAS")
            .setView(box).setPositiveButton("Tutup", null).show()
    }

    private fun confirmDelete(p: Product) {
        AlertDialog.Builder(this).setMessage("Hapus ${p.name}?")
            .setNegativeButton("Batal", null)
            .setPositiveButton("Hapus") { _, _ ->
                products.removeAll { it.id == p.id }
                saveProducts()
                render()
            }.show()
    }

    private fun openProduct(link: String) {
        if (link.isBlank()) {
            try { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://shopee.co.id"))) }
            catch (_: Exception) { toast("Tidak dapat membuka Shopee.") }
            return
        }
        try { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(link))) }
        catch (_: Exception) { toast("Link tidak valid atau tidak ada aplikasi yang mendukung.") }
    }

    private fun loadProducts() {
        val raw = prefs.getString("products", "[]") ?: "[]"
        try {
            val arr = JSONArray(raw)
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                products.add(Product(o.getLong("id"), o.getString("name"), o.getInt("price"), o.optString("link"), o.optString("note")))
            }
        } catch (_: Exception) { products.clear() }
    }

    private fun saveProducts() {
        val arr = JSONArray()
        products.forEach {
            arr.put(JSONObject().put("id", it.id).put("name", it.name).put("price", it.price).put("link", it.link).put("note", it.note))
        }
        prefs.edit().putString("products", arr.toString()).apply()
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 44)
        }
    }

    private fun edit(hintText: String): EditText = EditText(this).apply {
        hint = hintText
        setHintTextColor(muted)
        setTextColor(white)
        textSize = 14f
        setPadding(dp(12), dp(8), dp(12), dp(8))
        setBackgroundColor(panel)
    }

    private fun label(text: String, size: Float, color: Int, bold: Boolean = false) =
        TextView(this).apply {
            this.text = text
            textSize = size
            setTextColor(color)
            if (bold) typeface = Typeface.DEFAULT_BOLD
            setPadding(0, dp(2), 0, dp(2))
        }

    private fun actionButton(text: String, color: Int, action: () -> Unit) =
        Button(this).apply {
            this.text = text
            setTextColor(if (color == green) Color.rgb(8, 25, 20) else white)
            setBackgroundColor(color)
            textSize = 13f
            setOnClickListener { action() }
        }

    private fun smallButton(text: String, action: () -> Unit) =
        Button(this).apply {
            this.text = text
            textSize = 11f
            setTextColor(white)
            setBackgroundColor(Color.rgb(49, 64, 84))
            setOnClickListener { action() }
        }

    private fun space(height: Int) = View(this).apply {
        layoutParams = LinearLayout.LayoutParams(1, dp(height))
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
    private fun money(value: Int) = "Rp" + NumberFormat.getNumberInstance(Locale("id", "ID")).format(value)
    private fun toast(message: String) = Toast.makeText(this, message, Toast.LENGTH_LONG).show()
}
