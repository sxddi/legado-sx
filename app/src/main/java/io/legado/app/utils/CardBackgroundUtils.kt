package io.legado.app.utils

import android.app.Activity
import android.content.res.Configuration
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.StateListDrawable
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import com.google.android.material.card.MaterialCardView
import io.legado.app.R
import io.legado.app.constant.AppLog
import io.legado.app.lib.theme.cardBackground

/**
 * 递归遍历 View 树，将所有使用 background_card 静态颜色的 View
 * 替换为 ThemeStore 中用户自定义的卡片底色。
 */
fun Activity.applyCardBackground() {
    val newColor = cardBackground
    val defaultColor = ContextCompat.getColor(this, R.color.background_card)
    // 深色模式下若自定义卡片色是浅色（多为主题切换时按旧配置写入的残留值），
    // 退回默认深色卡片，避免出现"白底 + 白字"看不清
    val night = (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
        Configuration.UI_MODE_NIGHT_YES
    val targetColor = if (night && ColorUtils.isColorLight(newColor)) defaultColor else newColor
    if (targetColor == defaultColor) return
    window.decorView.post {
        applyCardBackgroundRecursive(window.decorView, targetColor, defaultColor)
    }
}

private fun applyCardBackgroundRecursive(view: View, newColor: Int, defaultColor: Int) {
    if (view is MaterialCardView) {
        val bg = view.cardBackgroundColor
        if (bg != null && bg.defaultColor == defaultColor) {
            view.setCardBackgroundColor(newColor)
        }
    } else if (view.background != null) {
        try {
            val bg = view.background
            when (bg) {
                is ColorDrawable -> {
                    if (bg.color == defaultColor) {
                        view.setBackgroundColor(newColor)
                    }
                }
                is GradientDrawable -> {
                    if (bg.color?.defaultColor == defaultColor) {
                        bg.setColor(newColor)
                    }
                }
                is StateListDrawable -> {
                    for (i in 0 until bg.stateCount) {
                        val drawable = bg.getStateDrawable(i) ?: continue
                        if (drawable is GradientDrawable && drawable.color?.defaultColor == defaultColor) {
                            drawable.setColor(newColor)
                        }
                    }
                }
            }
        } catch (e: Exception) {
            AppLog.put("卡片背景着色出错", e)
        }
    }
    if (view is ViewGroup) {
        for (i in 0 until view.childCount) {
            applyCardBackgroundRecursive(view.getChildAt(i), newColor, defaultColor)
        }
    }
}
