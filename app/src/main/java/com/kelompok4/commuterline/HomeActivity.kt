package com.kelompok4.commuterline

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import kotlin.math.abs

class HomeActivity : AppCompatActivity() {

    private lateinit var spinnerAsal: Spinner
    private lateinit var spinnerTujuan: Spinner
    private lateinit var btnPesan: Button

    private val stasiun = arrayOf(
        "Ancol", "Angke",
        "Batu Ceper", "Bekasi", "Bekasi Timur", "BNI City", "Bojong Gede",
        "Bojong Indah", "Bogor", "Buaran",
        "Cakung", "Cawang", "Cibinong", "Cibitung", "Cicayur", "Cikarang", "Cikini",
        "Cikoya", "Cilebut", "Cilejit", "Cisauk", "Citayam", "Citeras",
        "Daru", "Depok", "Depok Baru", "Duren Kalibata", "Duri",
        "Gang Sentiong", "Gondangdia", "Grogol",
        "Jakarta Kota", "Jatake", "Jatinegara", "Jayakarta", "Juanda", "Jurangmangu",
        "Kalideres", "Kampung Bandan", "Karet", "Kebayoran", "Kemayoran", "Klender",
        "Klender Baru", "Kramat", "Kranji",
        "Lenteng Agung",
        "Maja", "Mangga Besar", "Manggarai", "Matraman", "Metland Telaga Murni",
        "Nambo",
        "Palmerah", "Parung Panjang", "Pasar Minggu", "Pasar Minggu Baru",
        "Pasar Senen", "Pesing", "Pondok Cina", "Pondok Jati", "Pondok Rajeg",
        "Pondok Ranji", "Poris",
        "Rajawali", "Rangkasbitung", "Rawa Buntu", "Rawa Buaya",
        "Sawah Besar", "Serpong", "Sudimara", "Sudirman",
        "Taman Kota", "Tambun", "Tanah Abang", "Tanah Tinggi", "Tangerang",
        "Tanjung Barat", "Tanjung Priok", "Tebet", "Tenjo", "Tigaraksa",
        "Universitas Indonesia", "Universitas Pancasila"
    )

    companion object {
        const val HARGA_ZONA_1 = 3000
        const val HARGA_ZONA_2 = 5000
        const val HARGA_ZONA_3 = 7000
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)

        spinnerAsal   = findViewById(R.id.spinnerAsal)
        spinnerTujuan = findViewById(R.id.spinnerTujuan)
        btnPesan      = findViewById(R.id.btnPesan)

        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, stasiun)
        spinnerAsal.adapter   = adapter
        spinnerTujuan.adapter = adapter
        spinnerTujuan.setSelection(20)

        val imgPeta = findViewById<android.widget.ImageView>(R.id.imgPetaKrl)
        imgPeta.setOnClickListener {
            val dialog = android.app.Dialog(this, android.R.style.Theme_Black_NoTitleBar_Fullscreen)
            val imageView = android.widget.ImageView(this)
            imageView.setImageResource(R.drawable.peta_krl)
            imageView.scaleType = android.widget.ImageView.ScaleType.FIT_CENTER
            imageView.setOnClickListener { dialog.dismiss() }
            dialog.setContentView(imageView)
            dialog.show()
        }

        btnPesan.setOnClickListener {
            val asal   = spinnerAsal.selectedItem.toString()
            val tujuan = spinnerTujuan.selectedItem.toString()

            if (asal == tujuan) {
                Toast.makeText(this, "Stasiun asal dan tujuan tidak boleh sama!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val selisih = abs(spinnerAsal.selectedItemPosition - spinnerTujuan.selectedItemPosition)
            val harga = when {
                selisih <= 5  -> HARGA_ZONA_1
                selisih <= 15 -> HARGA_ZONA_2
                else          -> HARGA_ZONA_3
            }

            startActivity(Intent(this, DetailPemesananActivity::class.java).apply {
                putExtra("asal",   asal)
                putExtra("tujuan", tujuan)
                putExtra("harga",  harga)
            })
        }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_home, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean = when (item.itemId) {
        R.id.menu_riwayat -> {
            startActivity(Intent(this, RiwayatActivity::class.java))
            true
        }
        R.id.menu_profil -> {
            startActivity(Intent(this, ProfilActivity::class.java))
            true
        }
        else -> super.onOptionsItemSelected(item)
    }
}
