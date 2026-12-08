package com.custom.armorwidgets

import android.content.Context
import android.graphics.*
import androidx.core.content.res.ResourcesCompat
import java.util.Calendar
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin

object ClockRenderer {

    fun drawClock(context: Context, batteryPct: Int): Bitmap {
        val size = 800
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val cx = size / 2f
        val cy = size / 2f
        val radius = size / 2f - 30f

        // Плавный переход цвета от красного (0% -> Hue 0) к зеленому (100% -> Hue 120)
        val safePct = batteryPct.coerceIn(0, 100)
        val hue = (safePct / 100f) * 120f
        val dynamicBatteryColor = Color.HSVToColor(floatArrayOf(hue, 0.9f, 0.95f))

        // 1. Полупрозрачная темная подложка для читаемости на любых обоях
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(170, 12, 12, 14)
            style = Paint.Style.FILL
        }
        canvas.drawCircle(cx, cy, radius, bgPaint)

        // 2. Внешнее кольцо-бар заряда батареи (фон + динамическая дуга)
        val strokeWidth = 22f
        val arcRect = RectF(cx - radius + 12f, cy - radius + 12f, cx + radius - 12f, cy + radius - 12f)

        val batteryBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(90, 255, 255, 255)
            style = Paint.Style.STROKE
            this.strokeWidth = strokeWidth
            strokeCap = Paint.Cap.ROUND
        }
        canvas.drawArc(arcRect, -90f, 360f, false, batteryBgPaint)

        val batteryPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = dynamicBatteryColor
            style = Paint.Style.STROKE
            this.strokeWidth = strokeWidth
            strokeCap = Paint.Cap.ROUND
        }
        val sweepAngle = (safePct / 100f) * 360f
        canvas.drawArc(arcRect, -90f, sweepAngle, false, batteryPaint)

        // 3. 60 секундных/минутных насечек по кругу
        val tickPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            strokeCap = Paint.Cap.ROUND
        }
        val outerTickR = radius - 38f
        for (i in 0 until 60) {
            val angle = Math.toRadians((i * 6 - 90).toDouble())
            val isMajor = i % 5 == 0
            val innerTickR = if (isMajor) outerTickR - 28f else outerTickR - 14f

            tickPaint.strokeWidth = if (isMajor) 5f else 2.5f
            tickPaint.color = if (isMajor) Color.WHITE else Color.argb(160, 200, 200, 200)

            val startX = (cx + innerTickR * cos(angle)).toFloat()
            val startY = (cy + innerTickR * sin(angle)).toFloat()
            val stopX = (cx + outerTickR * cos(angle)).toFloat()
            val stopY = (cy + outerTickR * sin(angle)).toFloat()
            canvas.drawLine(startX, startY, stopX, stopY, tickPaint)
        }

        // Получаем текущее время
        val cal = Calendar.getInstance()
        val hour = cal.get(Calendar.HOUR_OF_DAY)
        val minute = cal.get(Calendar.MINUTE)

        // 4. Электронное время в центре со шрифтом Old London
        val customTypeface = try {
            ResourcesCompat.getFont(context, R.font.old_london)
        } catch (e: Exception) {
            Typeface.DEFAULT_BOLD
        }

        val timeText = String.format(Locale.getDefault(), "%02d:%02d", hour, minute)
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 115f
            typeface = customTypeface
            textAlign = Paint.Align.CENTER
            setShadowLayer(8f, 0f, 4f, Color.BLACK)
        }
        val textBounds = Rect()
        textPaint.getTextBounds(timeText, 0, timeText.length, textBounds)
        canvas.drawText(timeText, cx, cy + (textBounds.height() / 2f) - 10f, textPaint)

        // Мелкий индикатор процента заряда в цвет кольца под цифровыми часами
        val batTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = dynamicBatteryColor
            textSize = 32f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("$safePct%", cx, cy + (textBounds.height() / 2f) + 45f, batTextPaint)

        // 5. Аналоговые стрелки (часовая и минутная)
        val hourAngle = Math.toRadians(((hour % 12 + minute / 60f) * 30 - 90).toDouble())
        val minAngle = Math.toRadians((minute * 6 - 90).toDouble())

        val handPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            strokeCap = Paint.Cap.ROUND
            setShadowLayer(6f, 2f, 4f, Color.argb(180, 0, 0, 0))
        }

        // Часовая стрелка
        handPaint.color = Color.WHITE
        handPaint.strokeWidth = 12f
        canvas.drawLine(
            cx, cy,
            (cx + (radius * 0.48f) * cos(hourAngle)).toFloat(),
            (cy + (radius * 0.48f) * sin(hourAngle)).toFloat(),
            handPaint
        )

        // Минутная стрелка (акцентная желтая под обои)
        handPaint.color = Color.parseColor("#E5B822")
        handPaint.strokeWidth = 7f
        canvas.drawLine(
            cx, cy,
            (cx + (radius * 0.72f) * cos(minAngle)).toFloat(),
            (cy + (radius * 0.72f) * sin(minAngle)).toFloat(),
            handPaint
        )

        // Центральная заклепка бронечасов
        val pinPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#E5B822")
            style = Paint.Style.FILL
        }
        canvas.drawCircle(cx, cy, 12f, pinPaint)

        return bitmap
    }
}
