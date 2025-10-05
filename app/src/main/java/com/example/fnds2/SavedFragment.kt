package com.example.fnds2

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import db.AppDatabase

class SavedFragment : Fragment() {

    private lateinit var adapter: SavedAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.saved, container, false)

        val sharedPref = requireContext().getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)
        val userId = sharedPref.getInt("loggedInUserId", -1)

        val recyclerView = view.findViewById<RecyclerView>(R.id.savedRecycler)
        val noSavedText = view.findViewById<TextView>(R.id.noSavedText) // 👈 add this in saved.xml
        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        adapter = SavedAdapter(requireContext(), mutableListOf())
        recyclerView.adapter = adapter

        if (userId != -1) {
            val db = AppDatabase.getDatabase(requireContext())
            db.savedDao().getSavedByUserId(userId).observe(viewLifecycleOwner) { list ->
                adapter.updateData(list)

                // Empty state
                if (list.isNullOrEmpty()) {
                    recyclerView.visibility = View.GONE
                    noSavedText.visibility = View.VISIBLE
                } else {
                    recyclerView.visibility = View.VISIBLE
                    noSavedText.visibility = View.GONE
                }
            }
        } else {
            recyclerView.visibility = View.GONE
            noSavedText.visibility = View.VISIBLE
        }

        return view
    }
}
