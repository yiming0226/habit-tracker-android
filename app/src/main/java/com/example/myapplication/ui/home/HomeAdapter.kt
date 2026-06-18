package com.example.myapplication.ui.home

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.R
import com.example.myapplication.data.model.Category
import com.example.myapplication.databinding.ItemHabitBinding
import com.example.myapplication.databinding.ItemHomeHeaderBinding
import com.example.myapplication.util.DateUtils

/**
 * 首页多 ViewType 适配器。
 * onCreateViewHolder 按 viewType 造出不同 ViewHolder —— 工厂模式的落地。
 * 全程 ListAdapter + DiffUtil，禁止 notifyDataSetChanged()。
 */
class HomeAdapter(
    private val onHabitClick: (Long) -> Unit,
    private val onCheckClick: (Long) -> Unit
) : ListAdapter<HomeListItem, RecyclerView.ViewHolder>(DIFF) {

    override fun getItemViewType(position: Int): Int = when (getItem(position)) {
        is HomeListItem.Header -> TYPE_HEADER
        is HomeListItem.HabitRow -> TYPE_HABIT
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return when (viewType) {
            TYPE_HEADER -> HeaderViewHolder(ItemHomeHeaderBinding.inflate(inflater, parent, false))
            TYPE_HABIT -> HabitViewHolder(
                ItemHabitBinding.inflate(inflater, parent, false),
                onHabitClick,
                onCheckClick
            )
            else -> error("Unknown viewType $viewType")
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (val item = getItem(position)) {
            is HomeListItem.Header -> (holder as HeaderViewHolder).bind(item)
            is HomeListItem.HabitRow -> (holder as HabitViewHolder).bind(item)
        }
    }

    class HeaderViewHolder(
        private val binding: ItemHomeHeaderBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: HomeListItem.Header) {
            binding.header = item
            val percent = if (item.totalHabits == 0) 0
            else (item.doneToday * 100) / item.totalHabits
            binding.progressRing.setProgressCompat(percent, true)
            binding.textPercent.text = "$percent%"
            binding.textGreeting.text = DateUtils.greeting()
            binding.textDate.text = DateUtils.todayPretty()
            binding.executePendingBindings()
        }
    }

    class HabitViewHolder(
        private val binding: ItemHabitBinding,
        private val onHabitClick: (Long) -> Unit,
        private val onCheckClick: (Long) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: HomeListItem.HabitRow) {
            val stats = item.data
            binding.item = stats
            val context = binding.root.context
            val color = context.getColor(R.color.sky_blue)

            binding.imageCategory.setImageResource(
                Category.fromKey(stats.habit.category).iconRes
            )
            binding.textStreak.text =
                context.getString(R.string.streak_keep_fmt, stats.currentStreak)

            if (stats.checkedToday) {
                binding.buttonCheck.setBackgroundResource(R.drawable.bg_circle)
                binding.buttonCheck.backgroundTintList = ColorStateList.valueOf(color)
                binding.buttonCheck.setImageResource(R.drawable.ic_check)
                binding.buttonCheck.imageTintList =
                    ColorStateList.valueOf(context.getColor(R.color.white))
            } else {
                binding.buttonCheck.setBackgroundResource(R.drawable.bg_check_pending)
                binding.buttonCheck.backgroundTintList = null
                binding.buttonCheck.setImageDrawable(null)
            }

            binding.root.setOnClickListener { onHabitClick(stats.habit.id) }
            binding.buttonCheck.setOnClickListener { onCheckClick(stats.habit.id) }
            binding.executePendingBindings()
        }
    }

    companion object {
        private const val TYPE_HEADER = 0
        private const val TYPE_HABIT = 1

        private val DIFF = object : DiffUtil.ItemCallback<HomeListItem>() {
            override fun areItemsTheSame(oldItem: HomeListItem, newItem: HomeListItem): Boolean =
                oldItem.itemId == newItem.itemId

            override fun areContentsTheSame(oldItem: HomeListItem, newItem: HomeListItem): Boolean =
                oldItem == newItem
        }
    }
}
