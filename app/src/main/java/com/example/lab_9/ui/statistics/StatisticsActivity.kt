package com.example.lab_9.ui.statistics

import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import com.example.lab_9.databinding.ActivityStatisticsBinding
import com.example.lab_9.viewmodel.StatisticsState
import com.example.lab_9.viewmodel.StatisticsViewModel

class StatisticsActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityStatisticsBinding
    private val viewModel: StatisticsViewModel by viewModels()
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityStatisticsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        
        setupObservers()
        viewModel.loadStatistics()
    }
    
    private fun setupObservers() {
        viewModel.statisticsState.observe(this) { state ->
            when (state) {
                is StatisticsState.Loading -> {
                    binding.progressBar.visibility = View.VISIBLE
                }
                is StatisticsState.Success -> {
                    binding.progressBar.visibility = View.GONE
                    binding.llStats.removeAllViews()
                    
                    if (state.statistics.isEmpty()) {
                        val emptyText = TextView(this).apply {
                            text = "Нет статистики"
                            textSize = 16f
                            setTextColor(Color.GRAY)
                            gravity = Gravity.CENTER
                            setPadding(16, 16, 16, 16)
                        }
                        binding.llStats.addView(emptyText)
                    } else {
                        state.statistics.forEach { stat ->
                            val cardView = CardView(this).apply {
                                layoutParams = LinearLayout.LayoutParams(
                                    LinearLayout.LayoutParams.MATCH_PARENT,
                                    LinearLayout.LayoutParams.WRAP_CONTENT
                                ).apply {
                                    setMargins(0, 0, 0, 16)
                                }
                                radius = 12f
                                cardElevation = 4f
                                setContentPadding(16, 16, 16, 16)
                            }
                            
                            val textView = TextView(this).apply {
                                text = """
                                    ${stat.habit_title}
                                    
                                    Всего дней: ${stat.total_days}
                                    Выполнено: ${stat.completed_days}
                                    Текущая серия: ${stat.current_streak} 🔥
                                    Лучшая серия: ${stat.longest_streak} 🏆
                                    Процент: ${"%.1f".format(stat.completion_rate)}%
                                """.trimIndent()
                                textSize = 14f
                                setTextColor(Color.BLACK)
                            }
                            
                            cardView.addView(textView)
                            binding.llStats.addView(cardView)
                        }
                    }
                }
                is StatisticsState.Error -> {
                    binding.progressBar.visibility = View.GONE
                    Toast.makeText(this, state.message, Toast.LENGTH_SHORT).show()
                }
                else -> {}
            }
        }
    }
    
    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}

