package com.example.rememberme

import android.app.Activity
import android.content.Intent
import android.media.RingtoneManager
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.rememberme.databinding.FragmentSecondBinding

class SecondFragment : Fragment() {

    private var _binding: FragmentSecondBinding? = null
    private val binding get() = _binding!!
    private lateinit var repository: NotificationRepository
    
    private var selectedSoundUri: Uri? = null

    private val ringtonePickerLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val uri = result.data?.getParcelableExtra<Uri>(RingtoneManager.EXTRA_RINGTONE_PICKED_URI)
            if (uri != null) {
                selectedSoundUri = uri
                val ringtone = RingtoneManager.getRingtone(requireContext(), uri)
                binding.soundEditText.setText(ringtone.getTitle(requireContext()))
            } else {
                selectedSoundUri = null
                binding.soundEditText.setText("Silent")
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSecondBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        repository = NotificationRepository(requireContext())
        
        binding.toolbar.setNavigationOnClickListener {
            findNavController().navigateUp()
        }

        binding.soundEditText.setOnClickListener {
            val intent = Intent(RingtoneManager.ACTION_RINGTONE_PICKER).apply {
                putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_NOTIFICATION)
                putExtra(RingtoneManager.EXTRA_RINGTONE_TITLE, "Select Notification Sound")
                putExtra(RingtoneManager.EXTRA_RINGTONE_EXISTING_URI, selectedSoundUri)
                putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_DEFAULT, true)
                putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, true)
            }
            ringtonePickerLauncher.launch(intent)
        }

        binding.buttonSave.setOnClickListener {
            saveNotification()
        }
    }

    private fun saveNotification() {
        val title = binding.titleEditText.text.toString().trim()
        val intervalText = binding.intervalEditText.text.toString().trim()
        val interval = intervalText.toIntOrNull() ?: 0

        if (title.isEmpty()) {
            binding.titleEditText.error = "Title is required"
            return
        }

        if (interval <= 0) {
            binding.intervalEditText.error = "Enter a valid number"
            return
        }

        val checkedId = binding.categoryChipGroup.checkedChipId
        val (iconRes, iconColor) = when (checkedId) {
            binding.chipStar.id -> android.R.drawable.btn_star_big_on to R.color.cat_medical
            binding.chipPlay.id -> android.R.drawable.ic_media_play to R.color.cat_gym
            binding.chipCheck.id -> android.R.drawable.checkbox_on_background to R.color.cat_report
            binding.chipCompass.id -> android.R.drawable.ic_menu_compass to R.color.cat_dinner
            else -> android.R.drawable.ic_lock_idle_alarm to R.color.cat_meeting
        }

        val id = (System.currentTimeMillis() % Int.MAX_VALUE).toInt()
        val toneName = binding.soundEditText.text.toString()
        
        val newNotification = NotificationItem(
            id = id,
            title = title,
            time = "Every $interval min",
            repeat = "Recurrent",
            tone = toneName,
            iconRes = iconRes,
            iconBgColor = ContextCompat.getColor(requireContext(), iconColor),
            isActive = true,
            intervalMinutes = interval,
            soundUri = selectedSoundUri?.toString()
        )

        repository.saveNotification(newNotification)
        AlarmHelper.scheduleAlarm(requireContext(), id, title, interval, toneName, selectedSoundUri?.toString())

        Toast.makeText(requireContext(), "Saved", Toast.LENGTH_SHORT).show()
        findNavController().navigateUp()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}