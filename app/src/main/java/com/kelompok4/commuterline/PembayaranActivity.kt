package com.kelompok4.commuterline

import android.content.Intent
import android.os.AsyncTask
import android.os.Bundle
import android.os.CountDownTimer
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.text.NumberFormat
import java.util.Locale

class PembayaranActivity : AppCompatActivity() {

    private lateinit var tvCountdown: TextView
    private lateinit var tvHarga: TextView
    private lateinit var tvInfo: TextView
    private lateinit var btnRefresh: Button
    private lateinit var imgQris: ImageView
    private var timer: CountDownTimer? = null

    private var asal   = ""
    private var tujuan = ""
    private var harga  = 3000
    private var userId = 0
    private var token  = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pembayaran)

        asal   = intent.getStringExtra("asal")   ?: ""
        tujuan = intent.getStringExtra("tujuan") ?: ""
        harga  = intent.getIntExtra("harga", 3000)

        val prefs = getSharedPreferences("session", MODE_PRIVATE)
        userId = prefs.getInt("user_id", 0)
        token  = prefs.getString("token", "") ?: ""

        tvCountdown = findViewById(R.id.tvCountdown)
        tvHarga     = findViewById(R.id.tvHarga)
        tvInfo      = findViewById(R.id.tvInfo)
        btnRefresh  = findViewById(R.id.btnRefresh)
        imgQris     = findViewById(R.id.imgQris)

        imgQris.setImageResource(R.drawable.qris_dummy)

        val formatRp = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
        tvHarga.text = "Total: ${formatRp.format(harga)}"

        mulaiTimer()

        btnRefresh.setOnClickListener {
            SimpanPesananTask().execute()
        }
    }

    private fun mulaiTimer() {
        timer = object : CountDownTimer(5 * 60 * 1000L, 1000) {
            override fun onTick(ms: Long) {
                val menit = ms / 60000
                val detik = (ms % 60000) / 1000
                tvCountdown.text = String.format("Sisa waktu: %02d:%02d", menit, detik)
            }
            override fun onFinish() {
                tvCountdown.text = "Waktu habis!"
                Toast.makeText(this@PembayaranActivity, "Waktu pembayaran habis", Toast.LENGTH_SHORT).show()
                finish()
            }
        }.start()
    }

    inner class SimpanPesananTask : AsyncTask<Void, Void, String?>() {
        override fun doInBackground(vararg v: Void): String? {
            return try {
                val url  = URL(ApiConfig.BASE_URL + "simpan_pesanan.php")
                val conn = url.openConnection() as HttpURLConnection
                conn.requestMethod = "POST"
                conn.setRequestProperty("Authorization", "Bearer $token")
                conn.doOutput = true

                val body = JSONObject().apply {
                    put("user_id", userId)
                    put("asal",    asal)
                    put("tujuan",  tujuan)
                    put("harga",   harga)
                }

                conn.outputStream.use { it.write(body.toString().toByteArray()) }

                BufferedReader(InputStreamReader(conn.inputStream)).use { br ->
                    val sb = StringBuilder()
                    var line: String?
                    while (br.readLine().also { line = it } != null) sb.append(line)
                    sb.toString()
                }
            } catch (e: Exception) {
                null
            }
        }

        override fun onPostExecute(result: String?) {
            timer?.cancel()
            if (result == null) {
                Toast.makeText(this@PembayaranActivity, "Gagal menyimpan pesanan", Toast.LENGTH_SHORT).show()
                return
            }
            try {
                val json = JSONObject(result)
                if (json.getString("status") == "success") {
                    startActivity(Intent(this@PembayaranActivity, QrCodeActivity::class.java).apply {
                        putExtra("asal",       asal)
                        putExtra("tujuan",     tujuan)
                        putExtra("pesanan_id", json.getInt("pesanan_id"))
                    })
                    finish()
                } else {
                    Toast.makeText(this@PembayaranActivity, json.getString("message"), Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@PembayaranActivity, "Terjadi kesalahan", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        timer?.cancel()
    }
}
