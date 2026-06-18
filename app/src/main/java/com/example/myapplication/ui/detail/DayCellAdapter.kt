package com.example.myapplication.ui.detail

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.R
import com.example.myapplication.databinding.ItemDayCellBinding
import java.time.LocalDate

/** 最近 30 天的打卡网格。ListAdapter + DiffUtil。 */
class DayCellAdapter(
    private val accentColor: Int
) : ListAdapter<DayCell, DayCellAdapter.DayViewHolder>(DIFF) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DayViewHolder {
        val binding = ItemDayCellBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return DayViewHolder(binding, accentColor)
    }

    override fun onBindViewHolder(holder: DayViewHolder, position: Int) =
        holder.bind(getItem(position))

    class DayViewHolder(
        private val binding: ItemDayCellBinding,
        private val accentColor: Int
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(cell: DayCell) {
            val context = binding.root.context
            binding.textDay.text = LocalDate.ofEpochDay(cell.epochDay).dayOfMonth.toString()
            if (cell.checked) {
                binding.textDay.backgroundTintList = ColorStateList.valueOf(accentColor)
                binding.textDay.setTextColor(context.getColor(R.color.white))
            } else {
                binding.textDay.backgroundTintList =
                    ColorStateList.valueOf(context.getColor(R.color.cell_empty))
                binding.textDay.setTextColor(context.getColor(R.color.text_secondary))
            }
        }
    }

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<DayCell>() {
            override fun areItemsTheSame(oldItem: DayCell, newItem: DayCell): Boolean =
                oldItem.epochDay == newItem.epochDay

            override fun areContentsTheSame(oldItem: DayCell, newItem: DayCell): Boolean =
                oldItem == newItem
        }
    }
}
