package com.example.fnds2

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.cardview.widget.CardView
import androidx.core.net.toUri
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions
import db.AppDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import models.News
import models.History
import models.SavedNews
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

class NewsAdapter(private val context: Context, private val newsList: List<News>) :
    RecyclerView.Adapter<NewsAdapter.NewsViewHolder>() {

    class NewsViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val card: CardView = itemView.findViewById(R.id.newsCard)
        val image: ImageView = itemView.findViewById(R.id.newsImage)
        val title: TextView = itemView.findViewById(R.id.newsTitle)
        val desc: TextView = itemView.findViewById(R.id.newsDesc)
        val time: TextView = itemView.findViewById(R.id.newsTime)
        val url: TextView = itemView.findViewById(R.id.newsUrl)
        val saveBtn: ImageButton = itemView.findViewById(R.id.saveBtn)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NewsViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.news_items, parent, false)
        return NewsViewHolder(view)
    }

    override fun onBindViewHolder(holder: NewsViewHolder, position: Int) {
        val article = newsList[position]

        holder.title.text = article.title ?: "No Title"
        holder.desc.text = article.description ?: "No Description"
        holder.url.text = article.url ?: "No URL"
        holder.time.text = article.publishedAt?.let{formatTime(it)} ?: "Unknown Time"
        Glide.with(context)
            .load(article.image ?: R.drawable.ic_launcher_foreground)
            .transition(DrawableTransitionOptions.withCrossFade())
            .placeholder(R.drawable.ic_launcher_foreground)
            .into(holder.image)

        holder.url.setOnClickListener {
            val link = article.url ?: return@setOnClickListener

            // ✅ Save history for current logged-in user
            CoroutineScope(Dispatchers.IO).launch {
                val db = AppDatabase.getDatabase(context)
                val userId = context.getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)
                    .getInt("loggedInUserId", -1)
                if (userId != -1) {
                    db.historyDao().insert(
                        History(
                            userId = userId,
                            url = link,
                            title = article.title ?: "No Title",
                            time = System.currentTimeMillis()
                        )
                    )
                }
            }

            // Open news in browser
            val intent = Intent(Intent.ACTION_VIEW, link.toUri())
            context.startActivity(intent)
        }
        holder.saveBtn.setOnClickListener {
            val sharedPref = context.getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)
            val userId = sharedPref.getInt("loggedInUserId", -1)
            val link = article.url ?: return@setOnClickListener
            if (userId != -1) {
                CoroutineScope(Dispatchers.IO).launch {
                    val db = AppDatabase.getDatabase(context)
                    db.savedDao().insert(
                        SavedNews(
                            userId = userId,
                            url = link,
                            title = article.title ?: "No Title",
                            time = System.currentTimeMillis()
                        )
                    )
                    CoroutineScope(Dispatchers.Main).launch {
                        Toast.makeText(context, "News saved!", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
        holder.card.setOnClickListener(null)
    }

    override fun getItemCount(): Int = newsList.size

    private fun formatTime(dateStr: String): String {
        return try {
            val parser = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.getDefault())
            parser.timeZone = TimeZone.getTimeZone("UTC")
            val date = parser.parse(dateStr)
            val formatter = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
            formatter.timeZone = TimeZone.getTimeZone("GMT")
            formatter.format(date!!)
        } catch (e: Exception) {
            dateStr
        }
    }
}
