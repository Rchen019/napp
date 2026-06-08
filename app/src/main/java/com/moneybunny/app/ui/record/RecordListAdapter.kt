package com.moneybunny.app.ui.record

import android.graphics.Color
import android.view.*
import androidx.recyclerview.widget.RecyclerView
import com.moneybunny.app.data.entity.Record
import com.moneybunny.app.databinding.ItemDateHeaderBinding
import com.moneybunny.app.databinding.ItemRecordBinding
import java.time.LocalDate
import java.time.format.DateTimeFormatter

private const val TYPE_HEADER = 0
private const val TYPE_RECORD = 1

sealed class ListItem {
    data class Header(val date: String, val expenseSum: Double, val incomeSum: Double) : ListItem()
    data class RecordItem(val record: Record) : ListItem()
}

class RecordListAdapter(
    private val onDelete: (Long) -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val items = mutableListOf<ListItem>()

    fun submitGrouped(groups: List<Map.Entry<String, List<Record>>>) {
        items.clear()
        val today = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
        val yesterday = LocalDate.now().minusDays(1).format(DateTimeFormatter.ISO_LOCAL_DATE)
        groups.forEach { (date, records) ->
            val expSum = records.filter { it.type == "expense" }.sumOf { it.amount }
            val incSum = records.filter { it.type == "income" }.sumOf { it.amount }
            val label = when (date) {
                today -> "今天  $date"
                yesterday -> "昨天  $date"
                else -> date
            }
            items.add(ListItem.Header(label, expSum, incSum))
            records.sortedByDescending { it.createdAt }.forEach { items.add(ListItem.RecordItem(it)) }
        }
        notifyDataSetChanged()
    }

    override fun getItemViewType(pos: Int) = when (items[pos]) {
        is ListItem.Header -> TYPE_HEADER
        is ListItem.RecordItem -> TYPE_RECORD
    }

    override fun getItemCount() = items.size

    inner class HeaderVH(val b: ItemDateHeaderBinding) : RecyclerView.ViewHolder(b.root)
    inner class RecordVH(val b: ItemRecordBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inf = LayoutInflater.from(parent.context)
        return if (viewType == TYPE_HEADER)
            HeaderVH(ItemDateHeaderBinding.inflate(inf, parent, false))
        else
            RecordVH(ItemRecordBinding.inflate(inf, parent, false))
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, pos: Int) {
        when (val item = items[pos]) {
            is ListItem.Header -> (holder as HeaderVH).b.apply {
                tvDate.text    = item.date
                tvExpense.text = if (item.expenseSum > 0) "-¥%.2f".format(item.expenseSum) else ""
                tvIncome.text  = if (item.incomeSum  > 0) "+¥%.2f".format(item.incomeSum)  else ""
            }
            is ListItem.RecordItem -> (holder as RecordVH).b.apply {
                val r = item.record
                val parts = r.categoryLabel.split(" ", limit = 2)
                tvEmoji.text    = parts.getOrNull(0) ?: ""
                tvCategory.text = parts.getOrNull(1) ?: r.categoryLabel
                tvNote.text     = r.note
                tvAmount.text   = (if (r.type == "expense") "-" else "+") + "¥%.2f".format(r.amount)
                tvAmount.setTextColor(
                    if (r.type == "expense") Color.parseColor("#FF8FA3")
                    else Color.parseColor("#7EC8A4")
                )
                btnDelete.setOnClickListener { onDelete(r.id) }
            }
        }
    }
}
