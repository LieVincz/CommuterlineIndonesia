package com.kelompok4.commuterline

import android.os.AsyncTask
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.text.NumberFormat
import java.util.Locale
import android.content.Intent
class RiwayatActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private val listPesanan = mutableListOf<JSONObject>()
    private lateinit var adapter: RiwayatAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_riwayat)

        recyclerView = findViewById(R.id.recyclerRiwayat)
        recyclerView.layoutManager = LinearLayoutManager(this)
        adapter = RiwayatAdapter(listPesanan)
        recyclerView.adapter = adapter

        val prefs  = getSharedPreferences("session", MODE_PRIVATE)
        val userId = prefs.getInt("user_id", 0)
        val token  = prefs.getString("token", "") ?: ""

        AmbilRiwayatTask(userId, token).execute()
    }

    inner class AmbilRiwayatTask(
        private val userId: Int,
        private val token: String
    ) : AsyncTask<Void, Void, String?>() {

        override fun doInBackground(vararg v: Void): String? {
            return try {
                val url  = URL(ApiConfig.BASE_URL + "riwayat.php?user_id=$userId")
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
                Toast.makeText(this@RiwayatActivity, "Gagal mengambil riwayat", Toast.LENGTH_SHORT).show()
                return
            }
            try {
                val json = JSONObject(result)
                if (json.getString("status") == "success") {
                    val data = json.getJSONArray("data")
                    listPesanan.clear()
                    for (i in 0 until data.length()) listPesanan.add(data.getJSONObject(i))
                    adapter.notifyDataSetChanged()
                }
            } catch (e: Exception) {
                Toast.makeText(this@RiwayatActivity, "Terjadi kesalahan", Toast.LENGTH_SHORT).show()
            }
        }
    }

    inner class RiwayatAdapter(
        private val data: MutableList<JSONObject>
    ) : RecyclerView.Adapter<RiwayatAdapter.ViewHolder>() {

        private val formatRp = NumberFormat.getCurrencyInstance(Locale("id", "ID"))

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val v = LayoutInflater.from(parent.context).inflate(R.layout.item_riwayat, parent, false)
            return ViewHolder(v)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            try {
                val item = data[position]
                holder.tvRute.text    = "${item.getString("asal")} → ${item.getString("tujuan")}"
                holder.tvHarga.text   = formatRp.format(item.getInt("harga"))
                holder.tvTanggal.text = item.getString("tanggal")
                holder.tvStatus.text  = item.getString("status")
                holder.itemView.setOnClickListener {
                    val intent = Intent(holder.itemView.context, QrCodeActivity::class.java).apply {
                        putExtra("asal",       item.getString("asal"))
                        putExtra("tujuan",     item.getString("tujuan"))
                        putExtra("pesanan_id", item.getInt("id"))
                    }
                    holder.itemView.context.startActivity(intent)
                }

            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        override fun getItemCount() = data.size

        inner class ViewHolder(v: View) : RecyclerView.ViewHolder(v) {
            val tvRute: TextView    = v.findViewById(R.id.tvRute)
            val tvHarga: TextView   = v.findViewById(R.id.tvHarga)
            val tvTanggal: TextView = v.findViewById(R.id.tvTanggal)
            val tvStatus: TextView  = v.findViewById(R.id.tvStatus)
        }
    }
}
