package com.moneybunny.app.ui.home

import android.os.Bundle
import android.view.*
import android.widget.EditText
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.moneybunny.app.MoneyBunnyApp
import com.moneybunny.app.R
import com.moneybunny.app.data.entity.Ledger
import com.moneybunny.app.databinding.FragmentHomeBinding
import com.moneybunny.app.util.BirthdayDialog
import com.moneybunny.app.viewmodel.MainViewModel

class HomeFragment : Fragment() {

    private var _b: FragmentHomeBinding? = null
    private val b get() = _b!!
    private val vm: MainViewModel by activityViewModels {
        MainViewModel.Factory((requireActivity().application as MoneyBunnyApp).repository)
    }

    override fun onCreateView(i: LayoutInflater, c: ViewGroup?, s: Bundle?) =
        FragmentHomeBinding.inflate(i, c, false).also { _b = it }.root

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        // Show birthday dialog on first ever launch
        BirthdayDialog.showIfNeeded(requireContext(), parentFragmentManager)

        val adapter = LedgerAdapter(
            onOpen = { ledger ->
                vm.setActiveLedger(ledger.id)
                findNavController().navigate(R.id.action_home_to_record)
            },
            onDelete = { ledger ->
                MaterialAlertDialogBuilder(requireContext())
                    .setTitle("删除 ${ledger.emoji} ${ledger.name}？")
                    .setMessage("账本内所有记录将一并删除，此操作不可恢复。")
                    .setPositiveButton("删除") { _, _ -> vm.deleteLedger(ledger) }
                    .setNegativeButton("取消", null)
                    .show()
            }
        )
        b.recycler.layoutManager = LinearLayoutManager(requireContext())
        b.recycler.adapter = adapter

        vm.ledgers.observe(viewLifecycleOwner) { adapter.submitList(it) }

        b.fabAdd.setOnClickListener { showNewLedgerDialog() }
    }

    private fun showNewLedgerDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_new_ledger, null)
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("新建账本 ✨")
            .setView(dialogView)
            .setPositiveButton("创建") { _, _ ->
                val name  = dialogView.findViewById<EditText>(R.id.etName).text?.toString()?.trim() ?: ""
                val emoji = dialogView.findViewById<EditText>(R.id.etEmoji).text?.toString()?.trim()
                if (name.isNotEmpty()) {
                    vm.insertLedger(Ledger(name = name, emoji = if (emoji.isNullOrEmpty()) "📒" else emoji))
                }
            }
            .setNegativeButton("取消", null)
            .show()
    }

    override fun onDestroyView() { super.onDestroyView(); _b = null }
}
