package com.example.sampletaskapp.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.sampletaskapp.R
import com.example.sampletaskapp.data.model.TaskRecord
import com.example.sampletaskapp.databinding.TaskHistoryItemBinding
import java.text.SimpleDateFormat
import java.util.Locale

class HistoryAdapter(private val list: List<TaskRecord>) :
    RecyclerView.Adapter<HistoryAdapter.Holder>() {

    inner class Holder(view: View) : RecyclerView.ViewHolder(view) {
        val binding = TaskHistoryItemBinding.bind(view)

        fun bind(item: TaskRecord) {
            // ID formatting - first 6 characters
            binding.tvTaskId.text = "Task - ${item.id.take(6).uppercase()}"

            val formattedTime = formatDateTime(item.timestamp)

            binding.tvTaskInfo.text =
                "Duration ${item.durationSec} sec | $formattedTime"
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.task_history_item, parent, false)
        return Holder(view)
    }

    override fun onBindViewHolder(holder: Holder, position: Int) {
        holder.bind(list[position])
    }

    override fun getItemCount(): Int = list.size

    private fun formatDateTime(input: String): String {
        return try {
            val parser = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault())
            val formatter = SimpleDateFormat("dd MMM, yyyy | HH:mm", Locale.getDefault())
            val date = parser.parse(input)
            formatter.format(date!!)
        } catch (e: Exception) {
            input
        }
    }
}
