package com.example.donationapp.ui.donation

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.fragment.app.Fragment
import com.example.donationapp.R
import com.example.donationapp.databinding.FragmentDonationDetailsBinding
import android.widget.Toast

class DonationDetailsFragment : Fragment() {

    private var _binding: FragmentDonationDetailsBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDonationDetailsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupDropdowns()
        setupButtons()
    }

    private fun setupDropdowns() {
        // Category
        val categoryAdapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_dropdown_item_1line,
            resources.getStringArray(R.array.donation_categories)
        )
        binding.dropdownCategory.setAdapter(categoryAdapter)

        // Receiver
        val receiverAdapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_dropdown_item_1line,
            resources.getStringArray(R.array.receivers)
        )
        binding.dropdownReceiver.setAdapter(receiverAdapter)

        // Location
        val locationAdapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_dropdown_item_1line,
            resources.getStringArray(R.array.locations)
        )
        binding.dropdownLocation.setAdapter(locationAdapter)

        // Optional: Click listeners
        binding.dropdownCategory.setOnItemClickListener { _, _, position, _ ->
            Toast.makeText(requireContext(),
                "Selected category: ${categoryAdapter.getItem(position)}",
                Toast.LENGTH_SHORT).show()
        }

        binding.dropdownReceiver.setOnItemClickListener { _, _, position, _ ->
            Toast.makeText(requireContext(),
                "Selected receiver: ${receiverAdapter.getItem(position)}",
                Toast.LENGTH_SHORT).show()
        }

        binding.dropdownLocation.setOnItemClickListener { _, _, position, _ ->
            Toast.makeText(requireContext(),
                "Selected location: ${locationAdapter.getItem(position)}",
                Toast.LENGTH_SHORT).show()
        }
    }

    private fun setupButtons() {
        binding.btnClaimDonate.setOnClickListener {
            Toast.makeText(requireContext(), "Donate Now clicked", Toast.LENGTH_SHORT).show()
        }

        binding.btnChat.setOnClickListener {
            Toast.makeText(requireContext(), "Chat clicked", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
