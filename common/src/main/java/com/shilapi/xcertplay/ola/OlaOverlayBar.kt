// SPDX-License-Identifier: GPL-3.0-or-later
package com.shilapi.xcertplay.ola

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView

/**
 * Persistent top status bar rendered above CarPlay on the Ola S1 Pro Gen 1 1280x768 panel.
 *
 * Stationary (!state.isMoving):
 *   Left:   [<-] [STAND if down]
 *   Center: [Lock (Park only)] [Speed] [Range] [Mode] [Battery] [Trunk (Park only, red=open / blue=closed)]
 *   Right:  [X]
 *
 * Moving (state.isMoving — speed > 0 or motor RPM > 80):
 *   Left:   [HI] [LO] [STAND if down]
 *   Center: [<] [Speed] [Range] [Mode] [Battery] [>] [CRUISE] [REGEN] [HOLD] [TRUNK]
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
    private val lockBtn: TextView
    private val trunkBtn: TextView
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
        isClickable = true
        isFocusable = true
        setBackgroundColor(0xFF0A0A0A.toInt())
        setPadding(dp(10), 0, dp(10), 0)

        // Left: Back button (stationary) + High/Low beam telltales (moving) + Side-stand warning
        backBtn = TextView(context).apply {
            text = "\u2190"
            setTextColor(Color.WHITE)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f)
            gravity = Gravity.CENTER
            background = roundedBg(0x14FFFFFF, dp(8).toFloat())
            setOnClickListener { onBack() }
        }
        addView(backBtn, LayoutParams(dp(44), dp(40)))

        highBeamBadge = createTelltaleBadge("HI").apply { visibility = View.GONE }
        addView(highBeamBadge, LayoutParams(dp(38), dp(34)).apply { marginEnd = dp(4) })

        lowBeamBadge = createTelltaleBadge("LO").apply { visibility = View.GONE }
        addView(lowBeamBadge, LayoutParams(dp(38), dp(34)).apply { marginEnd = dp(4) })

        sideStandBadge = createAlertPill("STAND", 0xFFFF3B30.toInt(), Color.WHITE).apply {
            visibility = View.GONE
        }
        addView(sideStandBadge, LayoutParams(LayoutParams.WRAP_CONTENT, dp(34)).apply { marginStart = dp(4) })

        // Center cluster
        val centerGroup = LinearLayout(context).apply {
            orientation = HORIZONTAL
            gravity = Gravity.CENTER
        }

        lockBtn = createActionButton("\uD83D\uDD12 Lock", 0x26FF9500, 0xFFFF9500.toInt()) {
            OlaVehicleSource.requestLock()
            onLock()
        }.apply { visibility = View.GONE }
        centerGroup.addView(lockBtn, LayoutParams(LayoutParams.WRAP_CONTENT, dp(34)).apply {
            marginEnd = dp(8)
        })

        leftIndBadge = createTelltaleBadge("\u25C0").apply { visibility = View.GONE }
        centerGroup.addView(leftIndBadge, LayoutParams(dp(36), dp(34)).apply {
            marginEnd = dp(8)
        })

        speedValueView = createValueText()
        centerGroup.addView(createMetricChip(speedValueView, "km/h"))

        rangeValueView = createValueText()
        centerGroup.addView(createMetricChip(rangeValueView, "km"))

        modePillView = TextView(context).apply {
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
            typeface = Typeface.DEFAULT_BOLD
            setPadding(dp(10), dp(4), dp(10), dp(4))
            gravity = Gravity.CENTER
        }
        val modeContainer = LinearLayout(context).apply {
            orientation = HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = roundedBg(0x0FFFFFFF, dp(7).toFloat())
            setPadding(dp(8), dp(4), dp(8), dp(4))
            addView(modePillView)
        }
        centerGroup.addView(modeContainer, LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT).apply {
            marginEnd = dp(6)
        })

        batteryFillView = View(context)
        val batteryTrack = FrameLayout(context).apply {
            background = GradientDrawable().apply {
                setColor(Color.TRANSPARENT)
                setStroke(dp(1), 0x8CFFFFFF.toInt())
                cornerRadius = dp(2).toFloat()
            }
            setPadding(dp(2), dp(2), dp(2), dp(2))
            addView(batteryFillView, FrameLayout.LayoutParams(0, FrameLayout.LayoutParams.MATCH_PARENT))
        }
        batteryValueView = createValueText()
        val batteryChip = LinearLayout(context).apply {
            orientation = HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = roundedBg(0x0FFFFFFF, dp(7).toFloat())
            setPadding(dp(10), dp(5), dp(10), dp(5))
            addView(batteryTrack, LayoutParams(dp(24), dp(12)).apply { marginEnd = dp(6) })
            addView(batteryValueView)
            addView(createUnitText("%"))
        }
        centerGroup.addView(batteryChip, LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT))

        trunkBtn = createActionButton("Trunk", 0x2664B4FF, 0xFF64B4FF.toInt()) {
            OlaVehicleSource.requestTrunkOpen()
        }.apply { visibility = View.GONE }
        centerGroup.addView(trunkBtn, LayoutParams(LayoutParams.WRAP_CONTENT, dp(34)).apply {
            marginStart = dp(8)
        })

        rightIndBadge = createTelltaleBadge("\u25B6").apply { visibility = View.GONE }
        centerGroup.addView(rightIndBadge, LayoutParams(dp(36), dp(34)).apply {
            marginStart = dp(8)
        })

        cruiseBadge = createAlertPill("CRUISE", 0xFF00C7BE.toInt(), Color.BLACK).apply {
            visibility = View.GONE
        }
        centerGroup.addView(cruiseBadge, LayoutParams(LayoutParams.WRAP_CONTENT, dp(34)).apply {
            marginStart = dp(6)
        })

        regenBadge = createAlertPill("REGEN", 0xFF30D158.toInt(), Color.BLACK).apply {
            visibility = View.GONE
        }
        centerGroup.addView(regenBadge, LayoutParams(LayoutParams.WRAP_CONTENT, dp(34)).apply {
            marginStart = dp(6)
        })

        hillHoldBadge = createAlertPill("HOLD", 0xFFFF9500.toInt(), Color.BLACK).apply {
            visibility = View.GONE
        }
        centerGroup.addView(hillHoldBadge, LayoutParams(LayoutParams.WRAP_CONTENT, dp(34)).apply {
            marginStart = dp(6)
        })

        trunkWarningBadge = createAlertPill("TRUNK", 0xFFFF3B30.toInt(), Color.WHITE).apply {
            visibility = View.GONE
        }
        centerGroup.addView(trunkWarningBadge, LayoutParams(LayoutParams.WRAP_CONTENT, dp(34)).apply {
            marginStart = dp(6)
        })

        addView(centerGroup, LayoutParams(0, LayoutParams.MATCH_PARENT, 1f))

        // Right: Close button (stationary only)
        closeBtn = TextView(context).apply {
            text = "\u2715"
            setTextColor(0xFFFF3B30.toInt())
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f)
            gravity = Gravity.CENTER
            background = roundedBg(0x24FF3B30, dp(8).toFloat())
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

        // Stationary controls
        backBtn.visibility = if (moving) View.GONE else View.VISIBLE
        closeBtn.visibility = if (moving) View.GONE else View.VISIBLE
        lockBtn.visibility = if (showParkActions) View.VISIBLE else View.GONE
        trunkBtn.visibility = if (showParkActions) View.VISIBLE else View.GONE

        // Side-stand warning visible whenever stand is down
        sideStandBadge.visibility = if (state.sideStandDown) View.VISIBLE else View.GONE

        if (showParkActions) {
            if (state.trunkOpen == true) {
                trunkBtn.text = "Trunk Open"
                trunkBtn.setTextColor(Color.WHITE)
                trunkBtn.background = roundedBg(0xFFFF3B30.toInt(), dp(7).toFloat())
            } else {
                trunkBtn.text = "Trunk"
                trunkBtn.setTextColor(0xFF64B4FF.toInt())
                trunkBtn.background = roundedBg(0x2664B4FF, dp(7).toFloat())
            }
        }

        // Moving telltales (only while moving / not in Park)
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
            styleTelltale(highBeamBadge, state.highBeamOn, 0xFF0A84FF.toInt(), Color.WHITE)
            styleTelltale(lowBeamBadge, state.lowBeamOn, 0xFF30D158.toInt(), Color.BLACK)
            styleTelltale(leftIndBadge, state.leftIndicatorOn, 0xFF30D158.toInt(), Color.BLACK)
            styleTelltale(rightIndBadge, state.rightIndicatorOn, 0xFF30D158.toInt(), Color.BLACK)
        }

        speedValueView.text = if (state.speedKmh >= 0) state.speedKmh.toString() else "--"
        rangeValueView.text = if (state.rangeKm >= 0) state.rangeKm.toString() else "--"

        val modeText = state.driveMode
        modePillView.text = modeText
        val (modeBg, modeFg) = when (modeText.lowercase()) {
            "eco" -> 0x264CD964 to 0xFF4CD964.toInt()
            "normal" -> 0x2664B4FF to 0xFF64B4FF.toInt()
            "sport" -> 0x2EFF9500 to 0xFFFF9500.toInt()
            "hyper" -> 0x2EFF3B30 to 0xFFFF3B30.toInt()
            "reverse" -> 0xFFFF375F.toInt() to Color.WHITE
            "easy park" -> 0xFFBF5AF2.toInt() to Color.WHITE
            else -> 0x1FFFFFFF to 0xFFD0D0D0.toInt()
        }
        modePillView.setTextColor(modeFg)
        modePillView.background = roundedBg(modeBg, dp(5).toFloat())

        val soc = state.socPct
        batteryValueView.text = when {
            soc < 0 -> "--"
            state.isCharging -> "$soc\u26A1"
            else -> soc.toString()
        }
        val clamped = soc.coerceIn(0, 100)
        val fillColor = when {
            soc < 0 -> 0x55FFFFFF
            clamped > 50 -> 0xFF4CD964.toInt()
            clamped > 20 -> 0xFFFF9500.toInt()
            else -> 0xFFFF3B30.toInt()
        }
        val maxFillWidth = dp(20)
        val fillWidth = if (soc < 0) 0 else ((maxFillWidth * clamped) / 100f).toInt().coerceAtLeast(dp(2))
        batteryFillView.layoutParams = (batteryFillView.layoutParams as FrameLayout.LayoutParams).apply {
            width = fillWidth
        }
        batteryFillView.background = roundedBg(fillColor, dp(1).toFloat())
    }

    private fun styleTelltale(view: TextView, active: Boolean, activeBg: Int, activeFg: Int) {
        if (active) {
            view.setTextColor(activeFg)
            view.background = roundedBg(activeBg, dp(7).toFloat())
        } else {
            view.setTextColor(0x44FFFFFF)
            view.background = roundedBg(0x0AFFFFFF, dp(7).toFloat())
        }
    }

    private fun createAlertPill(label: String, bgColor: Int, fgColor: Int): TextView =
        TextView(context).apply {
            text = label
            setTextColor(fgColor)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setPadding(dp(9), 0, dp(9), 0)
            background = roundedBg(bgColor, dp(7).toFloat())
        }

    private fun createTelltaleBadge(label: String): TextView = TextView(context).apply {
        text = label
        setTextColor(0x44FFFFFF)
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
        typeface = Typeface.DEFAULT_BOLD
        gravity = Gravity.CENTER
        background = roundedBg(0x0AFFFFFF, dp(7).toFloat())
    }

    private fun createActionButton(
        label: String,
        bgColor: Int,
        fgColor: Int,
        onClick: () -> Unit,
    ): TextView = TextView(context).apply {
        text = label
        setTextColor(fgColor)
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
        typeface = Typeface.DEFAULT_BOLD
        gravity = Gravity.CENTER
        setPadding(dp(12), 0, dp(12), 0)
        background = roundedBg(bgColor, dp(7).toFloat())
        setOnClickListener { onClick() }
    }

    private fun createMetricChip(valueView: TextView, unit: String): LinearLayout =
        LinearLayout(context).apply {
            orientation = HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = roundedBg(0x0FFFFFFF, dp(7).toFloat())
            setPadding(dp(10), dp(5), dp(10), dp(5))
            addView(valueView)
            addView(createUnitText(unit))
            layoutParams = LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT).apply {
                marginEnd = dp(6)
            }
        }

    private fun createValueText(): TextView = TextView(context).apply {
        setTextColor(Color.WHITE)
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f)
        typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
        setPadding(0, 0, dp(4), 0)
    }

    private fun createUnitText(unit: String): TextView = TextView(context).apply {
        text = unit
        setTextColor(0x73FFFFFF)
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
