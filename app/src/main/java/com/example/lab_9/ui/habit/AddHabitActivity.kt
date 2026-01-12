package com.example.lab_9.ui.habit

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.lab_9.R
import com.example.lab_9.databinding.ActivityAddHabitBinding
import com.example.lab_9.viewmodel.HabitActionState
import com.example.lab_9.viewmodel.HabitViewModel

class AddHabitActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityAddHabitBinding
    private val viewModel: HabitViewModel by viewModels()
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddHabitBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        title = "Новая привычка"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        
        setupObservers()
        setupClickListeners()
    }
    
    private fun setupObservers() {
        viewModel.habitActionState.observe(this) { state ->
            when (state) {
                is HabitActionState.Loading -> {
                    showLoading(true)
                }
                is HabitActionState.Created -> {
                    showLoading(false)
                    Toast.makeText(this, "Привычка создана!", Toast.LENGTH_SHORT).show()
                    finish()
                }
                is HabitActionState.Error -> {
                    showLoading(false)
                    Toast.makeText(this, state.message, Toast.LENGTH_SHORT).show()
                }
                else -> {}
            }
        }
    }
    
    private fun setupClickListeners() {
        binding.btnSave.setOnClickListener {
            val title = binding.etTitle.text.toString().trim()
            val description = binding.etDescription.text.toString().trim()
            val targetDays = binding.etTargetDays.text.toString().toIntOrNull() ?: 30
            
            if (title.isEmpty()) {
                binding.tilTitle.error = "Введите название"
                return@setOnClickListener
            }
            
            binding.tilTitle.error = null
            
            val color = when (binding.rgColors.checkedRadioButtonId) {
                R.id.rbRed -> "#FF5722"
                R.id.rbGreen -> "#4CAF50"
                R.id.rbBlue -> "#2196F3"
                else -> "#FF5722"
            }
            
            viewModel.createHabit(
                title = title,
                description = description.ifEmpty { null },
                color = color,
                icon = null,
                frequency = "daily",
                targetDays = targetDays,
                reminderTime = null
            )
        }
    }
    
    private fun showLoading(show: Boolean) {
        binding.progressBar.visibility = if (show) View.VISIBLE else View.GONE
        binding.btnSave.isEnabled = !show
    }
    
    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}

