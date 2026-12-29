package vn.edu.vlsc.lesson13_2500115586

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import vn.edu.vlsc.lesson13_2500115586.databinding.ItemTextResultBinding

class TextResultAdapter : ListAdapter<String, TextResultAdapter.TextViewHolder>(TextDiffCallback()) {

    class TextViewHolder(val binding: ItemTextResultBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TextViewHolder {
        val binding = ItemTextResultBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return TextViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TextViewHolder, position: Int) {
        holder.binding.tvTextLine.text = getItem(position)
    }

    private class TextDiffCallback : DiffUtil.ItemCallback<String>() {
        override fun areItemsTheSame(oldItem: String, newItem: String): Boolean {
            return oldItem == newItem
        }

        override fun areContentsTheSame(oldItem: String, newItem: String): Boolean {
            return oldItem == newItem
        }
    }
}
