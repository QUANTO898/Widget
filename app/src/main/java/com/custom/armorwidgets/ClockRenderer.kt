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

        val safePct = batteryPct.coerceIn(0, 100)
        val dynamicBatteryColor = getMutedBatteryColor(safePct)

        // 1. Затемнённый полупрозрачный фон циферблата
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(195, 10, 10, 12)
            style = Paint.Style.FILL
        }
        canvas.drawCircle(cx, cy, radius, bgPaint)

        // 2. Шкала батареи по краю
        val strokeWidth = 22f
        val arcRect = RectF(cx - radius + 12f, cy - radius + 12f, cx + radius - 12f, cy + radius - 12f)

        val batteryBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(60, 140, 140, 140)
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

        // 3. Приглушённые риски циферблата
        val tickPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            strokeCap = Paint.Cap.ROUND
        }
        val outerTickR = radius - 38f
        for (i in 0 until 60) {
            val angle = Math.toRadians((i * 6 - 90).toDouble())
            val isMajor = i % 5 == 0
            val innerTickR = if (isMajor) outerTickR - 28f else outerTickR - 14f

            tickPaint.strokeWidth = if (isMajor) 5f else 2.5f
            tickPaint.color = if (isMajor) Color.parseColor("#A8A59E") else Color.argb(110, 150, 150, 150)

            val startX = (cx + innerTickR * cos(angle)).toFloat()
            val startY = (cy + innerTickR * sin(angle)).toFloat()
            val stopX = (cx + outerTickR * cos(angle)).toFloat()
            val stopY = (cy + outerTickR * sin(angle)).toFloat()
            canvas.drawLine(startX, startY, stopX, stopY, tickPaint)
        }

        // 4. Стрелки (рисуются ДО центрального окошка, чтобы выглядывать из-под него)
        val cal = Calendar.getInstance()
        val hour = cal.get(Calendar.HOUR_OF_DAY)
        val minute = cal.get(Calendar.MINUTE)

        val hourAngle = Math.toRadians(((hour % 12 + minute / 60f) * 30 - 90).toDouble())
        val minAngle = Math.toRadians((minute * 6 - 90).toDouble())

        val handPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            strokeCap = Paint.Cap.ROUND
            setShadowLayer(8f, 2f, 4f, Color.argb(210, 0, 0, 0))
        }

        // Часовая стрелка (приглушённый светло-серый)
        handPaint.color = Color.parseColor("#B8B5AD")
        handPaint.strokeWidth = 13f
        canvas.drawLine(
            cx, cy,
            (cx + (radius * 0.52f) * cos(hourAngle)).toFloat(),
            (cy + (radius * 0.52f) * sin(hourAngle)).toFloat(),
            handPaint
        )

        // Минутная стрелка (приглушённый горчичный под куртку)
        handPaint.color = Color.parseColor("#9E7B2F")
        handPaint.strokeWidth = 8f
        canvas.drawLine(
            cx, cy,
            (cx + (radius * 0.76f) * cos(minAngle)).toFloat(),
            (cy + (radius * 0.76f) * sin(minAngle)).toFloat(),
            handPaint
        )

        // 5. Прямоугольное окошко поверх стрелок (без скругления)
        val boxWidth = 410f
        val boxHeight = 235f
        val boxRect = RectF(
            cx - boxWidth / 2f,
            cy - boxHeight / 2f,
            cx + boxWidth / 2f,
            cy + boxHeight / 2f
        )

        // Тень под плашкой для отделения от стрелок
        val boxShadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0D0D0F")
            style = Paint.Style.FILL
            setShadowLayer(18f, 0f, 6f, Color.argb(230, 0, 0, 0))
        }
        canvas.drawRect(boxRect, boxShadowPaint)

        // Топографическая текстура внутри строгого прямоугольника
        drawTopographicTexture(canvas, boxRect)

        // Двойная рамка без скругления углов
        val outerBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#6E5826")
            style = Paint.Style.STROKE
            strokeWidth = 3f
        }
        canvas.drawRect(boxRect, outerBorderPaint)

        val innerBorderRect = RectF(
            boxRect.left + 7f,
            boxRect.top + 7f,
            boxRect.right - 7f,
            boxRect.bottom - 7f
        )
        val innerBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(120, 130, 130, 130)
            style = Paint.Style.STROKE
            strokeWidth = 1.5f
        }
        canvas.drawRect(innerBorderRect, innerBorderPaint)

        // 6. Увеличенный текст времени и заряда батареи внутри окошка
        val customTypeface = try {
            ResourcesCompat.getFont(context, R.font.old_london)
        } catch (e: Exception) {
            Typeface.DEFAULT_BOLD
        }

        val timeText = String.format(Locale.getDefault(), "%02d:%02d", hour, minute)
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#D6D3CB")
            textSize = 148f
            typeface = customTypeface
            textAlign = Paint.Align.CENTER
            setShadowLayer(8f, 0f, 4f, Color.BLACK)
        }
        val textBounds = Rect()
        textPaint.getTextBounds(timeText, 0, timeText.length, textBounds)
        canvas.drawText(timeText, cx, cy + (textBounds.height() / 2f) - 26f, textPaint)

        val batTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = dynamicBatteryColor
            textSize = 46f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
            setShadowLayer(6f, 0f, 2f, Color.BLACK)
        }
        canvas.drawText("$safePct%", cx, cy + (textBounds.height() / 2f) + 46f, batTextPaint)

        return bitmap
    }

    private fun drawTopographicTexture(canvas: Canvas, rect: RectF) {
        canvas.save()
        canvas.clipRect(rect)

        // Тёмный базовый фон плашки
        val basePaint = Paint().apply {
            color = Color.parseColor("#0B0B0D")
            style = Paint.Style.FILL
        }
        canvas.drawRect(rect, basePaint)

        // Линии топографической карты
        val topoPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(45, 190, 185, 175)
            style = Paint.Style.STROKE
            strokeWidth = 2.2f
        }

        val path = Path()
        for (i in -3..8) {
            path.reset()
            val yOffset = rect.top + i * 34f
            path.moveTo(rect.left - 30f, yOffset)
            path.cubicTo(
                rect.left + rect.width() * 0.28f, yOffset - 45f,
                rect.left + rect.width() * 0.62f, yOffset + 55f,
                rect.right + 30f, yOffset - 15f
            )
            canvas.drawPath(path, topoPaint)
        }

        // Замкнутые контуры высот
        val ringCenter1X = rect.left + rect.width() * 0.22f
        val ringCenter1Y = rect.top + rect.height() * 0.32f
        for (r in 1..4) {
            canvas.drawOval(
                ringCenter1X - r * 26f,
                ringCenter1Y - r * 16f,
                ringCenter1X + r * 32f,
                ringCenter1Y + r * 20f,
                topoPaint
            )
        }

        val ringCenter2X = rect.left + rect.width() * 0.80f
        val ringCenter2Y = rect.top + rect.height() * 0.72f
        for (r in 1..4) {
            canvas.drawOval(
                ringCenter2X - r * 30f,
                ringCenter2Y - r * 18f,
                ringCenter2X + r * 24f,
                ringCenter2Y + r * 22f,
                topoPaint
            )
        }

        canvas.restore()
    }

    private fun getMutedBatteryColor(pct: Int): Int {
        val highColor = Color.parseColor("#5A6B32") // Приглушённый оливково-болотный (100%)
        val midColor = Color.parseColor("#8F6D22")  // Тёмная охра / горчичный (50%)
        val lowColor = Color.parseColor("#7A2222")  // Глубокий тёмно-бордовый (0%)

        return if (pct >= 50) {
            val fraction = (pct - 50) / 50f
            blendColors(midColor, highColor, fraction)
        } else {
            val fraction = pct / 50f
            blendColors(lowColor, midColor, fraction)
        }
    }

    private fun blendColors(color1: Int, color2: Int, ratio: Float): Int {
        val inverseRatio = 1f - ratio
        val r = (Color.red(color1) * inverseRatio + Color.red(color2) * ratio).toInt()
        val g = (Color.green(color1) * inverseRatio + Color.green(color2) * ratio).toInt()
        val b = (Color.blue(color1) * inverseRatio + Color.blue(color2) * ratio).toInt()
        return Color.rgb(r, g, b)
    }
}
