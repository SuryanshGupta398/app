package com.example.fnds2

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.RecyclerView
import db.AppDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import models.SavedNews
import java.text.SimpleDateFormat
import java.util.*

class SavedAdapter(
    private val context: Context,
    private val list: MutableList<SavedNews>
) : RecyclerView.Adapter<SavedAdapter.SavedViewHolder>() {

    class SavedViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val title: TextView = itemView.findViewById(R.id.savedTitle)
        val time: TextView = itemView.findViewById(R.id.savedTime)
        val deleteBtn: ImageButton = itemView.findViewById(R.id.deleteBtn)
    }

    fun updateData(newList: List<SavedNews>) {
        list.clear()
        list.addAll(newList)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SavedViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.saved_item, parent, false)
        return SavedViewHolder(view)
    }

    override fun onBindViewHolder(holder: SavedViewHolder, position: Int) {
        val item = list[position]
        holder.title.text = item.title ?: "No Title"
        holder.time.text = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
            .format(Date(item.time))

        holder.deleteBtn.setOnClickListener {
            val dialog = AlertDialog.Builder(context)
                .setTitle("Delete Saved Item")
                .setMessage("Are you sure you want to delete this saved news?")
                .setPositiveButton("Yes") { dialogInterface, _ ->
                    CoroutineScope(Dispatchers.IO).launch {
                        val db = AppDatabase.getDatabase(context)
                        db.savedDao().deleteById(item.id)

                        (context as? android.app.Activity)?.runOnUiThread {
                            list.removeAt(position)
                            notifyItemRemoved(position)
                            notifyItemRangeChanged(position, list.size)
                            Toast.makeText(context, "Deleted successfully", Toast.LENGTH_SHORT).show()
                        }
                    }
                    dialogInterface.dismiss()
                }
                .setNegativeButton("No") { dialogInterface, _ ->
                    dialogInterface.dismiss()
                }
                .create()

            dialog.show()

            // Make dialog texts black
            dialog.getButton(AlertDialog.BUTTON_POSITIVE)?.setTextColor(android.graphics.Color.BLACK)
            dialog.getButton(AlertDialog.BUTTON_NEGATIVE)?.setTextColor(android.graphics.Color.BLACK)
            dialog.findViewById<TextView>(android.R.id.message)?.setTextColor(android.graphics.Color.BLACK)
            dialog.findViewById<TextView>(
                context.resources.getIdentifier("alertTitle", "id", "android")
            )?.setTextColor(android.graphics.Color.BLACK)
        }
    }

    override fun getItemCount(): Int = list.size
}
