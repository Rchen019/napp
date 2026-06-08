package com.moneybunny.app.ui.record

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.*
import android.widget.*
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.moneybunny.app.R
import com.moneybunny.app.data.entity.CustomCategory
import com.moneybunny.app.data.entity.Record
import com.moneybunny.app.databinding.FragmentRecordBinding
import com.moneybunny.app.util.Categories
import com.moneybunny.app.viewmodel.MainViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class RecordFragment : Fragment() {

    private var _b: FragmentRecordBinding? = null
    private val b get() = _b!!
    private val vm: MainViewModel by activityViewModels {
        MainViewModel.Factory(
            (requireActivity().application as com.moneybunny.app.MoneyBunnyApp).repository
        )
    }

    private var selectedDate = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)

    override fun onCreateView(inflater: LayoutInflater, c: ViewGroup?, s: Bundle?) =
        FragmentRecordBinding.inflate(inflater, c, false).also { _b = it }.root

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        // Build preset chips
        buildPresetChips(b.chipGroupExpense, Categories.EXPENSE, "expense")
        buildPresetChips(b.chipGroupIncome,  Categories.INCOME,  "income")

        // Custom expense categories
        vm.customExpenseCats.observe(viewLifecycleOwner) { cats ->
            rebuildCustomChips(b.chipGroupExpense, Categories.EXPENSE.size, cats, "expense")
        }
        vm.customIncomeCats.observe(viewLifecycleOwner) { cats ->
            rebuildCustomChips(b.chipGroupIncome, Categories.INCOME.size, cats, "income")
        }

        // Record list
        val adapter = RecordListAdapter { vm.deleteRecordById(it) }
        b.recyclerRecords.layoutManager = LinearLayoutManager(requireContext())
        b.recyclerRecords.adapter = adapter
        b.recyclerRecords.isNestedScrollingEnabled = false

        vm.allRecords.observe(viewLifecycleOwner) { records ->
            val grouped = records.groupBy { it.date }
                .entries.sortedByDescending { it.key }
            adapter.submitGrouped(grouped)
        }
    }

    private fun buildPresetChips(group: ChipGroup, cats: List<Categories.Cat>, type: String) {
        group.removeAllViews()
        cats.forEach { cat ->
            group.addView(Chip(requireContext()).apply {
                text = cat.label
                isCheckable = false
                setOnClickListener { openCalculator(cat.id, cat.label, type) }
            })
        }
    }

    private fun rebuildCustomChips(group: ChipGroup, presetCount: Int, cats: List<CustomCategory>, type: String) {
        // Remove everything after the presets
        val toRemove = group.childCount - presetCount
        if (toRemove > 0) group.removeViews(presetCount, toRemove)
        // Add custom chips
        cats.forEach { cat ->
            group.addView(Chip(requireContext()).apply {
                text = "${cat.emoji} ${cat.label}"
                isCheckable = false
                setOnClickListener { openCalculator("${cat.id}", "${cat.emoji} ${cat.label}", type) }
                setOnLongClickListener { vm.deleteCategory(cat); true }
            })
        }
        // Add "+" chip
        group.addView(Chip(requireContext()).apply {
            text = "+ 自定义"
            isCheckable = false
            setOnClickListener { showAddCategoryDialog(type) }
        })
    }

    private fun openCalculator(catId: String, catLabel: String, type: String) {
        val sheet = BottomSheetDialog(requireContext())
        val sv = layoutInflater.inflate(R.layout.sheet_calculator, null)
        sheet.setContentView(sv)

        val tvAmount = sv.findViewById<TextView>(R.id.tvAmount)
        val etNote   = sv.findViewById<EditText>(R.id.etNote)
        val btnDate  = sv.findViewById<Button>(R.id.btnDate)
        var buf = ""

        btnDate.text = selectedDate
        btnDate.setOnClickListener {
            val d = LocalDate.parse(selectedDate)
            DatePickerDialog(requireContext(), { _, y, m, day ->
                selectedDate = "%04d-%02d-%02d".format(y, m + 1, day)
                btnDate.text = selectedDate
            }, d.year, d.monthValue - 1, d.dayOfMonth).show()
        }

        fun display() { tvAmount.text = if (buf.isEmpty()) "0" else buf }

        val numIds = listOf(
            R.id.btn0 to "0", R.id.btn1 to "1", R.id.btn2 to "2",
            R.id.btn3 to "3", R.id.btn4 to "4", R.id.btn5 to "5",
            R.id.btn6 to "6", R.id.btn7 to "7", R.id.btn8 to "8",
            R.id.btn9 to "9", R.id.btnDot to ".", R.id.btn00 to "00"
        )
        numIds.forEach { (id, digit) ->
            sv.findViewById<Button>(id).setOnClickListener {
                if (digit == "." && buf.contains(".")) return@setOnClickListener
                buf = if (buf.isEmpty() && digit != ".") digit else buf + digit
                display()
            }
        }
        sv.findViewById<Button>(R.id.btnBackspace).setOnClickListener {
            if (buf.isNotEmpty()) buf = buf.dropLast(1)
            display()
        }
        sv.findViewById<Button>(R.id.btnClear).setOnClickListener { buf = ""; display() }
        sv.findViewById<Button>(R.id.btnConfirm).setOnClickListener {
            val amount = buf.toDoubleOrNull()
            if (amount != null && amount > 0) {
                val ledgerId = vm.getActiveLedgerId()
                if (ledgerId == null) {
                    Toast.makeText(requireContext(), "请先选择账本", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                vm.insertRecord(Record(
                    ledgerId      = ledgerId,
                    type          = type,
                    categoryId    = catId,
                    categoryLabel = catLabel,
                    amount        = amount,
                    note          = etNote.text?.toString()?.trim() ?: "",
                    date          = selectedDate
                ))
                sheet.dismiss()
                Toast.makeText(requireContext(), "已记录 ✓", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(requireContext(), "请输入金额", Toast.LENGTH_SHORT).show()
            }
        }
        sheet.show()
    }

    private fun showAddCategoryDialog(type: String) {
        val et = EditText(requireContext()).apply {
            hint = "类别名称"
            setPadding(48, 32, 48, 16)
        }
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(if (type == "expense") "新增支出类别" else "新增收入类别")
            .setView(et)
            .setPositiveButton("添加") { _, _ ->
                val name = et.text.toString().trim()
                if (name.isNotEmpty()) {
                    vm.insertCategory(CustomCategory(
                        type  = type,
                        label = name,
                        emoji = if (type == "expense") "🏷️" else "💵"
                    ))
                }
            }
            .setNegativeButton("取消", null)
            .show()
    }

    override fun onDestroyView() { super.onDestroyView(); _b = null }
}
