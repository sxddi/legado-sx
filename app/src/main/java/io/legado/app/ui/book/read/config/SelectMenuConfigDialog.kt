package io.legado.app.ui.book.read.config

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import io.legado.app.R
import io.legado.app.base.BaseDialogFragment
import io.legado.app.databinding.DialogRecyclerViewBinding
import io.legado.app.databinding.ItemSelectMenuConfigBinding
import io.legado.app.databinding.ItemSelectMenuHeaderBinding
import io.legado.app.help.config.SelectionMenuConfig
import io.legado.app.lib.theme.accentColor
import io.legado.app.lib.theme.primaryColor
import io.legado.app.ui.book.read.ReadBookActivity
import io.legado.app.utils.setLayout
import io.legado.app.utils.viewbindingdelegate.viewBinding
import io.legado.app.utils.visible

/**
 * 自定义选择菜单
 *
 * 长按拖动排序，点击箭头在 浮动条/更多/已隐藏 之间移动
 */
class SelectMenuConfigDialog : BaseDialogFragment(R.layout.dialog_recycler_view) {

    private val binding by viewBinding(DialogRecyclerViewBinding::bind)
    private val items = SelectionMenuConfig.items()
    private val adapter by lazy { MenuAdapter() }

    override fun onStart() {
        super.onStart()
        setLayout(0.9f, 0.85f)
    }

    override fun onFragmentCreated(view: View, savedInstanceState: Bundle?) {
        binding.toolBar.setBackgroundColor(primaryColor)
        binding.toolBar.title = getString(R.string.custom_select_menu)
        binding.recyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerView.adapter = adapter
        ItemTouchHelper(touchCallback).attachToRecyclerView(binding.recyclerView)
        binding.tvFooterLeft.visible()
        binding.tvFooterLeft.setTextColor(requireContext().accentColor)
        binding.tvFooterLeft.setText(R.string.restore_default)
        binding.tvFooterLeft.setOnClickListener {
            items.clear()
            items.addAll(SelectionMenuConfig.defaultList())
            adapter.rebuild()
        }
        binding.tvCancel.visible()
        binding.tvCancel.setOnClickListener { dismissAllowingStateLoss() }
        binding.tvOk.visible()
        binding.tvOk.setTextColor(requireContext().accentColor)
        binding.tvOk.setOnClickListener {
            SelectionMenuConfig.save(items)
            refreshTextMenu()
            dismissAllowingStateLoss()
        }
    }

    private fun refreshTextMenu() {
        (activity as? ReadBookActivity)?.textActionMenu?.upMenu()
    }

    /**
     * 把某个菜单项移动到相邻区域
     */
    private fun moveTo(id: Int, section: Int) {
        if (section !in SelectionMenuConfig.SECTION_FLOAT..SelectionMenuConfig.SECTION_HIDDEN) {
            return
        }
        val item = items.firstOrNull { it.id == id } ?: return
        if (item.section == section) return
        items.remove(item)
        item.section = section
        val lastOfSection = items.indexOfLast { it.section == section }
        if (lastOfSection >= 0) {
            items.add(lastOfSection + 1, item)
        } else {
            val firstAfter = items.indexOfFirst { it.section > section }
            if (firstAfter >= 0) {
                items.add(firstAfter, item)
            } else {
                items.add(item)
            }
        }
        adapter.rebuild()
    }

    private val touchCallback = object : ItemTouchHelper.Callback() {

        override fun getMovementFlags(
            recyclerView: RecyclerView,
            viewHolder: RecyclerView.ViewHolder
        ): Int {
            val row = adapter.rowAt(viewHolder.bindingAdapterPosition)
            return if (row is Row.Entry) {
                makeMovementFlags(ItemTouchHelper.UP or ItemTouchHelper.DOWN, 0)
            } else {
                0
            }
        }

        override fun isLongPressDragEnabled(): Boolean = true

        override fun onMove(
            recyclerView: RecyclerView,
            viewHolder: RecyclerView.ViewHolder,
            target: RecyclerView.ViewHolder
        ): Boolean {
            val from = viewHolder.bindingAdapterPosition
            val to = target.bindingAdapterPosition
            val fromRow = adapter.rowAt(from) as? Row.Entry ?: return false
            val toRow = adapter.rowAt(to) as? Row.Entry ?: return false
            if (fromRow.item.section != toRow.item.section) {
                return false
            }
            adapter.moveRow(from, to)
            return true
        }

        override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) = Unit

