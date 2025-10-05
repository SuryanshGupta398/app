package com.example.fnds2

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.RecyclerView
import models.History
import androidx.core.net.toUri
import db.AppDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class HistoryAdapter(private val context: Context, private val list: MutableList<History>) :
    RecyclerView.Adapter<HistoryAdapter.HistoryViewHolder>() {

    class HistoryViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val title: TextView = itemView.findViewById(R.id.historyTitle)
        val url: TextView = itemView.findViewById(R.id.historyUrl)
        val time: TextView = itemView.findViewById(R.id.historyTime)
        val deleteBtn: ImageButton = itemView.findViewById(R.id.deleteBtn)
    }

    fun updateData(newList: List<History>) {
        list.clear()
        list.addAll(newList)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HistoryViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.history_item, parent, false)
        return HistoryViewHolder(view)
    }

    override fun onBindViewHolder(holder: HistoryViewHolder, position: Int) {
        val item = list[position]
        holder.title.text = item.title ?: "No Title"
        holder.url.text = item.url
        holder.time.text = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
            .format(Date(item.time))

        holder.url.setOnClickListener {
            val intent = Intent(Intent.ACTION_VIEW, item.url.toUri())
            context.startActivity(intent)
        }
        holder.deleteBtn.setOnClickListener {
            val dialog = AlertDialog.Builder(context)
                .setTitle("Delete History")
                .setMessage("Are you sure you want to delete this item?")
                .setPositiveButton("Yes") { dialogInterface, _ ->
                    CoroutineScope(Dispatchers.IO).launch {
                        val db = AppDatabase.getDatabase(context)
                        db.historyDao().deleteById(item.id)
                        (context as? android.app.Activity)?.runOnUiThread {
                            list.removeAt(position)
                            notifyItemRemoved(position)
                            notifyItemRangeChanged(position, list.size)
                        }
                    }
                    Toast.makeText(context, "Deleted successfully", Toast.LENGTH_SHORT).show()
                    dialogInterface.dismiss()
                }
                .setNegativeButton("No") { dialogInterface, _ ->
                    dialogInterface.dismiss()
                }
                .create()

            dialog.show()

            // Buttons black
            dialog.getButton(AlertDialog.BUTTON_POSITIVE)?.setTextColor(android.graphics.Color.BLACK)
            dialog.getButton(AlertDialog.BUTTON_NEGATIVE)?.setTextColor(android.graphics.Color.BLACK)

            // Message text black
            dialog.findViewById<TextView>(android.R.id.message)?.setTextColor(android.graphics.Color.BLACK)

            // Title text safely
            dialog.findViewById<TextView>(context.resources.getIdentifier("alertTitle", "id", "android"))
                ?.setTextColor(android.graphics.Color.BLACK)
        }
    }
        override fun getItemCount(): Int = list.size
    }
