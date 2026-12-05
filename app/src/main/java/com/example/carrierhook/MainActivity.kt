
package com.example.carrierhook

import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import android.view.WindowManager
import android.view.animation.DecelerateInterpolator
import android.widget.*

class MainActivity : Activity() {

    private lateinit var homeView: View
    private lateinit var aboutView: View

    private lateinit var navContainer: FrameLayout
    private lateinit var navIndicator: View
    private lateinit var navHome: LinearLayout
    private lateinit var navAbout: LinearLayout

    private var density = 1f
    private var selectedIndex = 0

    private var dragging = false
    private var downRawX = 0f
    private var startTranslationX = 0f
    private var activeItem = 0

    private val handler = Handler(Looper.getMainLooper())
    private var longPressRunnable: Runnable? = null

    private val cream = Color.parseColor("#F5F3EF")
    private val blue = Color.parseColor("#438FE5")
    private val gray = Color.parseColor("#858585")

    private fun dp(value: Int): Int {
        return (value * density).toInt()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        density = resources.displayMetrics.density

        window.setSoftInputMode(
            WindowManager.LayoutParams.SOFT_INPUT_ADJUST_NOTHING
        )

        window.statusBarColor = cream
        window.navigationBarColor = cream

        window.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or
            View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR

        val root = FrameLayout(this).apply {
            setBackgroundColor(cream)
        }

        homeView = createHomeView()

        aboutView = createAboutView().apply {
            visibility = View.GONE
        }

        root.addView(homeView)
        root.addView(aboutView)

        createNavigation()

        root.addView(navContainer)

        setContentView(root)
    }

    // =====================================
    // 玻璃背景
    // =====================================

