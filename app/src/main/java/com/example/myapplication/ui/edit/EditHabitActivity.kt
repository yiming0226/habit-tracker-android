package com.example.myapplication.ui.edit

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.myapplication.R
import com.example.myapplication.ServiceLocator
import com.example.myapplication.data.local.entity.Habit
import com.example.myapplication.data.model.Category
import com.example.myapplication.databinding.ActivityEditHabitBinding
import com.example.myapplication.databinding.DialogCategoryPickerBinding
import com.example.myapplication.ui.detail.HabitDetailActivity
import com.example.myapplication.util.ViewModelFactory
import com.example.myapplication.util.toast
import com.google.android.material.bottomsheet.BottomSheetDialog
import kotlinx.coroutines.launch

class EditHabitActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEditHabitBinding

    private val habitId: Long by lazy { intent.getLongExtra(EXTRA_HABIT_ID, 0L) }

    private val viewModel: EditHabitViewModel by viewModels {
        ViewModelFactory { EditHabitViewModel(ServiceLocator.habitRepository, habitId) }
    }

    private var selectedCategory: Category = Category.DEFAULT

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = DataBindingUtil.setContentView(this, R.layout.activity_edit_habit)
        binding.lifecycleOwner = this

        binding.toolbar.setTitle(
            if (viewModel.isEditing) R.string.edit_title_edit else R.string.edit_title_new
        )
        binding.toolbar.setNavigationOnClickListener { finish() }

        updateCategoryRow()
        binding.categoryRow.setOnClickListener { showCategoryPicker() }

        binding.buttonSave.setOnClickListener {
            viewModel.save(
                name = binding.editName.text?.toString().orEmpty(),
                category = selectedCategory.key,
                note = binding.editNote.text?.toString().orEmpty()
            )
        }

        observe()
    }

    private fun observe() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch { viewModel.existing.collect { it?.let(::prefill) } }
                launch {
                    viewModel.events.collect { event ->
                        when (event) {
                            is EditEvent.Saved -> {
                                // 首次创建后先去详情页，按返回再回首页；编辑则直接返回。
                                if (event.isNew) {
                                    startActivity(
                                        HabitDetailActivity.intent(
                                            this@EditHabitActivity, event.habitId
                                        )
                                    )
                                }
                                finish()
                            }
                            EditEvent.EmptyName ->
                                binding.root.toast(getString(R.string.error_name_empty))
                        }
                    }
                }
            }
        }
    }

    private fun prefill(habit: Habit) {
        if (binding.editName.text.isNullOrEmpty()) binding.editName.setText(habit.name)
        if (binding.editNote.text.isNullOrEmpty()) binding.editNote.setText(habit.note)
        selectedCategory = Category.fromKey(habit.category)
        updateCategoryRow()
    }

    /** 把当前选中的分类同步到「选择分类」那一行上。 */
    private fun updateCategoryRow() {
        binding.categoryIcon.setImageResource(selectedCategory.iconRes)
        binding.categoryValue.text = getString(selectedCategory.labelRes)
    }

    /** 点击分类行，弹出底部选择器，列出 10 个种类。 */
    private fun showCategoryPicker() {
        val sheet = BottomSheetDialog(this)
        val sheetBinding = DialogCategoryPickerBinding.inflate(layoutInflater)
        sheetBinding.recyclerCategories.layoutManager = LinearLayoutManager(this)
        sheetBinding.recyclerCategories.adapter =
            CategoryOptionAdapter(selectedCategory.key) { picked ->
                selectedCategory = picked
                updateCategoryRow()
                sheet.dismiss()
            }.also { it.submitList(Category.entries.toList()) }
        sheet.setContentView(sheetBinding.root)
        sheet.show()
    }

    companion object {
        private const val EXTRA_HABIT_ID = "extra_habit_id"

        fun intentNew(context: Context): Intent =
            Intent(context, EditHabitActivity::class.java)

        fun intentEdit(context: Context, habitId: Long): Intent =
            Intent(context, EditHabitActivity::class.java).putExtra(EXTRA_HABIT_ID, habitId)
    }
}
