package com.tama.itama

import android.app.Activity
import android.graphics.Color
import android.graphics.Outline
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewOutlineProvider
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class AboutActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val latar = GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            intArrayOf(
                Color.parseColor("#1B2A6B"),
                Color.parseColor("#5B2A86"),
                Color.parseColor("#0E5F6B")
            )
        )

        val kolom = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(72, 160, 72, 120)
            background = latar
        }

        val logo = ImageView(this).apply {
            setImageResource(R.drawable.ic_launcher)
            layoutParams = LinearLayout.LayoutParams(330, 330)
            outlineProvider = object : ViewOutlineProvider() {
                override fun getOutline(view: View, outline: Outline) {
                    outline.setRoundRect(0, 0, view.width, view.height, 78f)
                }
            }
            clipToOutline = true
            elevation = 24f
        }
        kolom.addView(logo)

        fun teks(
            isi: String,
            ukuran: Float,
            warna: String,
            tebal: Boolean = false,
            atas: Int = 24
        ): TextView {
            return TextView(this).apply {
                text = isi
                textSize = ukuran
                setTextColor(Color.parseColor(warna))
                gravity = Gravity.CENTER
                if (tebal) typeface = Typeface.DEFAULT_BOLD
                setPadding(0, atas, 0, 0)
                setLineSpacing(0f, 1.25f)
            }
        }

        kolom.addView(teks("iTama", 40f, "#FFFFFF", true, 56))
        kolom.addView(teks("Versi 1.0", 16f, "#C9D4FF", false, 10))

        kolom.addView(
            teks(
                "Launcher Android dengan tampilan iPhone dan efek liquid glass. " +
                "Ikon kaca bening, dock melayang, dan gerakan yang halus, " +
                "semuanya jalan di HP Android lu.",
                16f, "#E8ECFF", false, 56
            )
        )

        kolom.addView(
            teks(
                "Tampilannya iPhone, fungsinya tetap Android.",
                16f, "#FFFFFF", true, 36
            )
        )

        kolom.addView(teks("Pengembang", 13f, "#9FB0E8", false, 90))
        kolom.addView(teks("Rahmad Pratama", 22f, "#FFFFFF", true, 8))
        kolom.addView(teks("by Tama-ID", 14f, "#C9D4FF", false, 8))

        val kembali = TextView(this).apply {
            text = "Kembali"
            textSize = 17f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setPadding(90, 34, 90, 34)
            background = GradientDrawable().apply {
                cornerRadius = 60f
                setColor(Color.parseColor("#33FFFFFF"))
                setStroke(2, Color.parseColor("#66FFFFFF"))
            }
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = 100 }
            setOnClickListener { finish() }
        }
        kolom.addView(kembali)

        val gulir = ScrollView(this).apply {
            background = latar
            addView(kolom)
        }
        setContentView(gulir)
    }
}
