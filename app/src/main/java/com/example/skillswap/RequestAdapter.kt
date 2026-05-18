package com.example.skillswap

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton

class RequestAdapter(
    private val requestList: List<RequestItem>,
    private val isSentTab: Boolean = false, // Flag to distinguish between Received and Sent
    private val onStatusChanged: (Int, String) -> Unit
) : RecyclerView.Adapter<RequestAdapter.RequestViewHolder>() {

    class RequestViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvRequestUser: TextView = itemView.findViewById(R.id.tvRequestUser)
        val tvRequestText: TextView = itemView.findViewById(R.id.tvRequestText)
        val tvRequestStatus: TextView = itemView.findViewById(R.id.tvRequestStatus)
        val btnAccept: MaterialButton = itemView.findViewById(R.id.btnAccept)
        val btnReject: MaterialButton = itemView.findViewById(R.id.btnReject)
        val layoutActions: View = itemView.findViewById(R.id.layoutActions)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RequestViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_request, parent, false)
        return RequestViewHolder(view)
    }

    override fun onBindViewHolder(holder: RequestViewHolder, position: Int) {
        val request = requestList[position]
        holder.tvRequestUser.text = request.userName
        holder.tvRequestText.text = request.requestText
        holder.tvRequestStatus.text = request.status.uppercase()

        // Hide Accept/Reject buttons if it's the "Sent" tab
        if (!isSentTab && request.status.equals("Pending", ignoreCase = true)) {
            holder.layoutActions.visibility = View.VISIBLE
        } else {
            holder.layoutActions.visibility = View.GONE
        }

        holder.btnAccept.setOnClickListener {
            onStatusChanged(position, "Accepted")
            Toast.makeText(holder.itemView.context, "Accepted request from ${request.userName}", Toast.LENGTH_SHORT).show()
        }

        holder.btnReject.setOnClickListener {
            onStatusChanged(position, "Rejected")
            Toast.makeText(holder.itemView.context, "Rejected request from ${request.userName}", Toast.LENGTH_SHORT).show()
        }
    }

    override fun getItemCount(): Int = requestList.size
}
