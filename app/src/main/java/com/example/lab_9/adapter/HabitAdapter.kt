package com.example.lab_9.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.lab_9.R
import com.example.lab_9.databinding.ItemHabitBinding
import com.example.lab_9.models.Habit
import java.text.SimpleDateFormat
import java.util.*

class HabitAdapter(
    private var habits: List<Habit>,
    private var completedHabitIds: Set<Int> = emptySet(),
    private val onHabitClick: (Habit) -> Unit,
    private val onCheckClick: (Habit) -> Unit
) : RecyclerView.Adapter<HabitAdapter.HabitViewHolder>() {
    
    inner class HabitViewHolder(private val binding: ItemHabitBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(habit: Habit, isCompleted: Boolean) {
            binding.tvHabitTitle.text = habit.title
            binding.tvHabitDescription.text = habit.description ?: ""
            binding.tvFrequency.text = habit.frequency.uppercase()
            binding.tvTargetDays.text = "${habit.target_days} дней"
            
            // Визуальная индикация выполнения
            if (isCompleted) {
                // Привычка выполнена сегодня
                binding.btnCheck.text = "✓"
                binding.btnCheck.setBackgroundColor(Color.parseColor("#4CAF50"))
                binding.btnCheck.setTextColor(Color.WHITE)
                binding.tvCompletedBadge.visibility = View.VISIBLE
                binding.tvCompletedBadge.text = "Выполнено ✓"
                
                // Делаем карточку чуть прозрачнее
                binding.cardView.alpha = 0.8f
            } else {
                // Привычка не выполнена
                binding.btnCheck.text = "✓"
                binding.btnCheck.setBackgroundColor(Color.parseColor("#E0E0E0"))
                binding.btnCheck.setTextColor(Color.parseColor("#757575"))
                binding.tvCompletedBadge.visibility = View.GONE
                
                // Полная непрозрачность
                binding.cardView.alpha = 1.0f
            }
            
            // Установка цвета карточки
            habit.color?.let {
                try {
                    val color = Color.parseColor(it)
                    binding.cardView.setCardBackgroundColor(color)
                } catch (e: Exception) {
                    // Используем цвет по умолчанию
                }
            }
            
            binding.root.setOnClickListener {
                onHabitClick(habit)
            }
            
            binding.btnCheck.setOnClickListener {
                if (!isCompleted) {
                    onCheckClick(habit)
                }
            }
        }
    }
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HabitViewHolder {
        val binding = ItemHabitBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return HabitViewHolder(binding)
    }
    
    override fun onBindViewHolder(holder: HabitViewHolder, position: Int) {
        val habit = habits[position]
        val isCompleted = completedHabitIds.contains(habit.id)
        holder.bind(habit, isCompleted)
    }
    
    override fun getItemCount() = habits.size
    
    fun updateHabits(newHabits: List<Habit>, completedIds: Set<Int> = emptySet()) {
        habits = newHabits
        completedHabitIds = completedIds
        notifyDataSetChanged()
    }
}

