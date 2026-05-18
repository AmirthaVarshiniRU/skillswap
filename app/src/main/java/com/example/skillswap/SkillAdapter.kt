package com.example.skillswap

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.google.android.material.chip.Chip
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class SkillAdapter(private val skillList: List<Skill>) :
    RecyclerView.Adapter<SkillAdapter.SkillViewHolder>() {

    class SkillViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvUserName: TextView = itemView.findViewById(R.id.tvUserName)
        val tvSkillName: TextView = itemView.findViewById(R.id.tvSkillName)
        val tvSkillDesc: TextView = itemView.findViewById(R.id.tvSkillDesc)
        val tvLevel: TextView = itemView.findViewById(R.id.tvLevel)
        val tvDistance: TextView = itemView.findViewById(R.id.tvDistance)
        val chipCategory: Chip = itemView.findViewById(R.id.chipCategory)
        val btnRequest: MaterialButton = itemView.findViewById(R.id.btnRequest)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SkillViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_skill, parent, false)
        return SkillViewHolder(view)
    }

    override fun onBindViewHolder(holder: SkillViewHolder, position: Int) {
        val skill = skillList[position]
        holder.tvUserName.text = skill.userName
        holder.tvSkillName.text = skill.skillName
        holder.tvSkillDesc.text = skill.description
        holder.tvLevel.text = "Level: ${skill.level}"
        holder.tvDistance.text = skill.distance
        holder.chipCategory.text = skill.category

        // AI Match Dialog
        holder.itemView.setOnClickListener {
            MaterialAlertDialogBuilder(holder.itemView.context)
                .setTitle("AI Match Analysis")
                .setMessage("Expert ${skill.userName} is a top choice for learning ${skill.skillName}. Based on your Euclidean proximity, they are only ${skill.distance} away!")
                .setPositiveButton("View Profile", null)
                .show()
        }

        holder.btnRequest.setOnClickListener {
            // SYNCED TO FIREBASE
            FirebaseManager.sendRequest(
                receiverName = skill.userName,
                receiverId = skill.userId,
                requestText = "Requested to swap: ${skill.skillName}"
            ) { success ->
                if (success) {
                    Toast.makeText(holder.itemView.context, "Swap request sent to Cloud!", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(holder.itemView.context, "Failed to send request. Check connection.", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    override fun getItemCount(): Int = skillList.size
}
