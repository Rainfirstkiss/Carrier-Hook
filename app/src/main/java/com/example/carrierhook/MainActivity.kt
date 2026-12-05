
package com.example.carrierhook

import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.*

class MainActivity : Activity() {

    private lateinit var homeView: View
    private lateinit var aboutView: View

    private lateinit var navContainer: FrameLayout
    private lateinit var navIndicator: View
    private lateinit var navHome: LinearLayout
    private lateinit var navAbout: LinearLayout

    private var density = 1f

    private val cream = Color.parseColor("#F5F3EF")
    private val blue = Color.parseColor("#438FE5")
    private val gray = Color.parseColor("#858585")

    private fun dp(value: Int): Int {
        return (value * density).toInt()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        density = resources.displayMetrics.density

        // 键盘弹出时不调整页面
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

        // 底部导航栏
        navContainer = FrameLayout(this).apply {
            background = rounded(
                Color.parseColor("#F7FFFFFF"),
                40,
                Color.parseColor("#E5E5E5")
            )

            elevation = dp(15).toFloat()

            layoutParams = FrameLayout.LayoutParams(
                dp(240),
                dp(62)
            ).apply {
                gravity = Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL
                bottomMargin = dp(28)
            }
        }

        // 导航滑动背景
        navIndicator = View(this).apply {
            background = rounded(
                Color.parseColor("#DCE2E9"),
                40
            )
        }

        navContainer.addView(navIndicator)

        navHome = createNavItem(
            "首页",
            android.R.drawable.ic_menu_view,
            true
        )

        navAbout = createNavItem(
            "关于",
            android.R.drawable.ic_dialog_info,
            false
        )

        val navItems = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }

        navItems.addView(
            navHome,
            LinearLayout.LayoutParams(0, -1, 1f)
        )

        navItems.addView(
            navAbout,
            LinearLayout.LayoutParams(0, -1, 1f)
        )

        navContainer.addView(navItems)

        navHome.setOnClickListener {
            switchTab(0)
        }

        navAbout.setOnClickListener {
            switchTab(1)
        }

        root.addView(navContainer)

        setContentView(root)

        navContainer.post {
            navIndicator.layoutParams = FrameLayout.LayoutParams(
                navContainer.width / 2,
                navContainer.height
            )
            navIndicator.requestLayout()
        }
    }

    // 圆角背景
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

    // 切换页面
    private fun switchTab(index: Int) {

        homeView.visibility =
            if (index == 0) View.VISIBLE else View.GONE

        aboutView.visibility =
            if (index == 1) View.VISIBLE else View.GONE

        val targetX = if (index == 0) {
            0f
        } else {
            (navContainer.width / 2).toFloat()
        }

        navIndicator.animate()
            .translationX(targetX)
            .setDuration(250)
            .start()

        updateNavItem(navHome, index == 0)
        updateNavItem(navAbout, index == 1)
    }

    // 创建导航项目
    private fun createNavItem(
        text: String,
        iconRes: Int,
        isSelected: Boolean
    ): LinearLayout {

        return LinearLayout(this).apply {

            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER

            addView(
                ImageView(this@MainActivity).apply {
                    setImageResource(iconRes)

                    setColorFilter(
                        if (isSelected) blue else gray
                    )

                    layoutParams = LinearLayout.LayoutParams(
                        dp(22),
                        dp(22)
                    )
                }
            )

            addView(
                TextView(this@MainActivity).apply {
                    this.text = text
                    textSize = 12f

                    setTextColor(
                        if (isSelected) blue else Color.BLACK
                    )

                    setPadding(0, dp(3), 0, 0)
                }
            )
        }
    }

    // 更新导航颜色
    private fun updateNavItem(
        item: LinearLayout,
        selected: Boolean
    ) {

        val icon = item.getChildAt(0) as ImageView
        val label = item.getChildAt(1) as TextView

        icon.setColorFilter(
            if (selected) blue else gray
        )

        label.setTextColor(
            if (selected) blue else Color.BLACK
        )
    }

    // 创建统一标题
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

    // 创建首页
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

        // 卡1输入框
        val et1 = EditText(this).apply {

            hint = "输入卡1文字"
            textSize = 16f
            setSingleLine(true)

            setText(
                sp.getString("custom_name_1", "")
            )

            setTextColor(Color.parseColor("#333333"))
            setHintTextColor(gray)

            background = rounded(
                Color.WHITE,
                20,
                Color.parseColor("#E8E8E8")
            )

            setPadding(
                dp(20),
                dp(10),
                dp(20),
                dp(10)
            )

            gravity = Gravity.CENTER_VERTICAL

            layoutParams = LinearLayout.LayoutParams(
                -1,
                dp(60)
            ).apply {
                bottomMargin = dp(18)
            }
        }

        // 卡2输入框
        val et2 = EditText(this).apply {

            hint = "输入卡2文字"
            textSize = 16f
            setSingleLine(true)

            setText(
                sp.getString("custom_name_2", "")
            )

            setTextColor(Color.parseColor("#333333"))
            setHintTextColor(gray)

            background = rounded(
                Color.WHITE,
                20,
                Color.parseColor("#E8E8E8")
            )

            setPadding(
                dp(20),
                dp(10),
                dp(20),
                dp(10)
            )

            gravity = Gravity.CENTER_VERTICAL

            layoutParams = LinearLayout.LayoutParams(
                -1,
                dp(60)
            ).apply {
                bottomMargin = dp(22)
            }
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

    // 创建关于页面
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

        // 关于列表卡片
        val card = LinearLayout(this).apply {

            orientation = LinearLayout.VERTICAL

            background = rounded(
                Color.WHITE,
                25
            )

            setPadding(
                dp(18),
                dp(8),
                dp(18),
                dp(8)
            )

            elevation = dp(2).toFloat()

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

    // 创建关于列表项目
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

    // 分隔线
    private fun addDivider(parent: LinearLayout) {

        parent.addView(
            View(this).apply {

                setBackgroundColor(
                    Color.parseColor("#EEEEEE")
                )

                layoutParams = LinearLayout.LayoutParams(
                    -1,
                    dp(1)
                )
            }
        )
    }

    // 隐私政策
    private fun showPrivacy() {

        AlertDialog.Builder(this)
            .setTitle("隐私政策")
            .setMessage(
                "CarrierHook 隐私政策\n\n" +
                "1. 本应用主要用于通过 LSPosed 框架修改状态栏中的运营商显示文字。\n\n" +
                "2. 本应用不主动收集个人身份信息。\n\n" +
                "3. 自定义运营商文字保存在本地配置中。\n\n" +
                "4. 本应用不会主动将上述配置上传至服务器。\n\n" +
                "5. 使用者应自行了解所使用的框架及系统环境。"
            )
            .setPositiveButton("我知道了", null)
            .show()
    }

    // 免责声明
    private fun showDisclaimer() {

        AlertDialog.Builder(this)
            .setTitle("免责声明")
            .setMessage(
                "CarrierHook 使用须知\n\n" +
                "1. 本项目仅用于修改系统状态栏运营商显示文字。\n\n" +
                "2. 使用本模块前，请确认设备及 LSPosed 环境符合要求。\n\n" +
                "3. 修改系统显示行为可能产生兼容性问题。\n\n" +
                "4. 涉及 Root、系统修改及模块加载的操作，请充分了解相关风险。\n\n" +
                "5. 请在合法、合规的范围内使用本项目。"
            )
            .setPositiveButton("我知道了", null)
            .show()
    }

    // 打开网页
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

    // 打开酷安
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
}
