package com.example.carrierhook

import android.text.TextUtils
import android.widget.TextView
import de.robv.android.xposed.IXposedHookLoadPackage
import de.robv.android.xposed.XC_MethodHook
import de.robv.android.xposed.XposedBridge
import de.robv.android.xposed.XposedHelpers
import de.robv.android.xposed.callbacks.XC_LoadPackage
import de.robv.android.xposed.XSharedPreferences

class MainHook : IXposedHookLoadPackage {
    private val TARGET_WORDS = arrayOf("中国移动", "中国联通", "中国电信", "中国广电")

    override fun handleLoadPackage(lpparam: XC_LoadPackage.LoadPackageParam) {
        val pkg = lpparam.packageName
        
        if (pkg == "com.example.carrierhook" || pkg == "android" || pkg == "com.android.phone" || pkg.contains("systemui")) {
            try {
                val prefs = XSharedPreferences("com.example.carrierhook", "config")
                prefs.reload()
                
                val name1 = prefs.getString("custom_name_1", "") ?: ""
                val name2 = prefs.getString("custom_name_2", "") ?: ""

                if (name1.isEmpty() && name2.isEmpty()) return

                XposedHelpers.findAndHookMethod(
                    TextView::class.java, "setText", CharSequence::class.java,
                    object : XC_MethodHook() {
                        override fun beforeHookedMethod(param: MethodHookParam) {
                            val textView = param.thisObject as TextView
                            val originalText = param.args[0]?.toString() ?: return

                            if (TARGET_WORDS.any { originalText.contains(it) }) {
                                val finalText = if (originalText.contains("联通") || originalText.contains("电信")) {
                                    if (name2.isNotEmpty()) name2 else originalText
                                } else {
                                    if (name1.isNotEmpty()) name1 else originalText
                                }

                                if (finalText != originalText) {
                                    param.args[0] = finalText
                                    
                                    textView.ellipsize = TextUtils.TruncateAt.MARQUEE
                                    textView.marqueeRepeatLimit = -1
                                    textView.isSingleLine = true
                                    textView.isSelected = true
                                    
                                    val widthPixels = textView.resources.displayMetrics.widthPixels
                                    textView.maxWidth = (widthPixels * 0.6).toInt()
                                }
                            }
                        }
                    }
                )
            } catch (e: Throwable) {
                XposedBridge.log("CarrierHook Hook 失败: ${e.message}")
            }
        }
    }
}
