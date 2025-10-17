package com.example.donationapp.ui.home

import android.os.Bundle
import android.view.*
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.donationapp.R
import com.example.donationapp.databinding.FragmentHomeBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }
    private val db: FirebaseFirestore by lazy { FirebaseFirestore.getInstance() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setHasOptionsMenu(true)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)

        // ✅ Преземи податоци од SharedPreferences
        val sharedPref = requireContext().getSharedPreferences("UserData", 0)
        val name = sharedPref.getString("name", "User")

        // ✅ Прикажи поздрав
        binding.tvGreeting.text = "Hello, $name 👋"

        // ✅ Ако има податоци во Firestore, надополни
        val currentUser = auth.currentUser
        if (currentUser != null) {
            db.collection("users").document(currentUser.uid).get()
                .addOnSuccessListener { document ->
                    val nameFromDb = document.getString("name") ?: name
                    binding.tvGreeting.text = "Hello, $nameFromDb 👋"
                }
        }

        // ✅ Клик листенери за категории
        binding.btnFood.setOnClickListener { showToast("Food clicked") }
        binding.btnClothes.setOnClickListener { showToast("Clothes clicked") }
        binding.btnMoney.setOnClickListener { showToast("Money clicked") }
        binding.btnVolunteers.setOnClickListener { showToast("Volunteers clicked") }
        binding.btnOthers.setOnClickListener { showToast("Others clicked") }

        // ✅ Клик на Trending Donations
        binding.cardFood.setOnClickListener {
            findNavController().navigate(R.id.action_homeFragment_to_foodDetailsFragment)
        }
        binding.cardClothes.setOnClickListener {
            findNavController().navigate(R.id.action_homeFragment_to_clothesDetailsFragment)
        }

        return binding.root
    }

    private fun showToast(msg: String) {
        Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
    }

    // ✅ Toolbar мени (Logout)
    override fun onCreateOptionsMenu(menu: Menu, inflater: MenuInflater) {
        inflater.inflate(R.menu.menu_home, menu)
        super.onCreateOptionsMenu(menu, inflater)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_logout -> {
                auth.signOut()
                Toast.makeText(requireContext(), "Logged out", Toast.LENGTH_SHORT).show()
                findNavController().navigate(R.id.loginFragment)
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
