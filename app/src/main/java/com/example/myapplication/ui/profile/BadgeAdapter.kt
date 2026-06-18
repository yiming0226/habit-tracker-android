package com.example.myapplication.ui.profile

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.R
import com.example.myapplication.databinding.ItemBadgeBinding
import com.example.myapplication.util.toast

/** 勋章墙。ListAdapter + DiffUtil；解锁的高亮，未解锁的置灰。 */
class BadgeAdapter : ListAdapter<Badge, BadgeAdapter.BadgeViewHolder>(DIFF) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BadgeViewHolder {
        val binding = ItemBadgeBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return BadgeViewHolder(binding)
    }

    override fun onBindViewHolder(holder: BadgeViewHolder, position: Int) =
        holder.bind(getItem(position))

    class BadgeViewHolder(
        private val binding: ItemBadgeBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(badge: Badge) {
            binding.badge = badge
            val context = binding.root.context
            binding.badgeIcon.setImageResource(badge.iconRes)
            if (badge.unlocked) {
                binding.badgeRoot.alpha = 1f
                binding.badgeIcon.backgroundTintList =
                    ColorStateList.valueOf(context.getColor(R.color.peach_cream))
            } else {
                binding.badgeRoot.alpha = 0.4f
                binding.badgeIcon.backgroundTintList =
                    ColorStateList.valueOf(context.getColor(R.color.cell_empty))
            }
            // 长按勋章提示解锁条件。
            binding.badgeRoot.setOnLongClickListener {
                val hintRes = if (badge.unlocked) R.string.badge_unlocked_hint
                else R.string.badge_locked_hint
                it.toast(context.getString(hintRes, context.getString(badge.descRes)))
                true
            }
            binding.executePendingBindings()
        }
    }

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<Badge>() {
            override fun areItemsTheSame(oldItem: Badge, newItem: Badge): Boolean =
                oldItem.id == newItem.id

            override fun areContentsTheSame(oldItem: Badge, newItem: Badge): Boolean =
                oldItem == newItem
        }
    }
}
