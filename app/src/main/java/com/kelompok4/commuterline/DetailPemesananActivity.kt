package com.kelompok4.commuterline

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DetailPemesananActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail_pemesanan)

        val asal   = intent.getStringExtra("asal") ?: ""
        val tujuan = intent.getStringExtra("tujuan") ?: ""
        val harga  = intent.getIntExtra("harga", 3000)

        val tvAsal    = findViewById<TextView>(R.id.tvAsal)
        val tvTujuan  = findViewById<TextView>(R.id.tvTujuan)
        val tvHarga   = findViewById<TextView>(R.id.tvHarga)
        val tvTanggal = findViewById<TextView>(R.id.tvTanggal)
        val btnBayar  = findViewById<Button>(R.id.btnBayar)

        tvAsal.text   = asal
        tvTujuan.text = tujuan

        val formatRp = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
        tvHarga.text = formatRp.format(harga)

        tvTanggal.text = SimpleDateFormat("dd MMMM yyyy, HH:mm", Locale("id")).format(Date())

        btnBayar.setOnClickListener {
            startActivity(Intent(this, PembayaranActivity::class.java).apply {
                putExtra("asal",   asal)
                putExtra("tujuan", tujuan)
                putExtra("harga",  harga)
            })
        }
    }
}
