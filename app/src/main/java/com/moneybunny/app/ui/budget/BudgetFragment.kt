package com.moneybunny.app.ui.budget

import android.os.Bundle
import android.view.*
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.google.android.material.snackbar.Snackbar
import com.moneybunny.app.MoneyBunnyApp
import com.moneybunny.app.data.entity.Budget
import com.moneybunny.app.databinding.FragmentBudgetBinding
import com.moneybunny.app.viewmodel.MainViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class BudgetFragment : Fragment() {

    private var _b: FragmentBudgetBinding? = null
    private val b get() = _b!!
    private val vm: MainViewModel by activityViewModels {
        MainViewModel.Factory((requireActivity().application as MoneyBunnyApp).repository)
    }

    override fun onCreateView(i: LayoutInflater, c: ViewGroup?, s: Bundle?) =
        FragmentBudgetBinding.inflate(i, c, false).also { _b = it }.root

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val ym = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM"))

        vm.currentBudget.observe(viewLifecycleOwner) { budget ->
            if (budget != null) {
                b.etBudgetAmount.setText(budget.amount.toLong().toString())
                b.sliderAlert.value = budget.alertPercent.toFloat()
                b.tvAlertPercent.text = "${budget.alertPercent}%"
            }
        }

        b.sliderAlert.addOnChangeListener { _, value, _ ->
            b.tvAlertPercent.text = "${value.toInt()}%"
        }

        b.btnSave.setOnClickListener {
            val ledgerId = vm.getActiveLedgerId()
            val amount = b.etBudgetAmount.text.toString().toDoubleOrNull()
            when {
                ledgerId == null -> Snackbar.make(requireView(), "请先从账本页选择一个账本", Snackbar.LENGTH_SHORT).show()
                amount == null || amount <= 0 -> Snackbar.make(requireView(), "请输入有效金额", Snackbar.LENGTH_SHORT).show()
                else -> {
                    vm.upsertBudget(Budget(
                        ledgerId     = ledgerId,
                        yearMonth    = ym,
                        amount       = amount,
                        alertPercent = b.sliderAlert.value.toInt()
                    ))
                    Snackbar.make(requireView(), "预算已保存 🎯", Snackbar.LENGTH_SHORT).show()
                }
            }
        }

        b.btnClear.setOnClickListener {
            vm.currentBudget.value?.let { vm.deleteBudget(it) }
            b.etBudgetAmount.setText("")
            Snackbar.make(requireView(), "预算已清除", Snackbar.LENGTH_SHORT).show()
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _b = null }
}
