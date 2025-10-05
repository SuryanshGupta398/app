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

class HistoryActivity : Fragment() {

    private lateinit var adapter: HistoryAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.history, container, false)

        val sharedPref = requireContext().getSharedPreferences("UserPrefs",  Context.MODE_PRIVATE)
        val userId = sharedPref.getInt("loggedInUserId", -1)

        val recyclerView = view.findViewById<RecyclerView>(R.id.historyRecycler)
        val noHistoryText = view.findViewById<TextView>(R.id.noHistoryText)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        adapter = HistoryAdapter(requireContext(), mutableListOf())
        recyclerView.adapter = adapter

        if (userId != -1) {
            val db = AppDatabase.getDatabase(requireContext())
            db.historyDao().getHistoryByUserId(userId).observe(viewLifecycleOwner) { list ->
                adapter.updateData(list)
                // Show "No history available" if list is empty
                if (list.isNullOrEmpty()) {
                    recyclerView.visibility = View.GONE
                    noHistoryText.visibility = View.VISIBLE
                } else {
                    recyclerView.visibility = View.VISIBLE
                    noHistoryText.visibility = View.GONE
                }
            }
        } else {
            // No logged-in user
            recyclerView.visibility = View.GONE
            noHistoryText.visibility = View.VISIBLE
        }

        return view
    }
}
