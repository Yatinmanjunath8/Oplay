// SPDX-License-Identifier: GPL-3.0-or-later
package com.shilapi.xcertplay.ola

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.LayerDrawable
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import com.shilapi.xcertplay.host.R

/**
 * Transparent floating Liquid Glass top bar rendered over the extended CarPlay wallpaper.
 * CarPlay's top SafeArea inset keeps interactive CarPlay controls safely below this bar.
 *
 * Stationary (!state.isMoving):
 *   Left:   [(<-)] [STAND if down]
 *   Center: [(Lock)] [Speed | Range | Mode] [Battery %] [(Trunk)]
 *   Right:  [(X)]
 *
 * Moving (state.isMoving):
 *   Left:   [HI] [LO] [STAND if down]
 *   Center: [<] [Speed | Range | Mode] [Battery %] [>] [CRUISE] [REGEN] [HOLD] [TRUNK]
 *   Right:  (Close hidden)
 */
class OlaOverlayBar(
    context: Context,
    private val onBack: () -> Unit,
    private val onClose: () -> Unit,
    private val onLock: () -> Unit = {},
) : LinearLayout(context) {

    private val backBtn: TextView
    private val closeBtn: TextView
    private val highBeamBadge: TextView
    private val lowBeamBadge: TextView
    private val sideStandBadge: TextView
    private val lockBtn: FrameLayout
    private val trunkBtn: FrameLayout
    private val trunkIconView: ImageView
    private val trunkWarningBadge: TextView
    private val cruiseBadge: TextView
    private val regenBadge: TextView
    private val hillHoldBadge: TextView
    private val leftIndBadge: TextView
    private val rightIndBadge: TextView
    private val speedValueView: TextView
    private val rangeValueView: TextView
    private val modePillView: TextView
    private val batteryFillView: View
    private val batteryValueView: TextView

    private val listener: (OlaVehicleState) -> Unit = { state -> bind(state) }

    init {
        orientation = HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        setBackgroundColor(Color.TRANSPARENT)
        setPadding(dp(12), dp(6), dp(12), dp(4))

        // Left: Liquid Glass Back button + Beam telltales + Side-Stand alert
        backBtn = TextView(context).apply {
            text = "\u2190"
            setTextColor(Color.WHITE)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 19f)
            gravity = Gravity.CENTER
            background = liquidGlassDrawable(dp(20).toFloat())
            elevation = dp(4).toFloat()
            setOnClickListener { onBack() }
        }
        addView(backBtn, LayoutParams(dp(40), dp(40)))

        highBeamBadge = createGlassBadge("HI").apply { visibility = View.GONE }
        addView(highBeamBadge, LayoutParams(dp(40), dp(36)).apply { marginEnd = dp(6) })

        lowBeamBadge = createGlassBadge("LO").apply { visibility = View.GONE }
        addView(lowBeamBadge, LayoutParams(dp(40), dp(36)).apply { marginEnd = dp(6) })

        sideStandBadge = createAlertPill("STAND", 0xD9FF3B30.toInt(), Color.WHITE).apply {
            visibility = View.GONE
        }
        addView(sideStandBadge, LayoutParams(LayoutParams.WRAP_CONTENT, dp(34)).apply { marginStart = dp(6) })

        // Center floating Liquid Glass cluster
        val centerGroup = LinearLayout(context).apply {
            orientation = HORIZONTAL
            gravity = Gravity.CENTER
        }

        // Lock icon pill (Park only)
        val lockIcon = ImageView(context).apply {
            setImageResource(R.drawable.ic_ola_lock)
            scaleType = ImageView.ScaleType.FIT_CENTER
        }
        lockBtn = FrameLayout(context).apply {
            background = liquidGlassDrawable(dp(20).toFloat())
            elevation = dp(4).toFloat()
            setPadding(dp(10), dp(8), dp(10), dp(8))
            addView(lockIcon, FrameLayout.LayoutParams(dp(22), dp(22), Gravity.CENTER))
            setOnClickListener {
                OlaVehicleSource.requestLock()
                onLock()
            }
            visibility = View.GONE
        }
        centerGroup.addView(lockBtn, LayoutParams(dp(44), dp(40)).apply { marginEnd = dp(10) })

        leftIndBadge = createGlassBadge("\u25C0").apply { visibility = View.GONE }
        centerGroup.addView(leftIndBadge, LayoutParams(dp(38), dp(36)).apply { marginEnd = dp(8) })

        // Unified Liquid Glass Telemetry Pill: [ Speed | Range | Mode ]
        speedValueView = createValueText()
        rangeValueView = createValueText()
        modePillView = TextView(context).apply {
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
            typeface = Typeface.DEFAULT_BOLD
            setPadding(dp(10), dp(3), dp(10), dp(3))
            gravity = Gravity.CENTER
        }

        val telemetryPill = LinearLayout(context).apply {
            orientation = HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            isClickable = true
            background = liquidGlassDrawable(dp(20).toFloat())
            elevation = dp(4).toFloat()
            setPadding(dp(14), 0, dp(10), 0)

            addView(speedValueView)
            addView(createUnitText("km/h"))
            addView(createGlassDivider())
            addView(rangeValueView)
            addView(createUnitText("km"))
            addView(createGlassDivider())
            addView(modePillView)
        }
        centerGroup.addView(telemetryPill, LayoutParams(LayoutParams.WRAP_CONTENT, dp(40)).apply {
            marginEnd = dp(10)
        })

        // Separate Liquid Glass Battery Pill with fill + percentage inside
        batteryFillView = View(context)
        batteryValueView = TextView(context).apply {
            setTextColor(Color.WHITE)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
            gravity = Gravity.CENTER
            setShadowLayer(4f, 0f, 1f, 0xAA000000.toInt())
        }
        val batteryPill = FrameLayout(context).apply {
            isClickable = true
            background = liquidGlassDrawable(dp(20).toFloat())
            elevation = dp(4).toFloat()
            setPadding(dp(3), dp(3), dp(3), dp(3))
            addView(batteryFillView, FrameLayout.LayoutParams(0, FrameLayout.LayoutParams.MATCH_PARENT, Gravity.START))
            addView(batteryValueView, FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT))
        }
        centerGroup.addView(batteryPill, LayoutParams(dp(86), dp(40)))

        // Trunk icon pill (Park only)
        trunkIconView = ImageView(context).apply {
            setImageResource(R.drawable.ic_ola_trunk_closed)
            scaleType = ImageView.ScaleType.FIT_CENTER
        }
        trunkBtn = FrameLayout(context).apply {
            background = liquidGlassDrawable(dp(20).toFloat())
            elevation = dp(4).toFloat()
            setPadding(dp(10), dp(8), dp(10), dp(8))
            addView(trunkIconView, FrameLayout.LayoutParams(dp(24), dp(24), Gravity.CENTER))
            setOnClickListener { OlaVehicleSource.requestTrunkOpen() }
            visibility = View.GONE
        }
        centerGroup.addView(trunkBtn, LayoutParams(dp(44), dp(40)).apply { marginStart = dp(10) })

        rightIndBadge = createGlassBadge("\u25B6").apply { visibility = View.GONE }
        centerGroup.addView(rightIndBadge, LayoutParams(dp(38), dp(36)).apply { marginStart = dp(8) })

        cruiseBadge = createAlertPill("CRUISE", 0xD900C7BE.toInt(), Color.BLACK).apply { visibility = View.GONE }
        centerGroup.addView(cruiseBadge, LayoutParams(LayoutParams.WRAP_CONTENT, dp(34)).apply { marginStart = dp(6) })

        regenBadge = createAlertPill("REGEN", 0xD930D158.toInt(), Color.BLACK).apply { visibility = View.GONE }
        centerGroup.addView(regenBadge, LayoutParams(LayoutParams.WRAP_CONTENT, dp(34)).apply { marginStart = dp(6) })

        hillHoldBadge = createAlertPill("HOLD", 0xD9FF9500.toInt(), Color.BLACK).apply { visibility = View.GONE }
        centerGroup.addView(hillHoldBadge, LayoutParams(LayoutParams.WRAP_CONTENT, dp(34)).apply { marginStart = dp(6) })

        trunkWarningBadge = createAlertPill("TRUNK", 0xE6FF3B30.toInt(), Color.WHITE).apply { visibility = View.GONE }
        centerGroup.addView(trunkWarningBadge, LayoutParams(LayoutParams.WRAP_CONTENT, dp(34)).apply { marginStart = dp(6) })

        addView(centerGroup, LayoutParams(0, LayoutParams.MATCH_PARENT, 1f))

        // Right: Liquid Glass Close button (stationary only)
        closeBtn = TextView(context).apply {
            text = "\u2715"
            setTextColor(0xFFFF453A.toInt())
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 17f)
            gravity = Gravity.CENTER
            background = liquidGlassDrawable(
                radiusPx = dp(20).toFloat(),
                tintColor = 0x38FF453A,
                borderColor = 0x66FF453A,
            )
            elevation = dp(4).toFloat()
            setOnClickListener { onClose() }
        }
        addView(closeBtn, LayoutParams(dp(40), dp(40)))

        bind(OlaVehicleSource.currentState)
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        OlaVehicleSource.addListener(listener)
    }

    override fun onDetachedFromWindow() {
        OlaVehicleSource.removeListener(listener)
        super.onDetachedFromWindow()
    }

    private fun bind(state: OlaVehicleState) {
        val moving = state.isMoving
        val showParkActions = !moving && state.isParked

        backBtn.visibility = if (moving) View.GONE else View.VISIBLE
        closeBtn.visibility = if (moving) View.GONE else View.VISIBLE
        lockBtn.visibility = if (showParkActions) View.VISIBLE else View.GONE
        trunkBtn.visibility = if (showParkActions) View.VISIBLE else View.GONE
        sideStandBadge.visibility = if (state.sideStandDown) View.VISIBLE else View.GONE

        if (showParkActions) {
            if (state.trunkOpen == true) {
                trunkIconView.setImageResource(R.drawable.ic_ola_trunk_open)
                trunkBtn.background = liquidGlassDrawable(
                    radiusPx = dp(20).toFloat(),
                    tintColor = 0xD9FF3B30.toInt(),
                    borderColor = 0x99FF9B94.toInt(),
                )
            } else {
                trunkIconView.setImageResource(R.drawable.ic_ola_trunk_closed)
                trunkBtn.background = liquidGlassDrawable(dp(20).toFloat())
            }
        }

        val showDriveTelltales = moving && !state.isParked
        highBeamBadge.visibility = if (showDriveTelltales) View.VISIBLE else View.GONE
        lowBeamBadge.visibility = if (showDriveTelltales) View.VISIBLE else View.GONE
        leftIndBadge.visibility = if (showDriveTelltales) View.VISIBLE else View.GONE
        rightIndBadge.visibility = if (showDriveTelltales) View.VISIBLE else View.GONE
        trunkWarningBadge.visibility =
            if (showDriveTelltales && state.trunkOpen == true) View.VISIBLE else View.GONE
        cruiseBadge.visibility = if (!state.isParked && state.cruiseEngaged) View.VISIBLE else View.GONE
        regenBadge.visibility = if (showDriveTelltales && state.regenActive) View.VISIBLE else View.GONE
        hillHoldBadge.visibility = if (!state.isParked && state.hillHoldActive) View.VISIBLE else View.GONE

        if (showDriveTelltales) {
            styleTelltale(highBeamBadge, state.highBeamOn, 0xD90A84FF.toInt(), Color.WHITE)
            styleTelltale(lowBeamBadge, state.lowBeamOn, 0xD930D158.toInt(), Color.BLACK)
            styleTelltale(leftIndBadge, state.leftIndicatorOn, 0xD930D158.toInt(), Color.BLACK)
            styleTelltale(rightIndBadge, state.rightIndicatorOn, 0xD930D158.toInt(), Color.BLACK)
        }

        speedValueView.text = if (state.speedKmh >= 0) state.speedKmh.toString() else "--"
        rangeValueView.text = if (state.rangeKm >= 0) state.rangeKm.toString() else "--"

        val modeText = state.driveMode
        modePillView.text = modeText
        val (modeBg, modeFg) = when (modeText.lowercase()) {
            "eco" -> 0x334CD964 to 0xFF4CD964.toInt()
            "normal" -> 0x3864B4FF to 0xFF70BDFF.toInt()
            "sport" -> 0x40FF9500 to 0xFFFFB340.toInt()
            "hyper" -> 0x48FF3B30 to 0xFFFF6961.toInt()
            "reverse" -> 0xE6FF375F.toInt() to Color.WHITE
            "easy park" -> 0xE6BF5AF2.toInt() to Color.WHITE
            else -> 0x24FFFFFF to 0xFFF2F2F7.toInt()
        }
        modePillView.setTextColor(modeFg)
        modePillView.background = roundedBg(modeBg, dp(14).toFloat())

        // Battery pill with percentage inside
        val soc = state.socPct
        batteryValueView.text = when {
            soc < 0 -> "--%"
            state.isCharging -> "$soc%\u26A1"
            else -> "$soc%"
        }
        val clamped = soc.coerceIn(0, 100)
        val fillColor = when {
            soc < 0 -> 0x22FFFFFF
            clamped > 50 -> 0xCC30D158.toInt()
            clamped > 20 -> 0xD9FF9500.toInt()
            else -> 0xE6FF3B30.toInt()
        }
        val maxFillWidth = dp(80)
        val fillWidth = if (soc < 0) 0 else ((maxFillWidth * clamped) / 100f).toInt().coerceAtLeast(dp(18))
        batteryFillView.layoutParams = (batteryFillView.layoutParams as FrameLayout.LayoutParams).apply {
            width = fillWidth
        }
        batteryFillView.background = roundedBg(fillColor, dp(17).toFloat())
    }

    private fun styleTelltale(view: TextView, active: Boolean, activeBg: Int, activeFg: Int) {
        if (active) {
            view.setTextColor(activeFg)
            view.background = liquidGlassDrawable(dp(18).toFloat(), tintColor = activeBg, borderColor = 0x80FFFFFF.toInt())
        } else {
            view.setTextColor(0x66FFFFFF)
            view.background = liquidGlassDrawable(dp(18).toFloat())
        }
    }

    private fun liquidGlassDrawable(
        radiusPx: Float,
        tintColor: Int = 0x66161820,
        borderColor: Int = 0x4DFFFFFF,
    ): LayerDrawable {
        val base = GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            intArrayOf(tintColor, (tintColor and 0x00FFFFFF) or 0x44000000),
        ).apply {
            cornerRadius = radiusPx
        }
        val sheen = GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            intArrayOf(0x33FFFFFF, 0x08FFFFFF, 0x00FFFFFF),
        ).apply {
            cornerRadius = radiusPx
            setStroke(dp(1), borderColor)
        }
        return LayerDrawable(arrayOf(base, sheen))
    }

    private fun createGlassDivider(): View = View(context).apply {
        setBackgroundColor(0x38FFFFFF)
        layoutParams = LayoutParams(dp(1), dp(16)).apply {
            marginStart = dp(10)
            marginEnd = dp(10)
        }
    }

    private fun createAlertPill(label: String, bgColor: Int, fgColor: Int): TextView =
        TextView(context).apply {
            text = label
            setTextColor(fgColor)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setPadding(dp(10), 0, dp(10), 0)
            background = liquidGlassDrawable(dp(17).toFloat(), tintColor = bgColor, borderColor = 0x66FFFFFF)
            elevation = dp(4).toFloat()
        }

    private fun createGlassBadge(label: String): TextView = TextView(context).apply {
        text = label
        setTextColor(0x66FFFFFF)
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
        typeface = Typeface.DEFAULT_BOLD
        gravity = Gravity.CENTER
        background = liquidGlassDrawable(dp(18).toFloat())
        elevation = dp(4).toFloat()
    }

    private fun createValueText(): TextView = TextView(context).apply {
        setTextColor(Color.WHITE)
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f)
        typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
        setPadding(0, 0, dp(4), 0)
    }

    private fun createUnitText(unit: String): TextView = TextView(context).apply {
        text = unit
        setTextColor(0x99FFFFFF.toInt())
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f)
    }

    private fun roundedBg(color: Int, radiusPx: Float): GradientDrawable =
        GradientDrawable().apply {
            setColor(color)
            cornerRadius = radiusPx
        }

    private fun dp(value: Int): Int =
        TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            value.toFloat(),
            resources.displayMetrics,
        ).toInt()
}