        override fun clearView(recyclerView: RecyclerView, viewHolder: RecyclerView.ViewHolder) {
            super.clearView(recyclerView, viewHolder)
            adapter.syncFromRows()
        }

    }

    private sealed class Row {
        class Header(val section: Int) : Row()
        class Entry(val item: SelectionMenuConfig.Item) : Row()
    }

    private inner class MenuAdapter : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

        private val rows = mutableListOf<Row>()

        init {
            rebuild()
        }

        fun rebuild() {
            rows.clear()
            for (section in SelectionMenuConfig.SECTION_FLOAT..SelectionMenuConfig.SECTION_HIDDEN) {
                val sectionItems = items.filter { it.section == section }
                if (sectionItems.isEmpty()) continue
                rows.add(Row.Header(section))
                sectionItems.forEach { rows.add(Row.Entry(it)) }
            }
            notifyDataSetChanged()
        }

        fun rowAt(position: Int): Row? = rows.getOrNull(position)

        fun moveRow(from: Int, to: Int) {
            if (from !in rows.indices || to !in rows.indices) return
            rows.add(to, rows.removeAt(from))
            notifyItemMoved(from, to)
        }

        /**
         * 拖动结束后把列表里的顺序同步回配置
         */
        fun syncFromRows() {
            val ordered = rows.mapNotNull { (it as? Row.Entry)?.item }
            if (ordered.size != items.size) return
            items.clear()
            items.addAll(ordered)
        }

        override fun getItemCount(): Int = rows.size

        override fun getItemViewType(position: Int): Int {
            return when (rows.getOrNull(position)) {
                is Row.Header -> TYPE_HEADER
                else -> TYPE_ITEM
            }
        }

        override fun onCreateViewHolder(
            parent: ViewGroup,
            viewType: Int
        ): RecyclerView.ViewHolder {
            val inflater = LayoutInflater.from(parent.context)
            return if (viewType == TYPE_HEADER) {
                HeaderHolder(ItemSelectMenuHeaderBinding.inflate(inflater, parent, false))
            } else {
                ItemHolder(ItemSelectMenuConfigBinding.inflate(inflater, parent, false))
            }
        }

        override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
            when (holder) {
                is HeaderHolder -> {
                    val header = rows.getOrNull(position) as? Row.Header ?: return
                    holder.binding.tvSection.setText(
                        when (header.section) {
                            SelectionMenuConfig.SECTION_FLOAT -> R.string.select_menu_section_float
                            SelectionMenuConfig.SECTION_MORE -> R.string.select_menu_section_more
                            else -> R.string.select_menu_section_hidden
                        }
                    )
                }

                is ItemHolder -> {
                    val entry = rows.getOrNull(position) as? Row.Entry ?: return
                    holder.bind(entry.item)
                }
            }
        }

        inner class HeaderHolder(val binding: ItemSelectMenuHeaderBinding) :
            RecyclerView.ViewHolder(binding.root)

        inner class ItemHolder(val binding: ItemSelectMenuConfigBinding) :
            RecyclerView.ViewHolder(binding.root) {

            fun bind(item: SelectionMenuConfig.Item) {
                with(binding) {
                    tvTitle.text = SelectionMenuConfig.title(item.id)
                    ibUp.visible(item.section > SelectionMenuConfig.SECTION_FLOAT)
                    ibDown.visible(item.section < SelectionMenuConfig.SECTION_HIDDEN)
                    ibUp.setOnClickListener { moveTo(item.id, item.section - 1) }
                    ibDown.setOnClickListener { moveTo(item.id, item.section + 1) }
                }
            }

        }

    }

    companion object {
        private const val TYPE_HEADER = 0
        private const val TYPE_ITEM = 1
    }

}
