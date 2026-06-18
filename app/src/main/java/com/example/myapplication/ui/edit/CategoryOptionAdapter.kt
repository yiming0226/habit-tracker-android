package com.example.myapplication.ui.edit

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.data.model.Category
import com.example.myapplication.databinding.ItemCategoryOptionBinding

/**
 * 分类选择器列表（底部弹窗里用）。ListAdapter + DiffUtil，禁止 notifyDataSetChanged。
 * 选中项右侧显示对勾；点击回调把选中的 [Category] 抛回去。
 */
class CategoryOptionAdapter(
    private val selectedKey: String,
    private val onPick: (Category) -> Unit
) : ListAdapter<Category, CategoryOptionAdapter.OptionViewHolder>(DIFF) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OptionViewHolder {
        val binding = ItemCategoryOptionBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return OptionViewHolder(binding, onPick)
    }

    override fun onBindViewHolder(holder: OptionViewHolder, position: Int) =
        holder.bind(getItem(position), selectedKey)

    class OptionViewHolder(
        private val binding: ItemCategoryOptionBinding,
        private val onPick: (Category) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(category: Category, selectedKey: String) {
            binding.optionIcon.setImageResource(category.iconRes)
            binding.optionLabel.text = binding.root.context.getString(category.labelRes)
            binding.optionCheck.visibility =
                if (category.key == selectedKey) View.VISIBLE else View.GONE
            binding.optionRoot.setOnClickListener { onPick(category) }
        }
    }

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<Category>() {
            override fun areItemsTheSame(oldItem: Category, newItem: Category): Boolean =
                oldItem.key == newItem.key

            override fun areContentsTheSame(oldItem: Category, newItem: Category): Boolean =
                oldItem == newItem
        }
    }
}
