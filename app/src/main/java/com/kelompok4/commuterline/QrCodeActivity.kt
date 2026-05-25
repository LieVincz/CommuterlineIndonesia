package com.kelompok4.commuterline

import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

// Library ZXing untuk generate QR Code
// Sudah ditambahkan di build.gradle:
//   implementation 'com.google.zxing:core:3.5.1'
//   implementation 'com.journeyapps:zxing-android-embedded:4.3.0'
import com.google.zxing.BarcodeFormat
import com.journeyapps.barcodescanner.BarcodeEncoder

class QrCodeActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_qr_code)

        val asal      = intent.getStringExtra("asal")   ?: ""
        val tujuan    = intent.getStringExtra("tujuan") ?: ""
        val pesananId = intent.getIntExtra("pesanan_id", 0)

        val tvInfo = findViewById<TextView>(R.id.tvInfoQr)
        val imgQr  = findViewById<ImageView>(R.id.imgQrCode)

        tvInfo.text = "Scan QR Code ini di gate masuk stasiun $tujuan"

        val qrData = "COMMUTERLINE|ID:$pesananId|$asal->$tujuan"
        try {
            val bitmap = BarcodeEncoder().encodeBitmap(qrData, BarcodeFormat.QR_CODE, 600, 600)
            imgQr.setImageBitmap(bitmap)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
