package vn.edu.vlsc.lesson13_2500115586

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface

object VirtualCameraHelper {

    fun createOcrSampleBitmap(index: Int): Bitmap {
        val width = 800
        val height = 1200
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // Background
        canvas.drawColor(Color.parseColor("#F5F5F5"))

        val cardPaint = Paint().apply {
            color = Color.WHITE
            style = Paint.Style.FILL
            isAntiAlias = true
        }
        val cardRect = RectF(40f, 60f, width - 40f, height - 60f)
        canvas.drawRoundRect(cardRect, 24f, 24f, cardPaint)

        val borderPaint = Paint().apply {
            color = Color.parseColor("#333333")
            style = Paint.Style.STROKE
            strokeWidth = 4f
            isAntiAlias = true
        }
        canvas.drawRoundRect(cardRect, 24f, 24f, borderPaint)

        val titlePaint = Paint().apply {
            color = Color.parseColor("#D32F2F")
            textSize = 48f
            isAntiAlias = true
            isFakeBoldText = true
            typeface = Typeface.DEFAULT_BOLD
        }

        val textPaint = Paint().apply {
            color = Color.parseColor("#111111")
            textSize = 36f
            isAntiAlias = true
            typeface = Typeface.MONOSPACE
        }

        val labelPaint = Paint().apply {
            color = Color.parseColor("#1976D2")
            textSize = 38f
            isAntiAlias = true
            isFakeBoldText = true
        }

        when (index % 3) {
            0 -> {
                // Nhãn kiện hàng VLSC Logistics
                canvas.drawText("VLSC LOGISTICS", 80f, 150f, titlePaint)
                canvas.drawLine(80f, 180f, width - 80f, 180f, borderPaint)

                var y = 250f
                val lines = listOf(
                    "MA VAN DON: VLSC-889900",
                    "NGUOI NHAN: NGUYEN VAN A",
                    "SDT: 0912 345 678",
                    "DIA CHI: 123 NGUYEN HUU CANH",
                    "QUAN BINH THANH, TP.HCM",
                    "LOAI HANG: THIET BI DIEN TU",
                    "TRONG LUONG: 2.5 KG",
                    "GHI CHU: HANG DE VO - XIN NHE TAY",
                    "NGAY GUI: 20/03/2026"
                )
                for (line in lines) {
                    canvas.drawText(line, 80f, y, textPaint)
                    y += 80f
                }
            }
            1 -> {
                // Nhãn sản phẩm kho
                canvas.drawText("PHIEU NHAP KHO VLSC", 80f, 150f, labelPaint)
                canvas.drawLine(80f, 180f, width - 80f, 180f, borderPaint)

                var y = 250f
                val lines = listOf(
                    "MA PHIEU: NK-2026-0012",
                    "TEN TAI SAN: MAY TINH BANG",
                    "THUONG HIEU: SAMSUNG GALAXY",
                    "SO LUONG: 10 CAI",
                    "KHO LUU TRU: KHO A2-05",
                    "XUAT XU: VIET NAM",
                    "TRANG THAI: DA KIEM KE OK"
                )
                for (line in lines) {
                    canvas.drawText(line, 80f, y, textPaint)
                    y += 85f
                }
            }
            else -> {
                // Hóa đơn thanh toán
                canvas.drawText("HOA DON BAN HANG", 80f, 150f, titlePaint)
                canvas.drawLine(80f, 180f, width - 80f, 180f, borderPaint)

                var y = 250f
                val lines = listOf(
                    "CUA HANG: VLSC STORE",
                    "SO HOA DON: HD-998877",
                    "SAN PHAM: TAI NGHE BLUETOOTH",
                    "DON GIA: 500.000 VND",
                    "SO LUONG: 02",
                    "TONG CONG: 1.000.000 VND",
                    "THANH TOAN: TIEN MAT",
                    "CAM ON QUY KHACH!"
                )
                for (line in lines) {
                    canvas.drawText(line, 80f, y, textPaint)
                    y += 80f
                }
            }
        }

        return bitmap
    }
}
