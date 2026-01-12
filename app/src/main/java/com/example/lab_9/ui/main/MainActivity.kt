package com.example.lab_9.ui.main

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.lab_9.R
import com.example.lab_9.adapter.HabitAdapter
import com.example.lab_9.databinding.ActivityMainBinding
import com.example.lab_9.models.Habit
import com.example.lab_9.ui.auth.LoginActivity
import com.example.lab_9.ui.habit.AddHabitActivity
import com.example.lab_9.ui.habit.HabitDetailActivity
import com.example.lab_9.ui.statistics.StatisticsActivity
import com.example.lab_9.viewmodel.AuthViewModel
import com.example.lab_9.viewmodel.HabitActionState
import com.example.lab_9.viewmodel.HabitViewModel
import com.example.lab_9.viewmodel.HabitsState
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityMainBinding
    private val habitViewModel: HabitViewModel by viewModels()
    private val authViewModel: AuthViewModel by viewModels()
    private lateinit var habitAdapter: HabitAdapter
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setSupportActionBar(binding.toolbar)
        
        setupRecyclerView()
        setupObservers()
        setupClickListeners()
        
        habitViewModel.loadHabits()
    }
    
    private fun setupRecyclerView() {
        habitAdapter = HabitAdapter(
            habits = emptyList(),
            completedHabitIds = emptySet(),
            onHabitClick = { habit ->
                val intent = Intent(this, HabitDetailActivity::class.java)
                intent.putExtra("habit_id", habit.id)
                startActivity(intent)
            },
            onCheckClick = { habit ->
                showLogDialog(habit)
            }
        )
        
        binding.recyclerView.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = habitAdapter
        }
    }
    
    private fun setupObservers() {
        habitViewModel.habitsState.observe(this) { state ->
            when (state) {
                is HabitsState.Loading -> {
                    showLoading(true)
                }
                is HabitsState.Success -> {
                    showLoading(false)
                    binding.swipeRefresh.isRefreshing = false
                    if (state.habits.isEmpty()) {
                        binding.tvEmpty.visibility = View.VISIBLE
                        binding.recyclerView.visibility = View.GONE
                    } else {
                        binding.tvEmpty.visibility = View.GONE
                        binding.recyclerView.visibility = View.VISIBLE
                        
                        // Загружаем статус выполнения на сегодня
                        loadCompletionStatus(state.habits)
                    }
                }
                is HabitsState.Error -> {
                    showLoading(false)
                    binding.swipeRefresh.isRefreshing = false
                    Toast.makeText(this, state.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
        
        habitViewModel.habitActionState.observe(this) { state ->
            when (state) {
                is HabitActionState.Logged -> {
                    Toast.makeText(this, "Привычка выполнена! 🎉", Toast.LENGTH_SHORT).show()
                    // Перезагружаем список для обновления статуса
                    habitViewModel.loadHabits()
                }
                is HabitActionState.Error -> {
                    Toast.makeText(this, state.message, Toast.LENGTH_SHORT).show()
                }
                else -> {}
            }
        }
    }
    
    private fun loadCompletionStatus(habits: List<Habit>) {
        // Проверяем, какие привычки выполнены сегодня
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val completedIds = mutableSetOf<Int>()
        
        // Для каждой привычки проверяем логи на сегодня
        lifecycleScope.launch {
            try {
                val repository = com.example.lab_9.repository.HabitRepository()
                habits.forEach { habit ->
                    val response = repository.getHabitLogs(habit.id, today, today)
                    if (response.isSuccessful && response.body() != null) {
                        val logs = response.body()!!
                        if (logs.any { it.completed }) {
                            completedIds.add(habit.id)
                        }
                    }
                }
                // Обновляем адаптер с информацией о выполненных привычках
                habitAdapter.updateHabits(habits, completedIds)
            } catch (e: Exception) {
                // Если ошибка, просто показываем без статуса
                habitAdapter.updateHabits(habits)
            }
        }
    }
    
    private fun setupClickListeners() {
        binding.fabAdd.setOnClickListener {
            startActivity(Intent(this, AddHabitActivity::class.java))
        }
        
        binding.fabStats.setOnClickListener {
            startActivity(Intent(this, StatisticsActivity::class.java))
        }
        
        binding.swipeRefresh.setOnRefreshListener {
            habitViewModel.loadHabits()
        }
    }
    
    private fun showLogDialog(habit: Habit) {
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        
        AlertDialog.Builder(this)
            .setTitle(habit.title)
            .setMessage("Отметить выполнение на сегодня?")
            .setPositiveButton("Да") { _, _ ->
                habitViewModel.logHabit(habit.id, today, true)
            }
            .setNegativeButton("Отмена", null)
            .show()
    }
    
    private fun showLoading(show: Boolean) {
        binding.progressBar.visibility = if (show) View.VISIBLE else View.GONE
    }
    
    override fun onResume() {
        super.onResume()
        habitViewModel.loadHabits()
    }
    
    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }
    
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_logout -> {
                authViewModel.logout()
                startActivity(Intent(this, LoginActivity::class.java))
                finish()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}

