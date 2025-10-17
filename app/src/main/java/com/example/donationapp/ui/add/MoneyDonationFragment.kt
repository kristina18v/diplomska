package com.example.donationapp.ui.add

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.donationapp.databinding.FragmentMoneyDonationBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.util.*

class MoneyDonationFragment : Fragment() {

    private var _binding: FragmentMoneyDonationBinding? = null
    private val binding get() = _binding!!

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    private val receiverNames = mutableListOf<String>()
    private val receiverIds = mutableMapOf<String, String>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMoneyDonationBinding.inflate(inflater, container, false)

        setupReceiversSpinner()
        setupSlider()
        setupDonateButton()

        return binding.root
    }

    private fun setupReceiversSpinner() {
        db.collection("users").get().addOnSuccessListener { documents ->
            receiverNames.clear()
            receiverIds.clear()
            for (doc in documents) {
                val name = doc.getString("name") ?: "Unnamed"
                receiverNames.add(name)
                receiverIds[name] = doc.id
            }
            val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, receiverNames)
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            binding.spinnerReceivers.adapter = adapter
        }.addOnFailureListener {
            Toast.makeText(requireContext(), "Error loading users: ${it.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun setupSlider() {
        binding.sliderAmount.addOnChangeListener { _, value, _ ->
            binding.etCustomAmount.setText(value.toInt().toString())
        }
    }

    private fun setupDonateButton() {
        binding.btnDonate.setOnClickListener {
            val amountStr = binding.etCustomAmount.text.toString()
            if (amountStr.isEmpty()) {
                Toast.makeText(requireContext(), "Enter an amount", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val amount = amountStr.toInt()
            val receiverName = binding.spinnerReceivers.selectedItem as? String
            val receiverId = receiverIds[receiverName]
            if (receiverId == null) {
                Toast.makeText(requireContext(), "Select a valid receiver", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val paymentMethod = when (binding.radioPaymentMethod.checkedRadioButtonId) {
                binding.rbCard.id -> "Credit Card"
                binding.rbPaypal.id -> "PayPal"
                else -> "Unknown"
            }

            val donorId = auth.currentUser?.uid ?: run {
                Toast.makeText(requireContext(), "Not logged in", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val donation = hashMapOf(
                "amount" to amount,
                "donorId" to donorId,
                "receiverId" to receiverId,
                "timestamp" to Date(),
                "paymentMethod" to paymentMethod
            )

            db.collection("donations").add(donation)
                .addOnSuccessListener {
                    Toast.makeText(requireContext(), "Donated $$amount to $receiverName 🎉", Toast.LENGTH_SHORT).show()
                    // Ажурирање на донаторски броеви
                    val userRef = db.collection("users").document(donorId)
                    db.runTransaction { transaction ->
                        val snapshot = transaction.get(userRef)
                        val donationsMade = snapshot.getLong("donationsMade") ?: 0
                        val moneyDonated = snapshot.getLong("moneyDonated") ?: 0
                        transaction.update(userRef, "donationsMade", donationsMade + 1)
                        transaction.update(userRef, "moneyDonated", moneyDonated + amount)
                    }
                }
                .addOnFailureListener {
                    Toast.makeText(requireContext(), "Error donating: ${it.message}", Toast.LENGTH_SHORT).show()
                }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
