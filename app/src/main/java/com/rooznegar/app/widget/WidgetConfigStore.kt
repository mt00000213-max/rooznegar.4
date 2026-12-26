package com.rooznegar.app.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.view.View
import android.widget.RemoteViews

data class WidgetVisualConfig(
    val bgColorHex: String = "#FAF6F0",
    val bgAlpha: Float = 0.96f,
    val accentColorHex: String = "#B65C40",
    val textColorHex: String = "#221C17",
    val showSubtitle: Boolean = true
) {
    fun bgColorWithAlpha(): Int {
        val base = try { Color.parseColor(bgColorHex) } catch (_: Exception) { Color.parseColor("#FAF6F0") }
        val a = (bgAlpha.coerceIn(0.25f, 1.0f) * 255f).toInt()
        return Color.argb(a, Color.red(base), Color.green(base), Color.blue(base))
    }

    fun accentColor(): Int = try { Color.parseColor(accentColorHex) } catch (_: Exception) { Color.parseColor("#B65C40") }
    fun textColor(): Int = try { Color.parseColor(textColorHex) } catch (_: Exception) { Color.parseColor("#221C17") }
}

object WidgetConfigStore {
    private const val PREF = "rooznegar_widget_cfg"

    fun load(context: Context, appWidgetId: Int): WidgetVisualConfig {
        val sp = context.getSharedPreferences(PREF, Context.MODE_PRIVATE)
        val p = "w_${appWidgetId}_"
        return WidgetVisualConfig(
            bgColorHex = sp.getString(p + "bg", sp.getString("def_bg", "#FAF6F0")) ?: "#FAF6F0",
            bgAlpha = sp.getFloat(p + "alpha", sp.getFloat("def_alpha", 0.96f)),
            accentColorHex = sp.getString(p + "accent", sp.getString("def_accent", "#B65C40")) ?: "#B65C40",
            textColorHex = sp.getString(p + "text", sp.getString("def_text", "#221C17")) ?: "#221C17",
            showSubtitle = sp.getBoolean(p + "sub", sp.getBoolean("def_sub", true))
        )
    }

    fun save(context: Context, appWidgetId: Int, cfg: WidgetVisualConfig) {
        val sp = context.getSharedPreferences(PREF, Context.MODE_PRIVATE)
        val p = "w_${appWidgetId}_"
        sp.edit()
            .putString(p + "bg", cfg.bgColorHex)
            .putFloat(p + "alpha", cfg.bgAlpha)
            .putString(p + "accent", cfg.accentColorHex)
            .putString(p + "text", cfg.textColorHex)
            .putBoolean(p + "sub", cfg.showSubtitle)
            .putString("def_bg", cfg.bgColorHex)
            .putFloat("def_alpha", cfg.bgAlpha)
            .putString("def_accent", cfg.accentColorHex)
            .putString("def_text", cfg.textColorHex)
            .putBoolean("def_sub", cfg.showSubtitle)
            .commit()
    }

    fun applyCommon(
        context: Context,
        views: RemoteViews,
        widgetId: Int,
        rootId: Int,
        settingsBtnId: Int,
        accentTextIds: List<Int> = emptyList(),
        primaryTextIds: List<Int> = emptyList(),
        subtitleIds: List<Int> = emptyList()
    ): WidgetVisualConfig {
        val cfg = load(context, widgetId)
        views.setInt(rootId, "setBackgroundColor", cfg.bgColorWithAlpha())
        accentTextIds.forEach { views.setTextColor(it, cfg.accentColor()) }
        primaryTextIds.forEach { views.setTextColor(it, cfg.textColor()) }
        val subVis = if (cfg.showSubtitle) View.VISIBLE else View.GONE
        subtitleIds.forEach { views.setViewVisibility(it, subVis) }
        views.setInt(settingsBtnId, "setColorFilter", cfg.accentColor())

        val cfgIntent = Intent(context, WidgetConfigActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId)
        }
        val cfgPi = PendingIntent.getActivity(
            context,
            9000 + widgetId,
            cfgIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        views.setOnClickPendingIntent(settingsBtnId, cfgPi)
        return cfg
    }
}
