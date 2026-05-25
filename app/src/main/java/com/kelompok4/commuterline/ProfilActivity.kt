package com.kelompok4.commuterline

import android.content.Intent
import android.os.AsyncTask
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

class ProfilActivity : AppCompatActivity() {

    private lateinit var tvNama: TextView
    private lateinit var tvEmail: TextView
    private lateinit var tvNoHp: TextView
    private lateinit var btnLogout: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profil)

        tvNama    = findViewById(R.id.tvNama)
        tvEmail   = findViewById(R.id.tvEmail)
        tvNoHp    = findViewById(R.id.tvNoHp)
        btnLogout = findViewById(R.id.btnLogout)

        val prefs  = getSharedPreferences("session", MODE_PRIVATE)
        val userId = prefs.getInt("user_id", 0)
        val token  = prefs.getString("token", "") ?: ""

        AmbilProfilTask(userId, token).execute()

        btnLogout.setOnClickListener {
            prefs.edit().clear().apply()
            startActivity(Intent(this, LoginActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            })
        }
    }

    inner class AmbilProfilTask(
        private val userId: Int,
        private val token: String
    ) : AsyncTask<Void, Void, String?>() {

        override fun doInBackground(vararg v: Void): String? {
            return try {
                val url  = URL(ApiConfig.BASE_URL + "profil.php?user_id=$userId")
                val conn = url.openConnection() as HttpURLConnection
                conn.requestMethod = "GET"
                conn.setRequestProperty("Authorization", "Bearer $token")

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
            if (result == null) {
                Toast.makeText(this@ProfilActivity, "Gagal mengambil profil", Toast.LENGTH_SHORT).show()
                return
            }
            try {
                val json = JSONObject(result)
                if (json.getString("status") == "success") {
                    val data = json.getJSONObject("data")
                    tvNama.text  = data.getString("nama")
                    tvEmail.text = data.getString("email")
                    tvNoHp.text  = data.getString("no_hp")
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
