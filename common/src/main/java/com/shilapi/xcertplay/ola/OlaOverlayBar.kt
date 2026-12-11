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
import android.widget.RelativeLayout
import android.widget.TextView
import com.shilapi.xcertplay.host.R

/**
 * Transparent floating Liquid Glass top bar using OpenDash icons, rendered over the extended
 * CarPlay wallpaper (CarPlay top SafeArea keeps CarPlay UI below this bar).
 */
class OlaOverlayBar(
    context: Context,
    private val onBack: () -> Unit,
    private val onClose: () -> Unit,
    private val onLock: () -> Unit = {},
) : RelativeLayout(context) {

    private val backBtn: FrameLayout
    private val closeBtn: FrameLayout
    private val highBeamBadge: FrameLayout
    private val highBeamIcon: ImageView
    private val lowBeamBadge: FrameLayout
    private val lowBeamIcon: ImageView
    private val sideStandBadge: TextView
    private val lockBtn: FrameLayout
    private val trunkBtn: FrameLayout
    private val trunkIconView: ImageView
    private val trunkWarningBadge: TextView
    private val cruiseBadge: TextView
    private val regenBadge: TextView
    private val hillHoldBadge: TextView
    private val leftIndBadge: FrameLayout
    private val leftIndIcon: ImageView
    private val rightIndBadge: FrameLayout
    private val rightIndIcon: ImageView
    private val speedValueView: TextView
    private val rangeValueView: TextView
    private val modePillView: TextView
    private val batteryFillView: View
    private val batteryValueView: TextView

    private val glass20 = liquidGlassDrawable(dp(20).toFloat())
    private val glass18 = liquidGlassDrawable(dp(18).toFloat())
    private val trunkOpenBg = liquidGlassDrawable(
        radiusPx = dp(20).toFloat(),
        tintColor = 0xD9FF3B30.toInt(),
        borderColor = 0x99FF9B94.toInt(),
    )
    private val highBeamActiveBg = liquidGlassDrawable(dp(18).toFloat(), tintColor = 0xD90A84FF.toInt(), borderColor = 0x80FFFFFF.toInt())
    private val lowBeamActiveBg = liquidGlassDrawable(dp(18).toFloat(), tintColor = 0xD930D158.toInt(), borderColor = 0x80FFFFFF.toInt())
    private val indicatorActiveBg = liquidGlassDrawable(dp(18).toFloat(), tintColor = 0xD9FF9F0A.toInt(), borderColor = 0x80FFFFFF.toInt())
    private val modePillBg = roundedBg(0x24FFFFFF, dp(14).toFloat())
    private val batteryFillBg = roundedBg(0x22FFFFFF, dp(17).toFloat())

    private var lastBoundState: OlaVehicleState? = null
    private var lastTrunkOpen: Boolean? = null
    private var lastModeBg: Int = 0
    private var lastFillColor: Int = 0
    private var lastFillWidth: Int = -1
    private var lastHighBeamActive: Boolean? = null
    private var lastLowBeamActive: Boolean? = null
    private var lastLeftIndActive: Boolean? = null
    private var lastRightIndActive: Boolean? = null

    private val listener: (OlaVehicleState) -> Unit = { state -> bind(state) }

    init {
        setBackgroundColor(Color.TRANSPARENT)
        setPadding(dp(12), dp(6), dp(12), dp(4))

        // Far Left: OpenDash Back button (stationary) + High/Low beam icons (moving) + Side-Stand alert
        val farLeftGroup = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val backIcon = ImageView(context).apply {
            setImageResource(R.drawable.ic_opendash_back)
            setColorFilter(Color.WHITE)
            scaleType = ImageView.ScaleType.FIT_CENTER
        }
        backBtn = FrameLayout(context).apply {
            background = liquidGlassDrawable(dp(20).toFloat())
            elevation = dp(4).toFloat()
            setPadding(dp(9), dp(9), dp(9), dp(9))
            addView(backIcon, FrameLayout.LayoutParams(dp(22), dp(22), Gravity.CENTER))
            setOnClickListener { onBack() }
        }
        farLeftGroup.addView(backBtn, LinearLayout.LayoutParams(dp(40), dp(40)))

        highBeamIcon = ImageView(context).apply {
            setImageResource(R.drawable.ic_opendash_beam_high)
            scaleType = ImageView.ScaleType.FIT_CENTER
        }
        highBeamBadge = createIconGlassPill(highBeamIcon, dp(26), dp(18)).apply { visibility = View.GONE }
        farLeftGroup.addView(highBeamBadge, LinearLayout.LayoutParams(dp(44), dp(36)).apply { marginEnd = dp(6) })

        lowBeamIcon = ImageView(context).apply {
            setImageResource(R.drawable.ic_opendash_beam_low)
            scaleType = ImageView.ScaleType.FIT_CENTER
        }
        lowBeamBadge = createIconGlassPill(lowBeamIcon, dp(26), dp(18)).apply { visibility = View.GONE }
        farLeftGroup.addView(lowBeamBadge, LinearLayout.LayoutParams(dp(44), dp(36)).apply { marginEnd = dp(6) })

        sideStandBadge = createAlertPill("STAND", 0xD9FF3B30.toInt(), Color.WHITE).apply {
            visibility = View.GONE
        }
        farLeftGroup.addView(sideStandBadge, LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, dp(34)).apply { marginStart = dp(6) })
        addView(farLeftGroup, LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT).apply {
            addRule(ALIGN_PARENT_START)
            addRule(CENTER_VERTICAL)
        })

        // Pinned Center Cluster: [ Speed | Range | Mode ] + [ Battery ] — never shifts horizontally
        val centerCluster = LinearLayout(context).apply {
            id = View.generateViewId()
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        // Unified Liquid Glass Telemetry Pill: [ Speed | Range | Mode ]
        speedValueView = createValueText().apply { minWidth = dp(24) }
        rangeValueView = createValueText().apply { minWidth = dp(28) }
        modePillView = TextView(context).apply {
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
            typeface = Typeface.DEFAULT_BOLD
            setPadding(dp(10), dp(3), dp(10), dp(3))
            minWidth = dp(64)
            gravity = Gravity.CENTER
        }

        val telemetryPill = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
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
        centerCluster.addView(telemetryPill, LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, dp(40)).apply {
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
        centerCluster.addView(batteryPill, LinearLayout.LayoutParams(dp(86), dp(40)))
        addView(centerCluster, LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT).apply {
            addRule(CENTER_IN_PARENT)
        })

        // Left-of-center cluster: Lock (Park) / Left Indicator (Moving)
        val leftOfCenter = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL or Gravity.END
        }
        val lockIcon = ImageView(context).apply {
            setImageResource(R.drawable.ic_opendash_lock)
            setColorFilter(0xFFFF9F0A.toInt())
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
        leftOfCenter.addView(lockBtn, LinearLayout.LayoutParams(dp(44), dp(40)))

        leftIndIcon = ImageView(context).apply {
            setImageResource(R.drawable.ic_opendash_turn_left)
            scaleType = ImageView.ScaleType.FIT_CENTER
        }
        leftIndBadge = createIconGlassPill(leftIndIcon, dp(22), dp(16)).apply { visibility = View.GONE }
        leftOfCenter.addView(leftIndBadge, LinearLayout.LayoutParams(dp(40), dp(36)).apply { marginStart = dp(8) })
        addView(leftOfCenter, LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT).apply {
            addRule(START_OF, centerCluster.id)
            addRule(CENTER_VERTICAL)
            marginEnd = dp(10)
        })

        // Right-of-center cluster: Trunk (Park) / Right Indicator + Riding Badges (Moving)
        val rightOfCenter = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL or Gravity.START
        }
        trunkIconView = ImageView(context).apply {
            setImageResource(R.drawable.ic_opendash_trunk_closed)
            setColorFilter(0xFF64B4FF.toInt())
            scaleType = ImageView.ScaleType.FIT_CENTER
        }
        trunkBtn = FrameLayout(context).apply {
            background = liquidGlassDrawable(dp(20).toFloat())
            elevation = dp(4).toFloat()
            setPadding(dp(9), dp(8), dp(9), dp(8))
            addView(trunkIconView, FrameLayout.LayoutParams(dp(24), dp(18), Gravity.CENTER))
            setOnClickListener { OlaVehicleSource.requestTrunkOpen() }
            visibility = View.GONE
        }
        rightOfCenter.addView(trunkBtn, LinearLayout.LayoutParams(dp(44), dp(40)))

        rightIndIcon = ImageView(context).apply {
            setImageResource(R.drawable.ic_opendash_turn_right)
            scaleType = ImageView.ScaleType.FIT_CENTER
        }
        rightIndBadge = createIconGlassPill(rightIndIcon, dp(22), dp(16)).apply { visibility = View.GONE }
        rightOfCenter.addView(rightIndBadge, LinearLayout.LayoutParams(dp(40), dp(36)).apply { marginStart = dp(8) })

        cruiseBadge = createAlertPill("CRUISE", 0xD900C7BE.toInt(), Color.BLACK).apply { visibility = View.GONE }
        rightOfCenter.addView(cruiseBadge, LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, dp(34)).apply { marginStart = dp(6) })

        regenBadge = createAlertPill("REGEN", 0xD930D158.toInt(), Color.BLACK).apply { visibility = View.GONE }
        rightOfCenter.addView(regenBadge, LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, dp(34)).apply { marginStart = dp(6) })

        hillHoldBadge = createAlertPill("HOLD", 0xD9FF9500.toInt(), Color.BLACK).apply { visibility = View.GONE }
        rightOfCenter.addView(hillHoldBadge, LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, dp(34)).apply { marginStart = dp(6) })

        trunkWarningBadge = createAlertPill("TRUNK", 0xE6FF3B30.toInt(), Color.WHITE).apply { visibility = View.GONE }
        rightOfCenter.addView(trunkWarningBadge, LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, dp(34)).apply { marginStart = dp(6) })

        addView(rightOfCenter, LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT).apply {
            addRule(END_OF, centerCluster.id)
            addRule(CENTER_VERTICAL)
            marginStart = dp(10)
        })

        // Far Right: OpenDash Close button (stationary only)
        val closeIcon = ImageView(context).apply {
            setImageResource(R.drawable.ic_opendash_close)
            setColorFilter(0xFFFF453A.toInt())
            scaleType = ImageView.ScaleType.FIT_CENTER
        }
        closeBtn = FrameLayout(context).apply {
            background = liquidGlassDrawable(
                radiusPx = dp(20).toFloat(),
                tintColor = 0x38FF453A,
                borderColor = 0x66FF453A,
            )
            elevation = dp(4).toFloat()
            setPadding(dp(9), dp(9), dp(9), dp(9))
            addView(closeIcon, FrameLayout.LayoutParams(dp(22), dp(22), Gravity.CENTER))
            setOnClickListener { onClose() }
        }
        addView(closeBtn, LayoutParams(dp(40), dp(40)).apply {
            addRule(ALIGN_PARENT_END)
            addRule(CENTER_VERTICAL)
        })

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
        if (state == lastBoundState) return
        lastBoundState = state

        val moving = state.isMoving
        val showParkActions = !moving && state.isParked

        backBtn.visibility = if (moving) View.GONE else View.VISIBLE
        closeBtn.visibility = if (moving) View.GONE else View.VISIBLE
        lockBtn.visibility = if (showParkActions) View.VISIBLE else View.GONE
        trunkBtn.visibility = if (showParkActions) View.VISIBLE else View.GONE
        sideStandBadge.visibility = if (state.sideStandDown) View.VISIBLE else View.GONE

        if (showParkActions) {
            val isOpen = state.trunkOpen == true
            if (lastTrunkOpen != isOpen) {
                lastTrunkOpen = isOpen
                if (isOpen) {
                    trunkIconView.setImageResource(R.drawable.ic_opendash_trunk_open)
                    trunkIconView.setColorFilter(Color.WHITE)
                    trunkBtn.background = trunkOpenBg
                } else {
                    trunkIconView.setImageResource(R.drawable.ic_opendash_trunk_closed)
                    trunkIconView.setColorFilter(0xFF64B4FF.toInt())
                    trunkBtn.background = glass20
                }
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
            val highActive = state.highBeamOn
            if (lastHighBeamActive != highActive) {
                lastHighBeamActive = highActive
                styleIconTelltale(highBeamBadge, highBeamIcon, highActive, highBeamActiveBg, Color.WHITE)
            }
            val lowActive = state.lowBeamOn && !state.highBeamOn
            if (lastLowBeamActive != lowActive) {
                lastLowBeamActive = lowActive
                styleIconTelltale(lowBeamBadge, lowBeamIcon, lowActive, lowBeamActiveBg, Color.BLACK)
            }
            val leftActive = state.leftIndicatorOn
            if (lastLeftIndActive != leftActive) {
                lastLeftIndActive = leftActive
                styleIconTelltale(leftIndBadge, leftIndIcon, leftActive, indicatorActiveBg, Color.BLACK)
            }
            val rightActive = state.rightIndicatorOn
            if (lastRightIndActive != rightActive) {
                lastRightIndActive = rightActive
                styleIconTelltale(rightIndBadge, rightIndIcon, rightActive, indicatorActiveBg, Color.BLACK)
            }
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
            "easy park" -> 0xE6BF5AF2.toInt() to Color.WHITE
            else -> 0x24FFFFFF to 0xFFF2F2F7.toInt()
        }
        modePillView.setTextColor(modeFg)
        if (lastModeBg != modeBg) {
            lastModeBg = modeBg
            modePillBg.setColor(modeBg)
            if (modePillView.background !== modePillBg) {
                modePillView.background = modePillBg
            }
        }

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
            clamped > 25 -> 0xD9FF9500.toInt()
            else -> 0xE6FF3B30.toInt()
        }
        val maxFillWidth = dp(80)
        val fillWidth = if (soc < 0) 0 else ((maxFillWidth * clamped) / 100f).toInt().coerceAtLeast(dp(18))
        if (lastFillWidth != fillWidth) {
            lastFillWidth = fillWidth
            batteryFillView.layoutParams = (batteryFillView.layoutParams as FrameLayout.LayoutParams).apply {
                width = fillWidth
            }
        }
        if (lastFillColor != fillColor) {
            lastFillColor = fillColor
            batteryFillBg.setColor(fillColor)
            if (batteryFillView.background !== batteryFillBg) {
                batteryFillView.background = batteryFillBg
            }
        }
    }

    private fun styleIconTelltale(
        container: FrameLayout,
        icon: ImageView,
        active: Boolean,
        activeDrawable: LayerDrawable,
        activeTint: Int,
    ) {
        if (active) {
            icon.setColorFilter(activeTint)
            container.background = activeDrawable
        } else {
            icon.setColorFilter(0x66FFFFFF)
            container.background = glass18
        }
    }

    private fun createIconGlassPill(icon: ImageView, iconW: Int, iconH: Int): FrameLayout =
        FrameLayout(context).apply {
            background = liquidGlassDrawable(dp(18).toFloat())
            elevation = dp(4).toFloat()
            addView(icon, FrameLayout.LayoutParams(iconW, iconH, Gravity.CENTER))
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
        layoutParams = LinearLayout.LayoutParams(dp(1), dp(16)).apply {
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

    private fun createValueText(): TextView = TextView(context).apply {
        setTextColor(Color.WHITE)
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f)
        typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
        fontFeatureSettings = "tnum"
        gravity = Gravity.END or Gravity.CENTER_VERTICAL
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
