package com.example.carrierhook

import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.*

class MainActivity : Activity() {
    private lateinit var homeView: View
    private lateinit var aboutView: View
    private lateinit var navHome: LinearLayout
    private lateinit var navAbout: LinearLayout
    private var density = 1.0f

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        density = resources.displayMetrics.density
        
        val root = FrameLayout(this).apply { setBackgroundColor(Color.parseColor("#F2F2F7")) }

        homeView = createHomeView()
        aboutView = createAboutView().apply { visibility = View.GONE }
        root.addView(homeView)
        root.addView(aboutView)

        // 底部导航栏容器（高度按建议 64dp）
        val navContainer = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            background = resources.getDrawable(R.drawable.bg_glass_pill, null)
            elevation = 20f * density
            layoutParams = FrameLayout.LayoutParams((220 * density).toInt(), (64 * density).toInt()).apply {
                gravity = Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL
                bottomMargin = (35 * density).toInt()
            }
        }

        // 导航栏按钮（默认首页选中）
        navHome = createNavItem("首页", android.R.drawable.ic_menu_myplaces)
        navHome.setOnClickListener { switchTab(0) }
        
        navAbout = createNavItem("关于", android.R.drawable.ic_menu_info_details)
        navAbout.setOnClickListener { switchTab(1) }

        navContainer.addView(navHome)
        navContainer.addView(navAbout)
        root.addView(navContainer)
        setContentView(root)

        // 初始化选中状态
        updateNavItem(navHome, true)
        updateNavItem(navAbout, false)
    }

    private fun switchTab(index: Int) {
        val homeSelected = index == 0
        
        homeView.visibility = if (homeSelected) View.VISIBLE else View.GONE
        aboutView.visibility = if (homeSelected) View.GONE else View.VISIBLE

        // 采纳 GPT 建议：切换背景的同时切换图标和文字颜色
        updateNavItem(navHome, homeSelected)
        updateNavItem(navAbout, !homeSelected)
    }

    private fun updateNavItem(item: LinearLayout, selected: Boolean) {
        item.background = if (selected) {
            resources.getDrawable(R.drawable.bg_selected_pill, null)
        } else {
            null
        }

        val icon = item.getChildAt(0) as ImageView
        val label = item.getChildAt(1) as TextView

        val tint = if (selected) Color.parseColor("#007AFF") else Color.parseColor("#222222")
        icon.imageTintList = ColorStateList.valueOf(tint)
        label.setTextColor(tint)
    }

    private fun createNavItem(text: String, iconRes: Int): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams((110 * density).toInt(), (64 * density).toInt())
            
            addView(ImageView(this@MainActivity).apply {
                setImageResource(iconRes)
                layoutParams = LinearLayout.LayoutParams((22 * density).toInt(), (22 * density).toInt())
            })
            addView(TextView(this@MainActivity).apply {
                this.text = text
                textSize = 13f
                setPadding(0, (4 * density).toInt(), 0, 0)
            })
        }
    }

    private fun createHomeView(): ScrollView {
        val scrollView = ScrollView(this).apply {
            layoutParams = FrameLayout.LayoutParams(-1, -1)
            isFillViewport = true
        }
        
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER_HORIZONTAL
            setPadding((35 * density).toInt(), (150 * density).toInt(), (35 * density).toInt(), (200 * density).toInt())
        }

        layout.addView(TextView(this@MainActivity).apply {
            text = "Carrier Hook"; textSize = 34f
            typeface = Typeface.create("cursive", Typeface.ITALIC)
            setTextColor(Color.parseColor("#007AFF")); setPadding(0, 0, 0, (70 * density).toInt())
        })

        val sp = getSharedPreferences("config", Context.MODE_PRIVATE)
        
        // 输入框（采纳建议：高度 58dp，单行，字号 16）
        val et1 = EditText(this@MainActivity).apply {
            hint = "输入卡1文字"
            setText(sp.getString("custom_name_1", ""))
            background = resources.getDrawable(R.drawable.bg_input_rounded, null)
            setPadding((20 * density).toInt(), 0, (20 * density).toInt(), 0)
            elevation = 4f * density
            textSize = 16f
            isSingleLine = true
            layoutParams = LinearLayout.LayoutParams(-1, (58 * density).toInt())
        }
        
        val et2 = EditText(this@MainActivity).apply {
            hint = "输入卡2文字"
            setText(sp.getString("custom_name_2", ""))
            background = resources.getDrawable(R.drawable.bg_input_rounded, null)
            setPadding((20 * density).toInt(), 0, (20 * density).toInt(), 0)
            elevation = 4f * density
            textSize = 16f
            isSingleLine = true
            layoutParams = LinearLayout.LayoutParams(-1, (58 * density).toInt()).apply { topMargin = (20 * density).toInt() }
        }
        layout.addView(et1); layout.addView(et2)

        layout.addView(Button(this@MainActivity).apply {
            text = "保存配置"; 
            background = resources.getDrawable(R.drawable.bg_button_rounded, null)
            setTextColor(Color.WHITE)
            elevation = 6f * density 
            textSize = 16f
            layoutParams = LinearLayout.LayoutParams(-1, (58 * density).toInt()).apply { topMargin = (40 * density).toInt() }
            setOnClickListener {
                sp.edit().putString("custom_name_1", et1.text.toString())
                    .putString("custom_name_2", et2.text.toString()).apply()

                AlertDialog.Builder(this@MainActivity)
                    .setTitle("保存成功")
                    .setMessage(
                        "配置已保存！\n\n" +
                        "如果新文字没有立即显示，可以尝试：\n\n" +
                        "1. 等待系统状态栏自动刷新。\n" +
                        "2. 在 root管理器中执行软重启。\n\n" +
                        "注意：配置保存成功不代表 Hook 已成功读取配置。"
                    )
                    .setPositiveButton("我知道了") { dialog, _ -> dialog.dismiss() }
                    .show()
            }
        })
        
        scrollView.addView(layout)
        return scrollView
    }

    private fun createAboutView(): ScrollView {
        return ScrollView(this).apply {
            setPadding((40 * density).toInt(), (120 * density).toInt(), (40 * density).toInt(), 0)
            val layout = LinearLayout(this@MainActivity).apply { orientation = LinearLayout.VERTICAL }
            
            layout.addView(TextView(this@MainActivity).apply {
                text = "CarrierHook"; textSize = 24f; setTypeface(typeface, Typeface.BOLD); setTextColor(Color.BLACK)
            })
            
            layout.addView(TextView(this@MainActivity).apply {
                text = "GitHub 仓库:\nhttps://github.com/Rainfirstkiss/CarrierChanger"
                textSize = 14f; setPadding(0, (30 * density).toInt(), 0, (20 * density).toInt())
                setTextColor(Color.parseColor("#007AFF"))
                setOnClickListener {
                    try {
                        startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/Rainfirstkiss/CarrierChanger")))
                    } catch (e: Exception) {
                        Toast.makeText(this@MainActivity, "无法打开浏览器", Toast.LENGTH_SHORT).show()
                    }
                }
            })
            
            layout.addView(TextView(this@MainActivity).apply {
                text = "酷安主页: 37056523 (点击跳转)"
                textSize = 14f; setTextColor(Color.parseColor("#007AFF")); setPadding(0, 0, 0, (30 * density).toInt())
                setOnClickListener {
                    try { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("coolmarket://u/37056523"))) } 
                    catch (e: Exception) { 
                        try {
                            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.coolapk.com/u/37056523")))
                        } catch (e2: Exception) {
                            Toast.makeText(this@MainActivity, "无法打开酷安或网页", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            })
            layout.addView(TextView(this@MainActivity).apply {
                text = "隐私政策:\n本应用仅使用 LSPosed 框架修改状态栏显示文字，不收集任何个人数据。"
                textSize = 14f; setPadding(0, 0, 0, (20 * density).toInt())
            })
            layout.addView(TextView(this@MainActivity).apply {
                text = "免责声明:\n使用本模块造成的任何问题，由使用者自行承担。请确保您已了解临时 Root 的风险。"
                textSize = 14f
            })
            addView(layout)
        }
    }
}
