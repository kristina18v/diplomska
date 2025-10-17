package com.example.donationapp.ui.chat

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.donationapp.R
import com.example.donationapp.databinding.FragmentContactBinding
import com.example.donationapp.model.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class ContactFragment : Fragment() {

    private var _binding: FragmentContactBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: ContactAdapter
    private val users = mutableListOf<User>()

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentContactBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Иницијализација на RecyclerView
        adapter = ContactAdapter(users) { user ->
            // Отвори ChatFragment со избраниот корисник
            val fragment = ChatFragment.newInstance(user)
            parentFragmentManager.beginTransaction()
                .replace(R.id.nav_host_fragment, fragment)
                .addToBackStack(null)
                .commit()
        }

        binding.recyclerViewContacts.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerViewContacts.adapter = adapter

        // Вчитување на корисници од Firestore
        loadUsers()
    }

    private fun loadUsers() {
        val currentUserId = auth.currentUser?.uid
        Log.d("ContactDebug", "Current user UID: $currentUserId")

        db.collection("users")
            .get()
            .addOnSuccessListener { result ->
                users.clear()
                for (document in result) {
                    val user = document.toObject(User::class.java)
                    Log.d("ContactDebug", "Found user: ${user.name}, UID: ${user.uid}")
                    if (user.uid != currentUserId) { // исклучи го тековниот корисник
                        users.add(user)
                        Log.d("ContactDebug", "Added user: ${user.name}")
                    }
                }
                Log.d("ContactDebug", "Total users added: ${users.size}")
                adapter.notifyDataSetChanged()
            }
            .addOnFailureListener { e ->
                e.printStackTrace()
            }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
