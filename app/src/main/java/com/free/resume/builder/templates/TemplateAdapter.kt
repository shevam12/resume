package com.free.resume.builder.templates

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.free.resume.builder.databinding.ItemTemplateBinding

class TemplateAdapter(
    private val templates: List<TemplateModel>,
    private val purchasedIds: List<String>,
    private val onTemplateClick: (TemplateModel) -> Unit,
    private val onPaywallClick: (TemplateModel) -> Unit
) : RecyclerView.Adapter<TemplateAdapter.TemplateViewHolder>() {

    // For card selection highlight (optional)
    private var selectedPosition: Int = RecyclerView.NO_POSITION

    inner class TemplateViewHolder(val binding: ItemTemplateBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(template: TemplateModel, unlocked: Boolean, position: Int) {
            binding.txtTemplateName.text = template.name
            // Set preview image if available
            // Glide.with(binding.imgTemplatePreview).load(template.previewUrl).into(binding.imgTemplatePreview)

            binding.imgLock.visibility = if (template.isPaid && !unlocked) View.VISIBLE else View.GONE

            // Highlight selected card (optional)
            binding.root.setCardBackgroundColor(
                if (selectedPosition == position) Color.parseColor("#FFF3E0") else Color.WHITE
            )

            binding.root.setOnClickListener {
                if (!template.isPaid || unlocked) {
                    selectedPosition = position
                    notifyDataSetChanged() // to update highlight
                    onTemplateClick(template)
                } else {
                    // Agar paid & not unlocked, paywall dikhao
                    onPaywallClick(template)
                }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TemplateViewHolder {
        val binding = ItemTemplateBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return TemplateViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TemplateViewHolder, position: Int) {
        val template = templates[position]
        val unlocked = purchasedIds.contains(template.id)
        holder.bind(template, unlocked, position)
    }

    override fun getItemCount(): Int = templates.size
}
