package com.example.rememberme

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.rememberme.databinding.ItemNotificationBinding

class NotificationAdapter(
    private var items: List<NotificationItem>,
    private val onDelete: (NotificationItem) -> Unit,
    private val onToggle: (NotificationItem, Boolean) -> Unit
) : RecyclerView.Adapter<NotificationAdapter.ViewHolder>() {

    class ViewHolder(val binding: ItemNotificationBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemNotificationBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        with(holder.binding) {
            title.text = item.title
            time.text = item.time
            icon.setImageResource(item.iconRes)
            iconBackground.backgroundTintList = ColorStateList.valueOf(item.iconBgColor)
            
            // Unbind listener to prevent triggering it when setting isChecked
            activeSwitch.setOnCheckedChangeListener(null)
            activeSwitch.isChecked = item.isActive
            
            activeSwitch.setOnCheckedChangeListener { _, isChecked ->
                onToggle(item, isChecked)
            }
            
            deleteButton.setOnClickListener {
                onDelete(item)
            }
        }
    }

    override fun getItemCount() = items.size

    fun updateItems(newItems: List<NotificationItem>) {
        this.items = newItems
        notifyDataSetChanged()
    }
}