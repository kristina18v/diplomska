package com.example.donationapp.ui.profile

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.donationapp.R
import com.example.donationapp.databinding.FragmentProfileBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    private val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }
    private val db: FirebaseFirestore by lazy { FirebaseFirestore.getInstance() }

    private lateinit var adapter: ProfileListAdapter
    private var showingTasks = true

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)

        adapter = ProfileListAdapter()
        binding.recyclerProfileList.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerProfileList.adapter = adapter

        loadUserData()
        setupButtons()
        setupTabs()

        return binding.root
    }

    /**
     * ✅ Ги вчитува податоците за корисникот
     */
    private fun loadUserData() {
        val sharedPref = requireContext().getSharedPreferences("UserData", 0)
        val savedName = sharedPref.getString("name", null)
        val savedEmail = sharedPref.getString("email", null)

        // Ако веќе има зачувани податоци, прикажи ги
        if (savedName != null && savedEmail != null) {
            binding.tvFullName.text = savedName
            binding.tvEmail.text = savedEmail
        }

        val userId = auth.currentUser?.uid
        if (userId == null) {
            Toast.makeText(requireContext(), "Not logged in!", Toast.LENGTH_SHORT).show()
            return
        }

        val userRef = db.collection("users").document(userId)
        userRef.addSnapshotListener { document, error ->
            if (error != null) {
                Toast.makeText(requireContext(), "Error: ${error.message}", Toast.LENGTH_SHORT).show()
                return@addSnapshotListener
            }

            if (document != null && document.exists()) {
                val name = document.getString("name") ?: savedName ?: "User"
                val email = document.getString("email") ?: savedEmail ?: "No email"
                val role = document.getString("role") ?: "Donor"

                binding.tvFullName.text = name
                binding.tvEmail.text = email
                binding.tvRole.text = "Role: $role"

                // ✅ Зачувај податоци во SharedPreferences
                with(sharedPref.edit()) {
                    putString("name", name)
                    putString("email", email)
                    putString("role", role)
                    apply()
                }
            }
        }

        // default прикажи Tasks
        loadUserActivity()
    }

    /**
     * ✅ Tabs логика (Tasks/Done)
     */
    private fun setupTabs() {
        binding.btnTasks.setOnClickListener {
            showingTasks = true
            loadUserActivity()
        }

        binding.btnDone.setOnClickListener {
            showingTasks = false
            loadUserActivity()
        }
    }

    /**
     * ✅ Вчитување на Tasks/Done од Firestore
     */
    private fun loadUserActivity() {
        val userId = auth.currentUser?.uid ?: return

        if (showingTasks) {
            db.collection("tasks")
                .whereEqualTo("userId", userId)
                .get()
                .addOnSuccessListener { result ->
                    val items = result.map { "📌 Task: " + (it.getString("task") ?: "") }
                    adapter.submitList(items)
                }
                .addOnFailureListener {
                    Toast.makeText(requireContext(), "Failed to load tasks", Toast.LENGTH_SHORT).show()
                }
        } else {
            db.collection("donations")
                .whereEqualTo("userId", userId)
                .get()
                .addOnSuccessListener { result ->
                    val items = result.map { "🎁 Donation: " + (it.getString("item") ?: "") }
                    adapter.submitList(items)
                }
                .addOnFailureListener {
                    Toast.makeText(requireContext(), "Failed to load donations", Toast.LENGTH_SHORT).show()
                }
        }
    }

    /**
     * ✅ Конфигурација на копчиња (Edit, Settings, Logout)
     */
    private fun setupButtons() {
        binding.btnEditProfile.setOnClickListener {
            Toast.makeText(requireContext(), "Edit Profile clicked", Toast.LENGTH_SHORT).show()
        }

        binding.btnSettings.setOnClickListener {
            Toast.makeText(requireContext(), "Settings clicked", Toast.LENGTH_SHORT).show()
        }

        binding.btnLogout.setOnClickListener {
            auth.signOut()
            Toast.makeText(requireContext(), "Logged out", Toast.LENGTH_SHORT).show()
            findNavController().navigate(R.id.loginFragment)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
