package com.example.skillswap

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.tabs.TabLayout

class RequestsActivity : AppCompatActivity() {

    private lateinit var adapter: RequestAdapter
    private lateinit var rvRequests: RecyclerView
    private lateinit var tabLayout: TabLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_requests)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        toolbar.setNavigationOnClickListener { finish() }

        tabLayout = findViewById(R.id.tabLayout)
        rvRequests = findViewById(R.id.rvRequests)
        rvRequests.layoutManager = LinearLayoutManager(this)

        tabLayout.addTab(tabLayout.newTab().setText("Received"))
        tabLayout.addTab(tabLayout.newTab().setText("Sent"))

        fetchReceivedRequests()

        tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                if (tab?.position == 0) fetchReceivedRequests()
                else fetchSentRequests()
            }
            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })
    }

    private fun fetchReceivedRequests() {
        FirebaseManager.fetchReceivedRequests { requests ->
            adapter = RequestAdapter(
                requestList = requests,
                isSentTab = false,
                onStatusChanged = { position, status ->
                    val requestId = requests[position].id
                    FirebaseManager.updateRequestStatus(requestId, status) { success ->
                        if (success) {
                            Toast.makeText(this, "Status updated to $status", Toast.LENGTH_SHORT).show()
                            fetchReceivedRequests() // Refresh list
                        }
                    }
                }
            )
            rvRequests.adapter = adapter
        }
    }

    private fun fetchSentRequests() {
        FirebaseManager.fetchSentRequests { requests ->
            adapter = RequestAdapter(
                requestList = requests,
                isSentTab = true,
                onStatusChanged = { _, _ -> }
            )
            rvRequests.adapter = adapter
        }
    }
}
