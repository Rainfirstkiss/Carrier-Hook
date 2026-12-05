package com.example.carrierhook

import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // 设置沉浸式状态栏 (简单处理)
        window.statusBarColor = android.graphics.Color.parseColor("#F5F3EF")
        window.navigationBarColor = android.graphics.Color.parseColor("#F5F3EF")

        setContent {
            CarrierHookApp()
        }
    }
}

@Composable
fun CarrierHookApp() {
    val context = LocalContext.current
    val sp = remember { context.getSharedPreferences("config", Context.MODE_PRIVATE) }

    // 状态：当前选中的 Tab (0 首页, 1 关于)
    var selectedTab by remember { mutableIntStateOf(0) }

    // 提取界面主题色
    val bgColor = Color(0xFFF5F3EF) // 原代码背景色
    val primaryBlue = Color(0xFF438FE5) // 原代码蓝色

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bgColor)
    ) {
        // 根据选中的 Tab 切换页面
        if (selectedTab == 0) {
            HomeScreen(sp)
        } else {
            AboutScreen()
        }

        // 底部导航栏
        LiquidGlassBottomNav(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 32.dp),
            selectedTab = selectedTab,
            onTabSelected = { selectedTab = it }
        )
    }
}

@Composable
fun HomeScreen(sp: android.content.SharedPreferences) {
    val context = LocalContext.current
    val primaryBlue = Color(0xFF438FE5)

    // 读取保存的配置
    var text1 by remember { mutableStateOf(sp.getString("custom_name_1", "") ?: "") }
    var text2 by remember { mutableStateOf(sp.getString("custom_name_2", "") ?: "") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(100.dp))

        Text(
            text = "Carrier Hook",
            fontSize = 32.sp,
            fontStyle = FontStyle.Italic,
            fontWeight = FontWeight.Light,
            color = primaryBlue
        )

        Spacer(modifier = Modifier.height(60.dp))

        CustomInputField(placeholder = "输入卡1文字", value = text1, onValueChange = { text1 = it })
        Spacer(modifier = Modifier.height(20.dp))
        CustomInputField(placeholder = "输入卡2文字", value = text2, onValueChange = { text2 = it })

        Spacer(modifier = Modifier.height(30.dp))

        Button(
            onClick = {
                // 写入保存逻辑
                sp.edit()
                    .putString("custom_name_1", text1)
                    .putString("custom_name_2", text2)
                    .apply()

                AlertDialog.Builder(context)
                    .setTitle("保存成功")
                    .setMessage("配置已保存！\n\n如果新文字没有立即显示，可以尝试等待系统状态栏刷新或软重启模块。")
                    .setPositiveButton("我知道了", null)
                    .show()
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(20.dp), // 贴近原代码的 20dp 圆角
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1685F9)) // 原代码保存按钮色
        ) {
            Text(text = "保存配置", fontSize = 16.sp, color = Color.White)
        }
    }
}

@Composable
fun AboutScreen() {
    val context = LocalContext.current
    val gray = Color(0xFF747B91)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 25.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(100.dp))
        
        Text(
            text = "关于",
            fontSize = 32.sp,
            fontStyle = FontStyle.Italic,
            color = gray
        )

        Spacer(modifier = Modifier.height(40.dp))

        // 这里简化了，用普通的 Column 替代原代码的复杂 Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(25.dp))
                .background(Color.White)
                .padding(16.dp)
        ) {
            AboutItem("GitHub 仓库", "CarrierHook 项目源码") {
                try {
                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/Rainfirstkiss/CarrierChanger")))
                } catch (e: Exception) { }
            }
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            
            AboutItem("酷安主页", "37056523 · 作者主页") {
                try {
                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("coolmarket://u/37056523")))
                } catch (e: Exception) {
                    try {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.coolapk.com/u/37056523")))
                    } catch (e: Exception) { }
                }
            }
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            
            AboutItem("免责声明", "查看使用须知") {
                AlertDialog.Builder(context)
                    .setTitle("免责声明")
                    .setMessage("本项目仅用于修改系统状态栏运营商显示文字。\n\n修改系统显示行为可能产生兼容性问题，请充分了解相关风险。")
                    .setPositiveButton("我知道了", null)
                    .show()
            }
        }
    }
}

@Composable
fun AboutItem(title: String, subtitle: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, fontSize = 18.sp, color = Color(0xFF222222))
            Text(text = subtitle, fontSize = 13.sp, color = Color.Gray)
        }
        Text(text = "›", fontSize = 30.sp, color = Color.LightGray)
    }
}

// ---------------- 下面是底栏和输入框组件 ----------------

@Composable
fun CustomInputField(placeholder: String, value: String, onValueChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text(text = placeholder, color = Color.Gray) },
        modifier = Modifier
            .fillMaxWidth()
            .height(60.dp),
        shape = RoundedCornerShape(30.dp),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent
        ),
        singleLine = true
    )
}

@Composable
fun LiquidGlassBottomNav(
    modifier: Modifier = Modifier,
    selectedTab: Int,
    onTabSelected: (Int) -> Unit
) {
    val items = listOf("首页", "关于")
    val icons = listOf("🏠", "❓") // 用 Emoji 替代了原代码的 Drawable

    Row(
        modifier = modifier
            .width(240.dp)
            .height(68.dp) // 对齐原代码高度
            .clip(RoundedCornerShape(40.dp)) // 对齐原代码圆角
            .blur(16.dp)
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.8f),
                        Color.White.copy(alpha = 0.5f)
                    )
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.9f),
                        Color.Transparent
                    )
                ),
                shape = RoundedCornerShape(40.dp)
            )
            .padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        items.forEachIndexed { index, title ->
            val isSelected = selectedTab == index
            val scale by animateFloatAsState(if (isSelected) 1.05f else 1f, label = "scale")
            val indicatorAlpha by animateFloatAsState(if (isSelected) 0.3f else 0f, label = "indicator")

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .scale(scale)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { onTabSelected(index) },
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.8f)
                        .fillMaxHeight(0.7f)
                        .clip(CircleShape)
                        .background(Color(0xFF438FE5).copy(alpha = indicatorAlpha))
                )

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = icons[index], fontSize = 20.sp)
                    Text(
                        text = title,
                        fontSize = 12.sp,
                        color = if (isSelected) Color(0xFF438FE5) else Color.Gray,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }
        }
    }
}
