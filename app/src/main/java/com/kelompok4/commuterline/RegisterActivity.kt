package com.kelompok4.commuterline

import android.content.Intent
import android.os.AsyncTask
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

class RegisterActivity : AppCompatActivity() {

    private lateinit var etNama: EditText
    private lateinit var etEmail: EditText
    private lateinit var etPassword: EditText
    private lateinit var etNoHp: EditText
    private lateinit var btnRegister: Button
    private lateinit var tvLogin: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        etNama      = findViewById(R.id.etNama)
        etEmail     = findViewById(R.id.etEmail)
        etPassword  = findViewById(R.id.etPassword)
        etNoHp      = findViewById(R.id.etNoHp)
        btnRegister = findViewById(R.id.btnRegister)
        tvLogin     = findViewById(R.id.tvLogin)

        btnRegister.setOnClickListener {
            val nama     = etNama.text.toString().trim()
            val email    = etEmail.text.toString().trim()
            val password = etPassword.text.toString().trim()
            val noHp     = etNoHp.text.toString().trim()

            if (nama.isEmpty() || email.isEmpty() || password.isEmpty() || noHp.isEmpty()) {
                Toast.makeText(this, "Semua field wajib diisi!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            RegisterTask().execute(nama, email, password, noHp)
        }

        tvLogin.setOnClickListener { finish() }
    }

    inner class RegisterTask : AsyncTask<String, Void, String?>() {
        override fun doInBackground(vararg params: String): String? {
            return try {
                val url  = URL(ApiConfig.BASE_URL + "register.php")
                val conn = url.openConnection() as HttpURLConnection
                conn.requestMethod = "POST"
                conn.doOutput     = true

                val body = JSONObject().apply {
                    put("nama",     params[0])
                    put("email",    params[1])
                    put("password", params[2])
                    put("no_hp",    params[3])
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
            if (result == null) {
                Toast.makeText(this@RegisterActivity, "Gagal terhubung ke server", Toast.LENGTH_SHORT).show()
                return
            }
            try {
                val json = JSONObject(result)
                Toast.makeText(this@RegisterActivity, json.getString("message"), Toast.LENGTH_SHORT).show()
                if (json.getString("status") == "success") {
                    startActivity(Intent(this@RegisterActivity, LoginActivity::class.java))
                    finish()
                }
            } catch (e: Exception) {
                Toast.makeText(this@RegisterActivity, "Terjadi kesalahan", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
