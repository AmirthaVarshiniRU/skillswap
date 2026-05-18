package com.example.skillswap

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class RecommendationAdapter(private val recList: List<Recommendation>) :
    RecyclerView.Adapter<RecommendationAdapter.RecViewHolder>() {

    class RecViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvMatchScore: TextView = itemView.findViewById(R.id.tvMatchScore)
        val tvRecSkill: TextView = itemView.findViewById(R.id.tvRecSkill)
        val tvRecUser: TextView = itemView.findViewById(R.id.tvRecUser)
        val btnRecView: MaterialButton = itemView.findViewById(R.id.btnRecView)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_recommendation, parent, false)
        return RecViewHolder(view)
    }

    override fun onBindViewHolder(holder: RecViewHolder, position: Int) {
        val rec = recList[position]
        holder.tvMatchScore.text = rec.matchScore
        holder.tvRecSkill.text = rec.skillName
        holder.tvRecUser.text = "by ${rec.userName}"

        val showDialog = {
            MaterialAlertDialogBuilder(holder.itemView.context)
                .setTitle("AI Match Analysis")
                .setMessage("Confidence Score: ${rec.matchScore}\n\nLogic: ${rec.reason}\n\nExpert ${rec.userName} is highly rated in ${rec.skillName} and matches your profile.")
                .setPositiveButton("Connect") { _, _ ->
                    // SYNCED TO FIREBASE
                    FirebaseManager.sendRequest(
                        receiverName = rec.userName,
                        receiverId = rec.userId,
                        requestText = "AI Match: Interest in ${rec.skillName}"
                    ) { success ->
                        if (success) {
                            Toast.makeText(holder.itemView.context, "Cloud request sent to ${rec.userName}!", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
                .setNegativeButton("Close", null)
                .show()
        }

        holder.btnRecView.setOnClickListener { showDialog() }
        holder.itemView.setOnClickListener { showDialog() }
    }

    override fun getItemCount(): Int = recList.size
}
