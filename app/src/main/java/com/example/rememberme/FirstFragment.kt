package com.example.rememberme

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.rememberme.databinding.FragmentFirstBinding

class FirstFragment : Fragment() {

    private var _binding: FragmentFirstBinding? = null
    private val binding get() = _binding!!
    private lateinit var repository: NotificationRepository
    private lateinit var adapter: NotificationAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentFirstBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        repository = NotificationRepository(requireContext())
        
        setupRecyclerView()
        
        binding.fab.setOnClickListener {
            findNavController().navigate(R.id.action_FirstFragment_to_SecondFragment)
        }
    }

    private fun setupRecyclerView() {
        adapter = NotificationAdapter(
            items = repository.getNotifications(),
            onDelete = { item ->
                repository.deleteNotification(item.id)
                AlarmHelper.cancelAlarm(requireContext(), item.id)
                adapter.updateItems(repository.getNotifications())
            },
            onToggle = { item, isChecked ->
                val updatedItem = item.copy(isActive = isChecked)
                repository.saveNotification(updatedItem)
                
                if (isChecked) {
                    AlarmHelper.scheduleAlarm(requireContext(), item.id, item.title, item.intervalMinutes, item.tone, item.soundUri)
                } else {
                    AlarmHelper.cancelAlarm(requireContext(), item.id)
                }
            }
        )
        binding.recyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerView.adapter = adapter
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}