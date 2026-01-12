package com.example.lab_9.ui.habit

import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.lab_9.databinding.ActivityHabitDetailBinding
import com.example.lab_9.viewmodel.HabitActionState
import com.example.lab_9.viewmodel.HabitViewModel
import com.example.lab_9.viewmodel.StatisticsState
import com.example.lab_9.viewmodel.StatisticsViewModel

class HabitDetailActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityHabitDetailBinding
    private val habitViewModel: HabitViewModel by viewModels()
    private val statsViewModel: StatisticsViewModel by viewModels()
    private var habitId: Int = -1
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHabitDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        habitId = intent.getIntExtra("habit_id", -1)
        if (habitId == -1) {
            Toast.makeText(this, "Ошибка загрузки", Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        
        setupObservers()
        setupClickListeners()
        
        statsViewModel.loadHabitStatistics(habitId)
    }
    
    private fun setupObservers() {
        statsViewModel.statisticsState.observe(this) { state ->
            when (state) {
                is StatisticsState.HabitStatSuccess -> {
                    val stats = state.statistics
                    binding.tvTitle.text = stats.habit_title
                    binding.tvDescription.text = "Всего дней: ${stats.total_days}\nВыполнено: ${stats.completed_days}"
                    binding.tvInfo.text = """
                        Текущая серия: ${stats.current_streak} дней
                        Лучшая серия: ${stats.longest_streak} дней
                        Процент выполнения: ${"%.1f".format(stats.completion_rate)}%
                    """.trimIndent()
                }
                is StatisticsState.Error -> {
                    Toast.makeText(this, state.message, Toast.LENGTH_SHORT).show()
                }
                else -> {}
            }
        }
        
        habitViewModel.habitActionState.observe(this) { state ->
            when (state) {
                is HabitActionState.Deleted -> {
                    Toast.makeText(this, "Привычка удалена", Toast.LENGTH_SHORT).show()
                    finish()
                }
                is HabitActionState.Error -> {
                    Toast.makeText(this, state.message, Toast.LENGTH_SHORT).show()
                }
                else -> {}
            }
        }
    }
    
    private fun setupClickListeners() {
        binding.btnDelete.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Удалить привычку?")
                .setMessage("Это действие нельзя отменить")
                .setPositiveButton("Удалить") { _, _ ->
                    habitViewModel.deleteHabit(habitId)
                }
                .setNegativeButton("Отмена", null)
                .show()
        }
    }
    
    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}

