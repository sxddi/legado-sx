package io.legado.app.help.config

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import io.legado.app.R
import io.legado.app.constant.PreferKey
import io.legado.app.utils.getPrefString
import io.legado.app.utils.putPrefString
import io.legado.app.utils.removePref
import splitties.init.appCtx

/**
 * 文本选择菜单的项与顺序配置
 *
 * 界面分三个区域：浮动条(直接显示)、更多(折叠在 ⋮ 里)、已隐藏
 */
object SelectionMenuConfig {

    const val SECTION_FLOAT = 0
    const val SECTION_MORE = 1
    const val SECTION_HIDDEN = 2

    /**
     * 其他应用通过 ACTION_PROCESS_TEXT 注册的文本操作，作为一整组处理
     */
    const val ID_OTHER_APPS = -100

    data class Item(val id: Int, var section: Int)

    private val gson by lazy { Gson() }
    private val listType by lazy { object : TypeToken<MutableList<Item>>() {}.type }

    private val sectionRange = SECTION_FLOAT..SECTION_HIDDEN

    /**
     * 默认配置，与未加此功能前保持一致
     */
    private fun defaultItems(): MutableList<Item> = mutableListOf(
        Item(R.id.menu_replace, SECTION_FLOAT),
        Item(R.id.menu_copy, SECTION_FLOAT),
        Item(R.id.menu_bookmark, SECTION_FLOAT),
        Item(R.id.menu_thought, SECTION_FLOAT),
        Item(R.id.menu_aloud, SECTION_FLOAT),
        Item(R.id.menu_dict, SECTION_MORE),
        Item(R.id.menu_search_content, SECTION_MORE),
        Item(R.id.menu_browser, SECTION_MORE),
        Item(R.id.menu_share_str, SECTION_MORE),
        Item(ID_OTHER_APPS, SECTION_MORE)
    )

    /**
     * 菜单项的显示名称
     */
    fun title(id: Int): CharSequence = when (id) {
        R.id.menu_replace -> appCtx.getString(R.string.replace)
        R.id.menu_copy -> appCtx.getString(android.R.string.copy)
        R.id.menu_bookmark -> appCtx.getString(R.string.bookmark)
        R.id.menu_thought -> appCtx.getString(R.string.write_thought)
        R.id.menu_aloud -> appCtx.getString(R.string.read_aloud)
        R.id.menu_dict -> appCtx.getString(R.string.dict)
        R.id.menu_search_content -> appCtx.getString(R.string.search_content)
        R.id.menu_browser -> appCtx.getString(R.string.browser)
        R.id.menu_share_str -> appCtx.getString(R.string.share)
        else -> appCtx.getString(R.string.select_menu_other_apps)
    }

    /**
     * 读取配置，缺失或非法的内容用默认值补全，保证新版本新增的菜单项不会丢
     */
    @Synchronized
    fun items(): MutableList<Item> {
        val defaults = defaultItems()
        val defaultIds = defaults.map { it.id }
        val saved = runCatching {
            appCtx.getPrefString(PreferKey.selectMenuConfig)?.let {
                gson.fromJson<MutableList<Item>>(it, listType)
            }
        }.getOrNull()
        if (saved.isNullOrEmpty()) {
            return defaults
        }
        val result = mutableListOf<Item>()
        saved.forEach { item ->
            if (item.id in defaultIds && result.none { it.id == item.id }) {
                if (item.section !in sectionRange) {
                    item.section = SECTION_MORE
                }
                result.add(Item(item.id, item.section))
            }
        }
        defaults.forEach { def ->
            if (result.none { it.id == def.id }) {
                result.add(Item(def.id, SECTION_MORE))
            }
        }
        return result
    }

    fun save(items: List<Item>) {
        appCtx.putPrefString(PreferKey.selectMenuConfig, gson.toJson(items))
    }

    fun reset() {
        appCtx.removePref(PreferKey.selectMenuConfig)
    }

    fun defaultList(): MutableList<Item> = defaultItems()

}
