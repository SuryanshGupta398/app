package com.example.fnds2

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.LinearSnapHelper
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.tabs.TabLayout
import models.News
import models.NewsResponse
import network.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class NewsActivity : Fragment() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: NewsAdapter
    private val newsList = ArrayList<News>()
    private lateinit var tabLayout: TabLayout

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.news, container, false)

        recyclerView = view.findViewById(R.id.newsRecyclerView)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        adapter = NewsAdapter(requireContext(), newsList)
        recyclerView.adapter = adapter

        // ✅ Enable smooth animations for list
        recyclerView.setHasFixedSize(true)
        recyclerView.itemAnimator?.apply {
            addDuration = 300
            removeDuration = 300
            moveDuration = 300
            changeDuration = 300
        }

        // ✅ Add Snap effect (like Inshorts / Instagram)
        val snapHelper = LinearSnapHelper()
        snapHelper.attachToRecyclerView(recyclerView)

        tabLayout = view.findViewById(R.id.tabLayout)
        tabLayout.addTab(tabLayout.newTab().setText("English"))
        tabLayout.addTab(tabLayout.newTab().setText("Hindi"))

        // Load default English news
        fetchAllNews("en")

        tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab) {
                val lang = if (tab.position == 0) "en" else "hi"
                fetchAllNews(lang)
            }

            override fun onTabUnselected(tab: TabLayout.Tab) {}
            override fun onTabReselected(tab: TabLayout.Tab) {}
        })

        return view
    }

    private fun fetchAllNews(language: String) {
        RetrofitClient.instance.fetchAllNews().enqueue(object : Callback<NewsResponse> {
            override fun onResponse(call: Call<NewsResponse>, response: Response<NewsResponse>) {
                if (response.isSuccessful) {
                    newsList.clear()
                    response.body()?.articles?.let { allNews ->
                        // Filter by language if your API provides "language"
                        val filtered = allNews.filter { it.language == language }
                        newsList.addAll(filtered)
                    }
                    adapter.notifyDataSetChanged()

                    // ✅ Run entry animation when new data is loaded
                    recyclerView.scheduleLayoutAnimation()
                }
            }

            override fun onFailure(call: Call<NewsResponse>, t: Throwable) {
                Log.e("NewsAPI", "Error: ${t.message}")
            }
        })
    }
}
