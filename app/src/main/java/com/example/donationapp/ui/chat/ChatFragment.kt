package com.example.donationapp.ui.chat

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageButton
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.donationapp.R
import com.example.donationapp.model.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import com.google.firebase.firestore.FirebaseFirestore

// ✅ Модел за пораки
data class Message(
    val senderId: String = "",
    val senderName: String = "",
    val receiverId: String = "",
    val text: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

class ChatFragment : Fragment() {

    // ✅ Firebase инстанци
    private lateinit var dbMessages: DatabaseReference
    private val dbUsers = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    // ✅ UI компоненти
    private lateinit var rvMessages: RecyclerView
    private lateinit var rvUsers: RecyclerView
    private lateinit var etMessage: EditText
    private lateinit var btnSend: ImageButton
    private lateinit var tvChatUserName: TextView

    // ✅ Листи и адаптери
    private lateinit var messagesAdapter: MessagesAdapter
    private lateinit var usersAdapter: ChatUsersAdapter
    private val messagesList = mutableListOf<Message>()
    private val usersList = mutableListOf<User>()

    // ✅ Информации за тековниот избран корисник
    private var receiverId: String? = null
    private var receiverName: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        receiverId = arguments?.getString(ARG_USER_ID)
        receiverName = arguments?.getString(ARG_USER_NAME)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_chat, container, false)

        // 🔹 Иницијализација на UI
        rvMessages = view.findViewById(R.id.rvMessages)
        rvUsers = view.findViewById(R.id.rvUsers)
        etMessage = view.findViewById(R.id.etMessage)
        btnSend = view.findViewById(R.id.btnSend)
        tvChatUserName = view.findViewById(R.id.tvChatUserName)

        tvChatUserName.text = receiverName ?: "Chat Room"

        dbMessages = FirebaseDatabase.getInstance().getReference("messages")

        setupUsersRecycler()
        setupMessagesRecycler()
        loadUsers()

        btnSend.setOnClickListener { sendMessage() }

        return view
    }

    // 🔹 RecyclerView за сите корисници
    private fun setupUsersRecycler() {
        usersAdapter = ChatUsersAdapter(usersList) { user ->
            receiverId = user.uid
            receiverName = user.name
            tvChatUserName.text = user.name
            loadMessages()
        }
        rvUsers.layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        rvUsers.adapter = usersAdapter
    }

    // 🔹 RecyclerView за пораки
    private fun setupMessagesRecycler() {
        messagesAdapter = MessagesAdapter(messagesList)
        rvMessages.layoutManager = LinearLayoutManager(requireContext())
        rvMessages.adapter = messagesAdapter
    }

    // 🔹 Вчитување сите регистрирани корисници (освен тековниот)
    private fun loadUsers() {
        val currentUserId = auth.currentUser?.uid ?: return

        dbUsers.collection("users")
            .get()
            .addOnSuccessListener { result ->
                usersList.clear()
                for (doc in result) {
                    val user = doc.toObject(User::class.java)
                    if (user.uid != currentUserId) {
                        usersList.add(user)
                    }
                }
                usersAdapter.notifyDataSetChanged()
            }
    }

    // 🔹 Вчитување пораки помеѓу тековниот и избраниот корисник
    private fun loadMessages() {
        val currentUserId = auth.currentUser?.uid ?: return
        val chatPartnerId = receiverId ?: return

        dbMessages.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                messagesList.clear()
                for (ds in snapshot.children) {
                    val msg = ds.getValue(Message::class.java)
                    if (msg != null &&
                        ((msg.senderId == currentUserId && msg.receiverId == chatPartnerId) ||
                                (msg.senderId == chatPartnerId && msg.receiverId == currentUserId))
                    ) {
                        messagesList.add(msg)
                    }
                }
                messagesList.sortBy { it.timestamp }
                messagesAdapter.notifyDataSetChanged()
                if (messagesList.isNotEmpty()) {
                    rvMessages.scrollToPosition(messagesList.size - 1)
                }
            }

            override fun onCancelled(error: DatabaseError) {}
        })
    }

    // 🔹 Испраќање порака
    private fun sendMessage() {
        val text = etMessage.text.toString().trim()
        val currentUser = auth.currentUser ?: return
        val chatPartnerId = receiverId ?: return
        if (text.isEmpty()) return

        val message = Message(
            senderId = currentUser.uid,
            senderName = currentUser.email ?: "Unknown",
            receiverId = chatPartnerId,
            text = text,
            timestamp = System.currentTimeMillis()
        )

        dbMessages.push().setValue(message)
        etMessage.text.clear()
    }

    companion object {
        private const val ARG_USER_ID = "user_id"
        private const val ARG_USER_NAME = "user_name"

        fun newInstance(user: User): ChatFragment {
            val fragment = ChatFragment()
            val bundle = Bundle().apply {
                putString(ARG_USER_ID, user.uid)
                putString(ARG_USER_NAME, user.name)
            }
            fragment.arguments = bundle
            return fragment
        }
    }
}
