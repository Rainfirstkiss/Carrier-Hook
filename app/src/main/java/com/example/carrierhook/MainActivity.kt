package com.example.carrierhook

import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
// 🔥 引入 Kyant0 玻璃库的相关类
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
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
    var selectedTab by remember { mutableIntStateOf(0) }

    val bgColor = Color(0xFFF5F3EF)
    
    // 🔥 创建玻璃背景捕获器
    val backdrop = rememberLayerBackdrop(
        onDraw = {
            drawRect(bgColor)
        }
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bgColor)
            // 🔥 将整个页面作为玻璃折射的源
            .layerBackdrop(backdrop)
    ) {
        if (selectedTab == 0) {
            HomeScreen(sp)
        } else {
            AboutScreen()
        }

        // 底部导航栏
        LiquidGlassBottomNav(
            backdrop = backdrop, // 🔥 传入 backdrop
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
            shape = RoundedCornerShape(20.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1685F9))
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
            // 注意：为了防报错，把 HorizontalDivider 改成了兼容性更好的 Divider
            Divider(modifier = Modifier.padding(vertical = 8.dp), color = Color.LightGray.copy(alpha = 0.5f))
            
            AboutItem("酷安主页", "37056523 · 作者主页") {
                try {
                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("coolmarket://u/37056523")))
                } catch (e: Exception) {
                    try {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.coolapk.com/u/37056523")))
                    } catch (e: Exception) { }
                }
            }
            Divider(modifier = Modifier.padding(vertical = 8.dp), color = Color.LightGray.copy(alpha = 0.5f))
            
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

// 🔥 终极版液态玻璃底栏（支持滑动、折射、跟随手势）
@Composable
fun LiquidGlassBottomNav(
    backdrop: com.kyant.backdrop.Backdrop, // 接收背景源
    modifier: Modifier = Modifier,
    selectedTab: Int,
    onTabSelected: (Int) -> Unit
) {
    // 只保留两个选项
    val items = listOf(
        "首页" to Icons.Outlined.Home,
        "关于" to Icons.Outlined.Info
    )
    val tabsCount = items.size
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()

    val dragOffset = remember { Animatable(selectedTab.toFloat()) }
    var tabWidthPx by remember { mutableFloatStateOf(0f) }
    val pillShape = RoundedCornerShape(40.dp)

    // 同步点击切换时的动画
    LaunchedEffect(selectedTab) {
        dragOffset.animateTo(selectedTab.toFloat())
    }

    BoxWithConstraints(
        modifier = modifier
            .width(240.dp)
            .height(72.dp)
            .onGloballyPositioned { layoutCoordinates ->
                tabWidthPx = layoutCoordinates.size.width.toFloat() / tabsCount
            }
    ) {
        // 1. 底层：导航栏底盘 (半透明磨砂)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(pillShape)
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.7f),
                            Color.White.copy(alpha = 0.4f)
                        )
                    )
                )
                .border(
                    width = 1.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(Color.White.copy(alpha = 0.8f), Color.Transparent)
                    ),
                    shape = pillShape
                )
        )

        // 2. 中层：滑动的液态玻璃 (核心特效)
        if (tabWidthPx > 0f) {
            Box(
                modifier = Modifier
                    .width(with(density) { tabWidthPx.toDp() })
                    .fillMaxHeight()
                    .graphicsLayer {
                        translationX = dragOffset.value * tabWidthPx
                    }
                    .clip(pillShape)
                    // 应用玻璃折射、模糊、增亮
                    .drawBackdrop(
                        backdrop = backdrop,
                        shape = { pillShape },
                        effects = {
                            blur(16.dp.toPx())
                            lens(
                                refractionHeight = 20.dp.toPx(), 
                                refractionAmount = 30.dp.toPx()
                            )
                            vibrancy()
                        }
                    )
                    .background(Color.White.copy(alpha = 0.1f)) // 极淡的底色
            )
        }

        // 3. 顶层：文字和图标 (清晰可见)
        Row(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectHorizontalDragGestures(
                        onDragStart = { scope.launch { dragOffset.stop() } },
                        onHorizontalDrag = { change, dragAmount ->
                            change.consume()
                            val newValue = (dragOffset.value + dragAmount / tabWidthPx)
                                .coerceIn(0f, (tabsCount - 1).toFloat())
                            scope.launch { dragOffset.snapTo(newValue) }
                        },
                        onDragEnd = {
                            val targetIndex = dragOffset.value.roundToInt().coerceIn(0, tabsCount - 1)
                            onTabSelected(targetIndex)
                            scope.launch { dragOffset.animateTo(targetIndex.toFloat()) }
                        }
                    )
                },
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEachIndexed { index, item ->
                val isSelected = selectedTab == index
                val title = item.first
                val icon = item.second

                // 文字缩放动画
                val scale by animateFloatAsState(
                    targetValue = if (isSelected) 1f else 0.95f, 
                    label = "scale"
                )

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .scale(scale)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            onTabSelected(index)
                            scope.launch { dragOffset.animateTo(index.toFloat()) }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = icon,
                            contentDescription = title,
                            tint = if (isSelected) Color(0xFF333333) else Color.Gray,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = title,
                            fontSize = 12.sp,
                            color = if (isSelected) Color(0xFF333333) else Color.Gray,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }
        }
    }
}
