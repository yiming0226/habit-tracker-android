package com.example.myapplication.ui.profile

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.GridLayoutManager
import com.example.myapplication.R
import com.example.myapplication.ServiceLocator
import com.example.myapplication.databinding.ActivityProfileBinding
import com.example.myapplication.util.ViewModelFactory
import com.example.myapplication.util.toast
import kotlinx.coroutines.launch

class ProfileActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProfileBinding

    private val viewModel: ProfileViewModel by viewModels {
        ViewModelFactory {
            ProfileViewModel(ServiceLocator.habitRepository, ServiceLocator.profilePreferences)
        }
    }

    private val badgeAdapter = BadgeAdapter()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = DataBindingUtil.setContentView(this, R.layout.activity_profile)
        binding.lifecycleOwner = this

        binding.toolbar.setNavigationOnClickListener { finish() }

        binding.recyclerBadges.layoutManager = GridLayoutManager(this, 4)
        binding.recyclerBadges.adapter = badgeAdapter

        binding.switchReminder.setOnClickListener {
            viewModel.setReminder(binding.switchReminder.isChecked)
        }

        binding.buttonSave.setOnClickListener {
            viewModel.saveName(binding.editName.text?.toString().orEmpty())
            binding.root.toast(getString(R.string.profile_saved))
        }

        observe()
    }

    private fun observe() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.displayName.collect { name ->
                        if (binding.editName.text.isNullOrEmpty() && name.isNotEmpty()) {
                            binding.editName.setText(name)
                        }
                    }
                }
                launch {
                    viewModel.reminderEnabled.collect { binding.switchReminder.isChecked = it }
                }
                launch {
                    viewModel.stats.collect { stats ->
                        binding.valueHabits.text = stats.totalHabits.toString()
                        binding.valueCheckins.text = stats.totalCheckIns.toString()
                        binding.valueBest.text = stats.bestStreak.toString()
                    }
                }
                launch {
                    viewModel.badges.collect { badges ->
                        badgeAdapter.submitList(badges)
                        val unlocked = badges.count { it.unlocked }
                        binding.textBadgeProgress.text =
                            getString(R.string.profile_badges_progress, unlocked, badges.size)
                    }
                }
            }
        }
    }
}
