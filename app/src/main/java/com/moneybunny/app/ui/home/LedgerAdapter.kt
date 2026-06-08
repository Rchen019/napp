package com.moneybunny.app.ui.home

import android.view.*
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.moneybunny.app.data.entity.Ledger
import com.moneybunny.app.databinding.ItemLedgerBinding

class LedgerAdapter(
    private val onOpen: (Ledger) -> Unit,
    private val onDelete: (Ledger) -> Unit
) : ListAdapter<Ledger, LedgerAdapter.VH>(DIFF) {

    inner class VH(val binding: ItemLedgerBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(ItemLedgerBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) {
        val ledger = getItem(position)
        holder.binding.apply {
            tvEmoji.text  = ledger.emoji
            tvName.text   = ledger.name
            root.setOnClickListener { onOpen(ledger) }
            btnDelete.setOnClickListener { onDelete(ledger) }
        }
    }

    companion object {
        val DIFF = object : DiffUtil.ItemCallback<Ledger>() {
            override fun areItemsTheSame(a: Ledger, b: Ledger) = a.id == b.id
            override fun areContentsTheSame(a: Ledger, b: Ledger) = a == b
        }
    }
}
