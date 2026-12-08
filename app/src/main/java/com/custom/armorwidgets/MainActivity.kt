package com.custom.armorwidgets

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(48, 48, 48, 48)
        }

        val title = TextView(this).apply {
            text = "Armor Widgets"
            textSize = 24f
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 32)
        }

        val btn = Button(this).apply {
            text = "Добавить Бронечасы на экран"
            setOnClickListener {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    val appWidgetManager = getSystemService(AppWidgetManager::class.java)
                    val myProvider = ComponentName(this@MainActivity, ArmorClockWidget::class.java)
                    if (appWidgetManager.isRequestPinAppWidgetSupported) {
                        appWidgetManager.requestPinAppWidget(myProvider, null, null)
                    } else {
                        Toast.makeText(this@MainActivity, "Теперь виджет доступен в меню рабочего стола!", Toast.LENGTH_LONG).show()
                    }
                }
            }
        }

        layout.addView(title)
        layout.addView(btn)
        setContentView(layout)
    }
}
