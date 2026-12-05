package io.legado.app.ui.main.bookshelf

import android.widget.TextView
import io.legado.app.R
import io.legado.app.help.config.AppConfig
import io.legado.app.utils.dpToPx

/**
 * 书架封面底部书名渐变遮罩
 * 由「书架布局」中的“书名渐变遮罩”开关控制，默认开启
 */
fun TextView.applyCoverNameMask() {
    val showMask = AppConfig.showNameGradient
    background = if (showMask) {
        context.getDrawable(R.drawable.bg_gradient_cover)
    } else {
        null
    }
    setPadding(
        10.dpToPx(),
        (if (showMask) 24 else 6).dpToPx(),
        10.dpToPx(),
        10.dpToPx()
    )
    // 关闭遮罩后仍叠加书名，用轻微文字投影保证在浅色封面上可辨认
    if (showMask) {
        setShadowLayer(0f, 0f, 0f, 0)
    } else {
        setShadowLayer(3f, 0f, 1f.dpToPx().toFloat(), 0x99000000.toInt())
    }
}