    private fun rounded(
        color: Int,
        radius: Int,
        strokeColor: Int? = null
    ): GradientDrawable {

        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()

            if (strokeColor != null) {
                setStroke(dp(1), strokeColor)
            }
        }
    }

    private fun glassBackground(
        radius: Int = 30
    ): GradientDrawable {

        return GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            intArrayOf(
                Color.argb(238, 255, 255, 255),
                Color.argb(195, 247, 250, 255),
                Color.argb(220, 255, 255, 255)
            )
        ).apply {

            cornerRadius = dp(radius).toFloat()

            setStroke(
                dp(1),
                Color.argb(225, 255, 255, 255)
            )
        }
    }

    private fun glassCardBackground(): GradientDrawable {

        return GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            intArrayOf(
                Color.argb(235, 255, 255, 255),
                Color.argb(205, 249, 251, 255),
                Color.argb(225, 255, 255, 255)
            )
        ).apply {

            cornerRadius = dp(25).toFloat()

            setStroke(
                dp(1),
                Color.argb(210, 255, 255, 255)
            )
        }
    }

    private fun indicatorBackground(): GradientDrawable {

        return GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            intArrayOf(
                Color.argb(245, 255, 255, 255),
                Color.argb(205, 229, 241, 255),
                Color.argb(225, 245, 250, 255)
            )
        ).apply {

            cornerRadius = dp(35).toFloat()

            setStroke(
                dp(1),
                Color.argb(245, 255, 255, 255)
            )
        }
    }

    // =====================================
    // 自定义首页房子图标
    // =====================================

    private class HouseDrawable(
        private var iconColor: Int
    ) : Drawable() {

        private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 2.2f
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }

        override fun draw(canvas: Canvas) {

            val w = bounds.width().toFloat()
            val h = bounds.height().toFloat()

            val left = bounds.left.toFloat()
            val top = bounds.top.toFloat()

            canvas.save()
            canvas.translate(left, top)

            paint.color = iconColor

            val roof = Path().apply {
                moveTo(w * 0.12f, h * 0.47f)
                lineTo(w * 0.5f, h * 0.13f)
                lineTo(w * 0.88f, h * 0.47f)
            }

            canvas.drawPath(roof, paint)

            val body = Path().apply {
                moveTo(w * 0.23f, h * 0.40f)
                lineTo(w * 0.23f, h * 0.88f)
                lineTo(w * 0.77f, h * 0.88f)
                lineTo(w * 0.77f, h * 0.40f)
            }

            canvas.drawPath(body, paint)

            canvas.drawLine(
                w * 0.43f,
                h * 0.88f,
                w * 0.43f,
                h * 0.62f,
                paint
            )

            canvas.drawLine(
                w * 0.43f,
                h * 0.62f,
                w * 0.57f,
                h * 0.62f,
                paint
            )

            canvas.drawLine(
                w * 0.57f,
                h * 0.62f,
                w * 0.57f,
                h * 0.88f,
                paint
            )

            canvas.restore()
        }

        fun setIconColor(color: Int) {
            iconColor = color
            invalidateSelf()
        }

        override fun setAlpha(alpha: Int) {
            paint.alpha = alpha
            invalidateSelf()
        }

        override fun setColorFilter(
            colorFilter: android.graphics.ColorFilter?
        ) {
            paint.colorFilter = colorFilter
            invalidateSelf()
        }

        @Deprecated("Deprecated in Android")
        override fun getOpacity(): Int {
            return PixelFormat.TRANSLUCENT
        }
    }

    // =====================================
    // 创建导航栏
    // =====================================

    private fun createNavigation() {

        navContainer = FrameLayout(this).apply {

            background = glassBackground(40)

            elevation = dp(18).toFloat()

            clipChildren = false
            clipToPadding = false

            layoutParams = FrameLayout.LayoutParams(
                dp(240),
                dp(68)
            ).apply {
                gravity = Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL
                bottomMargin = dp(28)
            }
        }

        // 滑动玻璃胶囊
        navIndicator = View(this).apply {

            background = indicatorBackground()

            elevation = dp(2).toFloat()
        }

        navContainer.addView(navIndicator)

        // 两个导航项目
        val navItems = LinearLayout(this).apply {

            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }

        navHome = createNavItem("首页", true)
        navAbout = createNavItem("关于", false)

        navItems.addView(
            navHome,
            LinearLayout.LayoutParams(0, -1, 1f)
        )

        navItems.addView(
            navAbout,
            LinearLayout.LayoutParams(0, -1, 1f)
        )

        navContainer.addView(navItems)

        // 设置选中胶囊大小
        navContainer.post {

            navIndicator.layoutParams =
                FrameLayout.LayoutParams(
                    navContainer.width / 2,
                    navContainer.height
                )

            navIndicator.requestLayout()
            navIndicator.translationX = 0f
        }

        // 安装长按拖动事件
        installDragListener(navHome, 0)
        installDragListener(navAbout, 1)
    }

    // =====================================
    // 创建导航项目
    // =====================================

    private fun createNavItem(
        title: String,
        selected: Boolean
    ): LinearLayout {

        return LinearLayout(this).apply {

            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER

            isClickable = true
            isFocusable = true

            val icon = ImageView(this@MainActivity).apply {

                if (title == "首页") {

                    setImageDrawable(
                        HouseDrawable(
                            if (selected) blue else gray
                        )
                    )

                } else {

                    setImageResource(
                        android.R.drawable.ic_dialog_info
                    )

                    setColorFilter(
                        if (selected) blue else gray
                    )
                }

                layoutParams = LinearLayout.LayoutParams(
                    dp(23),
                    dp(23)
                )
            }

            val label = TextView(this@MainActivity).apply {

                text = title
                textSize = 12f

                setTextColor(
                    if (selected) blue else gray
                )

                gravity = Gravity.CENTER

                setPadding(
                    0,
                    dp(3),
                    0,
                    0
                )
            }

            addView(icon)
            addView(label)
        }
    }

    // =====================================
    // 长按左右拖动
    // =====================================

    private fun installDragListener(
        item: View,
        itemIndex: Int
    ) {

        item.setOnTouchListener { _, event ->

            when (event.action) {

                MotionEvent.ACTION_DOWN -> {

                    activeItem = itemIndex
                    dragging = false

                    downRawX = event.rawX

                    startTranslationX =
                        navIndicator.translationX

                    longPressRunnable?.let {
                        handler.removeCallbacks(it)
                    }

                    longPressRunnable = Runnable {

                        dragging = true

                        navIndicator.animate()
                            .scaleX(1.035f)
                            .scaleY(1.06f)
                            .alpha(0.94f)
                            .setDuration(150)
                            .start()
                    }

                    handler.postDelayed(
                        longPressRunnable!!,
                        ViewConfiguration.getLongPressTimeout().toLong()
                    )

                    true
                }

                MotionEvent.ACTION_MOVE -> {

                    if (dragging) {

                        val difference =
                            event.rawX - downRawX

                        val maxX = (
                            navContainer.width -
                            navIndicator.width
                        ).toFloat()

                        val newX = (
                            startTranslationX + difference
                        ).coerceIn(0f, maxX)

                        navIndicator.translationX = newX
                    }

                    true
                }

                MotionEvent.ACTION_UP -> {

                    longPressRunnable?.let {
                        handler.removeCallbacks(it)
                    }

                    if (dragging) {

                        val center =
                            navIndicator.translationX +
                            navIndicator.width / 2f

                        val targetIndex =
                            if (center >= navContainer.width / 2f) {
                                1
                            } else {
                                0
                            }

                        dragging = false

                        navIndicator.animate()
                            .scaleX(1f)
                            .scaleY(1f)
                            .alpha(1f)
                            .setDuration(180)
                            .start()

                        switchTab(targetIndex)

                    } else {

                        switchTab(activeItem)
                    }

                    true
                }

                MotionEvent.ACTION_CANCEL -> {

                    longPressRunnable?.let {
                        handler.removeCallbacks(it)
                    }

                    dragging = false

                    switchTab(selectedIndex)

                    true
                }

                else -> true
            }
        }
    }

    // =====================================
    // 页面切换
    // =====================================

    private fun switchTab(index: Int) {

        selectedIndex = index

        homeView.visibility =
            if (index == 0) View.VISIBLE else View.GONE

        aboutView.visibility =
            if (index == 1) View.VISIBLE else View.GONE

        val targetX =
            if (index == 0) {
                0f
            } else {
                navContainer.width / 2f
            }

        navIndicator.animate()
            .translationX(targetX)
            .scaleX(1f)
            .scaleY(1f)
            .alpha(1f)
            .setDuration(320)
            .setInterpolator(
                DecelerateInterpolator(1.5f)
            )
            .start()

        updateNavItem(navHome, index == 0)
        updateNavItem(navAbout, index == 1)
    }

    private fun updateNavItem(
        item: LinearLayout,
        selected: Boolean
    ) {

        val icon = item.getChildAt(0) as ImageView
        val label = item.getChildAt(1) as TextView

        val color = if (selected) blue else gray

        if (icon.drawable is HouseDrawable) {

            (icon.drawable as HouseDrawable)
                .setIconColor(color)

        } else {

            icon.setColorFilter(color)
        }

        label.setTextColor(color)
    }

    // =====================================
    // 页面标题
    // =====================================

    private fun createPageTitle(
        text: String,
        color: Int
    ): TextView {

        return TextView(this).apply {

            this.text = text
            textSize = 32f

            typeface = Typeface.create(
                "serif",
                Typeface.ITALIC
            )

            letterSpacing = 0.08f
            textScaleX = 1.12f

            setTextColor(color)
            gravity = Gravity.CENTER

            layoutParams = LinearLayout.LayoutParams(
                -1,
                -2
            ).apply {
                bottomMargin = dp(35)
            }
        }
    }

    // =====================================
    // 首页
    // =====================================

    private fun createHomeView(): ScrollView {

        val scrollView = ScrollView(this).apply {

            layoutParams = FrameLayout.LayoutParams(-1, -1)
            isFillViewport = true
            clipToPadding = false
            overScrollMode = View.OVER_SCROLL_NEVER
        }

        val layout = LinearLayout(this).apply {

            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL

            setPadding(
                dp(30),
                dp(65),
                dp(30),
                dp(110)
            )

            layoutParams = FrameLayout.LayoutParams(
                -1,
                -2
            )
        }

        layout.addView(
            createPageTitle(
                "Carrier Hook",
                blue
            )
        )

        val sp = getSharedPreferences(
            "config",
            Context.MODE_PRIVATE
        )

        // 卡1
        val et1 = createInput(
            "输入卡1文字",
            sp.getString("custom_name_1", "")
        )

        et1.layoutParams =
            LinearLayout.LayoutParams(
                -1,
                dp(60)
            ).apply {
                bottomMargin = dp(18)
            }

        // 卡2
        val et2 = createInput(
            "输入卡2文字",
            sp.getString("custom_name_2", "")
        )

        et2.layoutParams =
            LinearLayout.LayoutParams(
                -1,
                dp(60)
            ).apply {
                bottomMargin = dp(22)
            }

        layout.addView(et1)
        layout.addView(et2)

        // 保存按钮
        val saveButton = Button(this).apply {

            text = "保存配置"
            textSize = 16f

            setTextColor(Color.WHITE)

            background = rounded(
                Color.parseColor("#1685F9"),
                20
            )

            layoutParams = LinearLayout.LayoutParams(
                -1,
                dp(55)
            )

            setOnClickListener {

                sp.edit()
                    .putString(
                        "custom_name_1",
                        et1.text.toString()
                    )
                    .putString(
                        "custom_name_2",
                        et2.text.toString()
                    )
                    .apply()

                AlertDialog.Builder(this@MainActivity)
                    .setTitle("保存成功")
                    .setMessage(
                        "配置已保存！\n\n" +
                        "如果新文字没有立即显示，可以尝试：\n\n" +
                        "1. 等待系统状态栏自动刷新。\n" +
                        "2. 使用适当的方式重新加载模块或软重启。\n\n" +
                        "注意：配置保存成功不代表 Hook 已成功读取配置。"
                    )
                    .setPositiveButton("我知道了", null)
                    .show()
            }
        }

        layout.addView(saveButton)

        scrollView.addView(layout)

        return scrollView
    }

    // =====================================
    // 玻璃输入框
    // =====================================

    private fun createInput(
        hintText: String,
        value: String?
    ): EditText {

        return EditText(this).apply {

            hint = hintText
            textSize = 16f

            setSingleLine(true)

            setText(value ?: "")

            setTextColor(
                Color.parseColor("#333333")
            )

            setHintTextColor(gray)

            background = glassCardBackground()

            setPadding(
                dp(20),
                dp(10),
                dp(20),
                dp(10)
            )

            gravity = Gravity.CENTER_VERTICAL
        }
    }

    // =====================================
    // 关于页面
    // =====================================

    private fun createAboutView(): ScrollView {

        val scrollView = ScrollView(this).apply {

            layoutParams = FrameLayout.LayoutParams(-1, -1)
            isFillViewport = true
            clipToPadding = false
            overScrollMode = View.OVER_SCROLL_NEVER
        }

        val layout = LinearLayout(this).apply {

            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL

            setPadding(
                dp(25),
                dp(65),
                dp(25),
                dp(110)
            )

            layoutParams = FrameLayout.LayoutParams(
                -1,
                -2
            )
        }

        layout.addView(
            createPageTitle(
                "关于",
                Color.parseColor("#747B91")
            )
        )

        val card = LinearLayout(this).apply {

            orientation = LinearLayout.VERTICAL

            background = glassCardBackground()

            setPadding(
                dp(18),
                dp(8),
                dp(18),
                dp(8)
            )

            elevation = dp(3).toFloat()

            layoutParams = LinearLayout.LayoutParams(
                -1,
                -2
            )
        }

        card.addView(
            createAboutItem(
                "GitHub 仓库",
                "CarrierHook 项目源码"
            ) {
                openUrl(
                    "https://github.com/Rainfirstkiss/CarrierChanger"
                )
            }
        )

        addDivider(card)

        card.addView(
            createAboutItem(
                "酷安主页",
                "37056523 · 作者主页"
            ) {
                openCoolapk()
            }
        )

        addDivider(card)

        card.addView(
            createAboutItem(
                "隐私政策",
                "查看应用隐私政策"
            ) {
                showPrivacy()
            }
        )

        addDivider(card)

        card.addView(
            createAboutItem(
                "免责声明",
                "查看使用须知及免责声明"
            ) {
                showDisclaimer()
            }
        )

        layout.addView(card)

        scrollView.addView(layout)

        return scrollView
    }

    // =====================================
    // 关于项目
    // =====================================

    private fun createAboutItem(
        title: String,
        subtitle: String,
        action: () -> Unit
    ): LinearLayout {

        return LinearLayout(this).apply {

            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL

            setPadding(
                dp(5),
                dp(16),
                dp(5),
                dp(16)
            )

            isClickable = true
            isFocusable = true

            val textLayout = LinearLayout(this@MainActivity).apply {

                orientation = LinearLayout.VERTICAL

                addView(
                    TextView(this@MainActivity).apply {
                        text = title
                        textSize = 18f
                        setTextColor(
                            Color.parseColor("#222222")
                        )
                    }
                )

                addView(
                    TextView(this@MainActivity).apply {
                        text = subtitle
                        textSize = 13f
                        setTextColor(gray)

                        setPadding(
                            0,
                            dp(4),
                            0,
                            0
                        )
                    }
                )
            }

            addView(
                textLayout,
                LinearLayout.LayoutParams(
                    0,
                    -2,
                    1f
                )
            )

            addView(
                TextView(this@MainActivity).apply {
                    text = "›"
                    textSize = 30f
                    setTextColor(Color.LTGRAY)
                }
            )

            setOnClickListener {
                action()
            }
        }
    }

    // =====================================
    // 分隔线
    // =====================================

    private fun addDivider(parent: LinearLayout) {

        parent.addView(
            View(this).apply {

                setBackgroundColor(
                    Color.argb(90, 180, 190, 205)
                )

                layoutParams = LinearLayout.LayoutParams(
                    -1,
                    dp(1)
                )
            }
        )
    }

    // =====================================
    // 隐私政策
    // =====================================

    private fun showPrivacy() {

        AlertDialog.Builder(this)
            .setTitle("隐私政策")
            .setMessage(
                "CarrierHook 隐私政策\n\n" +
                "1. 本应用主要用于通过 LSPosed 框架修改状态栏中的运营商显示文字。\n\n" +
                "2. 本应用不主动收集个人身份信息。\n\n" +
                "3. 自定义运营商文字保存在本地配置中。\n\n" +
                "4. 关于数据收集和网络行为，请以实际发布版本的代码检查结果为准。\n\n" +
                "5. 使用者应自行了解所使用的框架及系统环境。"
            )
            .setPositiveButton("我知道了", null)
            .show()
    }

    // =====================================
    // 免责声明
    // =====================================

    private fun showDisclaimer() {

        AlertDialog.Builder(this)
            .setTitle("免责声明")
            .setMessage(
                "CarrierHook 使用须知\n\n" +
                "1. 本项目仅用于修改系统状态栏运营商显示文字。\n\n" +
                "2. 使用本模块前，请确认设备及模块环境符合要求。\n\n" +
                "3. 修改系统显示行为可能产生兼容性问题。\n\n" +
                "4. 涉及系统修改及模块加载的操作，请充分了解相关风险。\n\n" +
                "5. 请在合法、合规的范围内使用本项目。"
            )
            .setPositiveButton("我知道了", null)
            .show()
    }

    // =====================================
    // 网页跳转
    // =====================================

    private fun openUrl(url: String) {

        try {

            startActivity(
                Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse(url)
                )
            )

        } catch (e: Exception) {

            Toast.makeText(
                this,
                "无法打开浏览器",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun openCoolapk() {

        try {

            startActivity(
                Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse("coolmarket://u/37056523")
                )
            )

        } catch (e: Exception) {

            openUrl(
                "https://www.coolapk.com/u/37056523"
            )
        }
    }

    // =====================================
    // 释放事件
    // =====================================

    override fun onDestroy() {

        longPressRunnable?.let {
            handler.removeCallbacks(it)
        }

        super.onDestroy()
    }
}
