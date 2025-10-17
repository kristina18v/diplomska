package com.example.donationapp.ui.clothes

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.donationapp.R

class ClothesDetailsFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Прикажи го layout-от
        return inflater.inflate(R.layout.fragment_clothes_details, container, false)
    }
}
