package com.e18.aerolauncher

import android.app.Activity
import android.content.Intent
import android.content.pm.ResolveInfo
import android.graphics.*
import android.os.Bundle
import android.view.MotionEvent
import android.view.View
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : Activity() {
    private lateinit var desktop: AeroDesktop

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.decorView.systemUiVisibility =
            (View.SYSTEM_UI_FLAG_FULLSCREEN or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                    or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                    or View.SYSTEM_UI_FLAG_LAYOUT_STABLE)
        desktop = AeroDesktop()
        setContentView(desktop)
    }

    override fun onResume() {
        super.onResume()
        if (::desktop.isInitialized) desktop.invalidate()
    }

    inner class AeroDesktop : View(this@MainActivity) {
        private val p = Paint(Paint.ANTI_ALIAS_FLAG)
        private val bounds = RectF()
        private var scale = 1f
        private var offsetX = 0f
        private var offsetY = 0f
        private var startOpen = false
        private var scroll = 0
        private val apps: List<ResolveInfo> by lazy {
            val i = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
            packageManager.queryIntentActivities(i, 0)
                .filter { it.activityInfo.packageName != packageName }
                .sortedBy { it.loadLabel(packageManager).toString().lowercase(Locale.getDefault()) }
        }
        private val blue = Color.rgb(28, 91, 145)

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)
            scale = minOf(width / 320f, height / 240f)
            offsetX = (width - 320f * scale) / 2f
            offsetY = (height - 240f * scale) / 2f
            canvas.save()
            canvas.translate(offsetX, offsetY)
            canvas.scale(scale, scale)
            drawWallpaper(canvas)
            drawDesktopIcons(canvas)
            drawTaskbar(canvas)
            if (startOpen) drawStartMenu(canvas)
            canvas.restore()
        }

        private fun text(c: Canvas, value: String, x: Float, y: Float, size: Float,
                         color: Int = Color.WHITE, bold: Boolean = false) {
            p.color = color
            p.textSize = size
            p.typeface = if (bold) Typeface.create("sans-serif", Typeface.BOLD)
                         else Typeface.create("sans-serif", Typeface.NORMAL)
            p.setShadowLayer(1.5f, 1f, 1f, Color.BLACK)
            c.drawText(value, x, y, p)
            p.clearShadowLayer()
        }

        private fun round(c: Canvas, l: Float, t: Float, r: Float, b: Float,
                          radius: Float, color: Int, stroke: Int? = null) {
            p.color = color
            p.style = Paint.Style.FILL
            c.drawRoundRect(l, t, r, b, radius, radius, p)
            if (stroke != null) {
                p.color = stroke
                p.style = Paint.Style.STROKE
                p.strokeWidth = 1f
                c.drawRoundRect(l, t, r, b, radius, radius, p)
                p.style = Paint.Style.FILL
            }
        }

        private fun drawWallpaper(c: Canvas) {
            p.shader = LinearGradient(0f, 0f, 320f, 240f,
                intArrayOf(Color.rgb(5, 65, 115), Color.rgb(12, 130, 178),
                    Color.rgb(8, 48, 91)), null, Shader.TileMode.CLAMP)
            c.drawRect(0f, 0f, 320f, 240f, p)
            p.shader = null
            // Subtle Windows-7-inspired light beams
            p.color = Color.argb(28, 190, 235, 255)
            c.drawOval(-80f, 20f, 250f, 210f, p)
            p.color = Color.argb(22, 255, 255, 255)
            c.drawOval(115f, -80f, 390f, 180f, p)
            round(c, 0f, 0f, 320f, 240f, 0f, Color.TRANSPARENT, Color.argb(35,255,255,255))
        }

        private fun drawDesktopIcons(c: Canvas) {
            val labels = listOf("Aplicativos", "Config.", "Arquivos", "Internet")
            val symbols = listOf("▦", "⚙", "▤", "◎")
            for (i in labels.indices) {
                val x = 24f
                val y = 27f + i * 48f
                p.color = Color.argb(210, 35, 95, 145)
                c.drawCircle(x, y, 13f, p)
                p.color = Color.argb(220, 210, 240, 255)
                p.style = Paint.Style.STROKE
                p.strokeWidth = 1.2f
                c.drawCircle(x, y, 13f, p)
                p.style = Paint.Style.FILL
                text(c, symbols[i], x - 7f, y + 6f, 16f, Color.WHITE, true)
                text(c, labels[i], 3f, y + 27f, 8.5f)
            }
            text(c, "E18 OS Aero", 250f, 18f, 9f, Color.argb(230,255,255,255), true)
        }

        private fun drawTaskbar(c: Canvas) {
            p.shader = LinearGradient(0f, 211f, 0f, 240f,
                intArrayOf(Color.argb(220, 30, 64, 91), Color.argb(245, 8, 25, 45)),
                null, Shader.TileMode.CLAMP)
            c.drawRect(0f, 211f, 320f, 240f, p)
            p.shader = null
            p.color = Color.argb(170, 160, 220, 255)
            p.strokeWidth = 1f
            c.drawLine(0f, 211f, 320f, 211f, p)
            // Start orb
            p.shader = RadialGradient(17f, 225f, 15f,
                intArrayOf(Color.rgb(180,245,255), Color.rgb(35,155,220), Color.rgb(0,65,130)),
                null, Shader.TileMode.CLAMP)
            c.drawCircle(17f, 225f, 13f, p)
            p.shader = null
            p.color = Color.WHITE
            p.style = Paint.Style.STROKE
            p.strokeWidth = 1f
            c.drawCircle(17f, 225f, 13f, p)
            p.style = Paint.Style.FILL
            text(c, "e", 11f, 231f, 17f, Color.WHITE, true)
            // Pinned shortcut
            round(c, 38f, 215f, 64f, 235f, 4f, Color.argb(90, 150, 205, 245),
                Color.argb(130, 210, 240, 255))
            text(c, "▦", 46f, 230f, 15f)
            val time = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
            val date = SimpleDateFormat("dd/MM", Locale.getDefault()).format(Date())
            text(c, time, 282f, 224f, 10f, Color.WHITE, true)
            text(c, date, 282f, 234f, 7f, Color.LTGRAY)
        }

        private fun drawStartMenu(c: Canvas) {
            // Aero glass start panel
            round(c, 5f, 70f, 205f, 207f, 7f, Color.argb(245, 20, 48, 75),
                Color.argb(230, 190, 225, 250))
            round(c, 9f, 74f, 201f, 202f, 5f, Color.argb(225, 238, 244, 249),
                Color.argb(180, 255, 255, 255))
            // User header
            round(c, 9f, 74f, 201f, 101f, 5f, Color.rgb(35, 91, 139))
            p.color = Color.WHITE
            c.drawCircle(27f, 87f, 10f, p)
            text(c, "E18", 43f, 90f, 12f, Color.WHITE, true)
            text(c, "Aplicativos", 15f, 115f, 9f, Color.DKGRAY, true)
            val visible = 5
            val start = scroll.coerceIn(0, maxOf(0, apps.size - visible))
            for (n in 0 until visible) {
                val idx = start + n
                if (idx >= apps.size) break
                val label = apps[idx].loadLabel(packageManager).toString()
                val y = 132f + n * 13f
                text(c, "◆", 17f, y, 8f, blue)
                text(c, label.take(22), 29f, y, 8.5f, Color.rgb(30, 40, 50))
            }
            // Right side links
            round(c, 139f, 107f, 195f, 195f, 3f, Color.rgb(218, 231, 241))
            text(c, "E18 OS", 148f, 123f, 9f, Color.rgb(30, 60, 90), true)
            text(c, "Documentos", 148f, 141f, 8f, Color.DKGRAY)
            text(c, "Imagens", 148f, 155f, 8f, Color.DKGRAY)
            text(c, "Configurações", 148f, 169f, 8f, Color.DKGRAY)
            text(c, "Desligar*", 148f, 188f, 8f, Color.rgb(140,40,30), true)
            text(c, "Toque em um app para abrir", 11f, 198f, 6.5f, Color.GRAY)
        }

        override fun onTouchEvent(event: MotionEvent): Boolean {
            if (event.action != MotionEvent.ACTION_UP) return true
            val x = (event.x - offsetX) / scale
            val y = (event.y - offsetY) / scale
            if (y >= 211f && x <= 34f) {
                startOpen = !startOpen
                invalidate()
                return true
            }
            if (startOpen) {
                if (x in 10f..136f && y in 122f..190f) {
                    val row = ((y - 122f) / 13f).toInt()
                    val idx = scroll + row
                    if (idx in apps.indices) launch(apps[idx])
                } else if (x in 140f..200f && y in 160f..178f) {
                    startOpen = false
                } else if (y < 70f || x > 205f) {
                    startOpen = false
                }
                invalidate()
                return true
            }
            // Tap desktop Aplicativos shortcut opens Start menu
            if (x < 50f && y < 48f) {
                startOpen = true
                invalidate()
            } else if (x < 50f && y < 210f) {
                startOpen = true
                invalidate()
            }
            return true
        }

        private fun launch(info: ResolveInfo) {
            val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
            intent.setClassName(info.activityInfo.packageName, info.activityInfo.name)
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            try { startActivity(intent) } catch (_: Exception) { }
            startOpen = false
        }
    }
}
