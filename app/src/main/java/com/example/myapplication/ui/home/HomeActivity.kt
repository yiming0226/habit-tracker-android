package com.example.myapplication.ui.home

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
import com.example.myapplication.databinding.ActivityHomeBinding
import com.example.myapplication.ui.detail.HabitDetailActivity
import com.example.myapplication.ui.edit.EditHabitActivity
import com.example.myapplication.ui.profile.ProfileActivity
import com.example.myapplication.util.ViewModelFactory
import com.example.myapplication.util.hide
import com.example.myapplication.util.show
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class HomeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHomeBinding

    private val viewModel: HomeViewModel by viewModels {
        ViewModelFactory { HomeViewModel(ServiceLocator.habitRepository) }
    }

    private val adapter = HomeAdapter(
        onHabitClick = { habitId ->
            startActivity(HabitDetailActivity.intent(this, habitId))
        },
        onCheckClick = { habitId -> viewModel.toggleCheck(habitId) }
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = DataBindingUtil.setContentView(this, R.layout.activity_home)
        binding.lifecycleOwner = this

        setSupportActionBar(binding.toolbar)
        binding.recyclerHabits.layoutManager = LinearLayoutManager(this)
        binding.recyclerHabits.adapter = adapter

        binding.fabAdd.setOnClickListener {
            startActivity(EditHabitActivity.intentNew(this))
        }

        binding.swipeRefresh.setOnRefreshListener { viewModel.refreshManual() }

        observeState()
    }

    private fun observeState() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                // 列表数据
                launch {
                    viewModel.items.collect { items ->
                        adapter.submitList(items)
                        val hasHabit = items.any { it is HomeListItem.HabitRow }
                        if (hasHabit) binding.textEmpty.hide() else binding.textEmpty.show()
                    }
                }
                // 下拉刷新的转圈状态
                launch {
                    viewModel.isRefreshing.collect { binding.swipeRefresh.isRefreshing = it }
                }
                // 前台时定时从后端同步：进入页面(onResume)立即静默刷新一次，之后每 30s 再拉。
                // repeatOnLifecycle 在切到后台(STOP)时会取消这个循环，回到前台再重启。
                launch {
                    while (true) {
                        viewModel.refresh()
                        delay(REFRESH_INTERVAL_MS)
                    }
                }
            }
        }
    }

    override fun onCreateOptionsMenu(menu: android.view.Menu): Boolean {
        menuInflater.inflate(R.menu.menu_home, menu)
        return true
    }

    override fun onOptionsItemSelected(item: android.view.MenuItem): Boolean {
        return if (item.itemId == R.id.action_profile) {
            startActivity(Intent(this, ProfileActivity::class.java))
            true
        } else {
            super.onOptionsItemSelected(item)
        }
    }

    companion object {
        /** 首页前台静默轮询同步间隔（30 秒，兼顾实时性与省电）。 */
        private const val REFRESH_INTERVAL_MS = 30_000L
    }
}
