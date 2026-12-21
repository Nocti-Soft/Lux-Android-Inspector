package com.noctisoft.layoutmeasurement

import android.content.Context
import android.util.Size

object FloatingPlacementCodec {
    fun encode(placement: FloatingPlacement): String {
        val clean = placement.sanitized()
        return "${clean.xFraction}|${clean.yFraction}|${clean.dockSide.name}"
    }

    fun decode(raw: String?): FloatingPlacement? {
        if (raw.isNullOrBlank()) return null
        val parts = raw.split('|')
        if (parts.size != 3) return null
        val x = parts[0].toFloatOrNull() ?: return null
        val y = parts[1].toFloatOrNull() ?: return null
        val side = runCatching { DockSide.valueOf(parts[2]) }.getOrNull() ?: return null
        return FloatingPlacement(x, y, side).sanitized()
    }
}

class InspectorPlacementStore(context: Context) {
    private val preferences = context.applicationContext.getSharedPreferences(
        "layout_measurement_inspector",
        Context.MODE_PRIVATE,
    )

    internal var panelSize: Size
        get() {
            val default = ColorDetailsPanel.DEFAULT_SIZE_DP
            return Size(preferences.getInt("panel_width_dp", default.width), preferences.getInt("panel_height_dp", default.height))
        }
        set(value) {
            preferences.edit().putInt("panel_width_dp", value.width).putInt("panel_height_dp", value.height).apply()
        }

    fun load(): FloatingPlacement =
        FloatingPlacementCodec.decode(preferences.getString(KEY_PLACEMENT, null))
            ?: FloatingPlacement()

    fun save(placement: FloatingPlacement) {
        preferences.edit()
            .putString(KEY_PLACEMENT, FloatingPlacementCodec.encode(placement))
            .apply()
    }

    private companion object {
        const val KEY_PLACEMENT = "floating_control_placement"
    }
}
