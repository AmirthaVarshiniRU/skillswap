package com.example.skillswap

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton

class MySkillsAdapter(
    private val mySkills: List<Skill>,
    private val onEdit: (Int) -> Unit,
    private val onDelete: (Int) -> Unit
) : RecyclerView.Adapter<MySkillsAdapter.MySkillViewHolder>() {

    class MySkillViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvSkillName: TextView = itemView.findViewById(R.id.tvSkillName)
        val tvSkillDesc: TextView = itemView.findViewById(R.id.tvSkillDesc)
        val tvCategory: TextView = itemView.findViewById(R.id.tvCategory)
        val ivVerified: ImageView = itemView.findViewById(R.id.ivVerified)
        val btnEdit: MaterialButton = itemView.findViewById(R.id.btnEdit)
        val btnDelete: MaterialButton = itemView.findViewById(R.id.btnDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MySkillViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_my_skill, parent, false)
        return MySkillViewHolder(view)
    }

    override fun onBindViewHolder(holder: MySkillViewHolder, position: Int) {
        val skill = mySkills[position]
        holder.tvSkillName.text = skill.skillName
        holder.tvSkillDesc.text = skill.description
        holder.tvCategory.text = skill.category
        
        holder.ivVerified.visibility = if (skill.isVerified) View.VISIBLE else View.GONE

        holder.btnEdit.setOnClickListener { onEdit(position) }
        holder.btnDelete.setOnClickListener { onDelete(position) }
    }

    override fun getItemCount(): Int = mySkills.size
}
