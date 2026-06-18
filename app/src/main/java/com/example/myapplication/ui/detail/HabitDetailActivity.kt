package com.example.myapplication.ui.detail

import android.content.Context
import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.GridLayoutManager
import com.example.myapplication.R
import com.example.myapplication.ServiceLocator
import com.example.myapplication.data.model.Category
import com.example.myapplication.data.model.HabitWithStats
import com.example.myapplication.databinding.ActivityHabitDetailBinding
import com.example.myapplication.ui.edit.EditHabitActivity
import com.example.myapplication.util.ViewModelFactory
import kotlinx.coroutines.launch

class HabitDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHabitDetailBinding

    private val habitId: Long by lazy { intent.getLongExtra(EXTRA_HABIT_ID, 0L) }

    private val viewModel: HabitDetailViewModel by viewModels {
        ViewModelFactory { HabitDetailViewModel(ServiceLocator.habitRepository, habitId) }
    }

    private var accentColor: Int = 0
    private var dayAdapter: DayCellAdapter? = null
    private var latestDays: List<DayCell> = emptyList()
    private var hasLoaded = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = DataBindingUtil.setContentView(this, R.layout.activity_habit_detail)
        binding.lifecycleOwner = this

        setSupportActionBar(binding.toolbar)
        binding.toolbar.setNavigationOnClickListener { finish() }

        accentColor = getColor(R.color.sky_blue)
        binding.recyclerDays.layoutManager = GridLayoutManager(this, 7)
        rebuildDayAdapter()

        binding.buttonCheckToday.setOnClickListener { viewModel.toggleToday() }

        observe()
    }

    private fun observe() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.habit.collect { habit ->
                        when {
                            habit != null -> {
                                hasLoaded = true
                                render(habit)
                            }
                            // 已经展示过数据后又变 null，说明习惯被删除了，关闭页面。
                            hasLoaded -> finish()
                            // 首次的 null 只是数据还没从 Room 加载出来，忽略。
                        }
                    }
                }
                launch {
                    viewModel.days.collect { days ->
                        latestDays = days
                        dayAdapter?.submitList(days)
                    }
                }
            }
        }
    }

    private fun render(state: HabitWithStats) {
        val color = getColor(R.color.sky_blue)
        if (color != accentColor) {
            accentColor = color
            rebuildDayAdapter()
        }
        val category = Category.fromKey(state.habit.category)
        binding.imageCover.setImageResource(category.coverRes)
        binding.imageBadge.setImageResource(category.iconRes)
        // 封面只显示习惯名称，不再显示分类。
        binding.textName.text = state.habit.name
        // 谚语：按分类显示定制金句。
        binding.textQuote.text = getString(category.quoteRes)
        // 备注：填写了描述才显示，放在封面习惯名下方。
        if (state.habit.note.isBlank()) {
            binding.textNoteHero.visibility = View.GONE
        } else {
            binding.textNoteHero.visibility = View.VISIBLE
            binding.textNoteHero.text = state.habit.note
        }
        binding.valueCurrent.text = state.currentStreak.toString()
        binding.valueLongest.text = state.longestStreak.toString()
        binding.valueTotal.text = state.totalCheckIns.toString()

        binding.buttonCheckToday.backgroundTintList = ColorStateList.valueOf(color)
        binding.buttonCheckToday.setText(
            if (state.checkedToday) R.string.action_checked_today else R.string.action_check_today
        )
    }

    private fun rebuildDayAdapter() {
        dayAdapter = DayCellAdapter(accentColor).also {
            binding.recyclerDays.adapter = it
            it.submitList(latestDays)
        }
    }

    override fun onCreateOptionsMenu(menu: android.view.Menu): Boolean {
        menuInflater.inflate(R.menu.menu_detail, menu)
        return true
    }

    override fun onOptionsItemSelected(item: android.view.MenuItem): Boolean = when (item.itemId) {
        R.id.action_edit -> {
            startActivity(EditHabitActivity.intentEdit(this, habitId))
            true
        }
        R.id.action_delete -> {
            confirmDelete()
            true
        }
        else -> super.onOptionsItemSelected(item)
    }

    private fun confirmDelete() {
        AlertDialog.Builder(this)
            .setTitle(R.string.delete_confirm_title)
            .setMessage(R.string.delete_confirm_msg)
            .setNegativeButton(R.string.action_cancel, null)
            .setPositiveButton(R.string.action_delete) { _, _ ->
                viewModel.delete()
                finish()
            }
            .show()
    }

    companion object {
        private const val EXTRA_HABIT_ID = "extra_habit_id"

        fun intent(context: Context, habitId: Long): Intent =
            Intent(context, HabitDetailActivity::class.java).putExtra(EXTRA_HABIT_ID, habitId)
    }
}
