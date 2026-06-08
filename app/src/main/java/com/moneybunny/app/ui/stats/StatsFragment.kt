package com.moneybunny.app.ui.stats

import android.graphics.Color
import android.os.Bundle
import android.view.*
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.github.mikephil.charting.components.Legend
import com.github.mikephil.charting.data.*
import com.github.mikephil.charting.formatter.PercentFormatter
import com.github.mikephil.charting.formatter.ValueFormatter
import com.moneybunny.app.MoneyBunnyApp
import com.moneybunny.app.R
import com.moneybunny.app.data.dao.MonthSummary
import com.moneybunny.app.databinding.FragmentStatsBinding
import com.moneybunny.app.viewmodel.MainViewModel
import java.time.YearMonth
import java.time.format.DateTimeFormatter

class StatsFragment : Fragment() {

    private var _b: FragmentStatsBinding? = null
    private val b get() = _b!!
    private val vm: MainViewModel by activityViewModels {
        MainViewModel.Factory((requireActivity().application as MoneyBunnyApp).repository)
    }

    private val PIE_COLORS = listOf(
        Color.parseColor("#FF8FA3"), Color.parseColor("#FFCE73"),
        Color.parseColor("#7EC8A4"), Color.parseColor("#C9AAFF"),
        Color.parseColor("#7EC8E3"), Color.parseColor("#FFB347"),
        Color.parseColor("#F4A0C0"), Color.parseColor("#A8E6CF")
    )

    override fun onCreateView(i: LayoutInflater, c: ViewGroup?, s: Bundle?) =
        FragmentStatsBinding.inflate(i, c, false).also { _b = it }.root

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        setupPieChart()
        setupLineChart()

        // Range toggle
        b.toggleRange.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (!isChecked) return@addOnButtonCheckedListener
            vm.setRange(when (checkedId) {
                R.id.btnDay  -> MainViewModel.RangeMode.DAY
                R.id.btnYear -> MainViewModel.RangeMode.YEAR
                else         -> MainViewModel.RangeMode.MONTH
            })
        }
        b.toggleRange.check(R.id.btnMonth)

        // Totals
        vm.monthlyExpenseTotal.observe(viewLifecycleOwner) {
            b.tvExpenseTotal.text = "¥%.2f".format(it ?: 0.0)
        }
        vm.monthlyIncomeTotal.observe(viewLifecycleOwner) {
            b.tvIncomeTotal.text = "¥%.2f".format(it ?: 0.0)
        }

        // Pie charts
        vm.expenseBreakdown.observe(viewLifecycleOwner) { list ->
            val entries = list.map { PieEntry(it.total.toFloat(), it.categoryLabel) }
            if (entries.isEmpty()) { b.pieExpense.clear(); b.pieExpense.invalidate(); return@observe }
            val ds = PieDataSet(entries, "").apply {
                colors = PIE_COLORS
                valueFormatter = PercentFormatter(b.pieExpense)
                valueTextSize = 10f; valueTextColor = Color.WHITE
            }
            b.pieExpense.data = PieData(ds)
            b.pieExpense.invalidate()
        }

        vm.incomeBreakdown.observe(viewLifecycleOwner) { list ->
            val entries = list.map { PieEntry(it.total.toFloat(), it.categoryLabel) }
            if (entries.isEmpty()) { b.pieIncome.clear(); b.pieIncome.invalidate(); return@observe }
            val ds = PieDataSet(entries, "").apply {
                colors = PIE_COLORS
                valueFormatter = PercentFormatter(b.pieIncome)
                valueTextSize = 10f; valueTextColor = Color.WHITE
            }
            b.pieIncome.data = PieData(ds)
            b.pieIncome.invalidate()
        }

        // Line chart: re-draw whenever either trend updates
        vm.expenseTrend.observe(viewLifecycleOwner) { exp ->
            drawLineChart(exp, vm.incomeTrend.value ?: emptyList())
        }
        vm.incomeTrend.observe(viewLifecycleOwner) { inc ->
            drawLineChart(vm.expenseTrend.value ?: emptyList(), inc)
        }

        // Budget progress bar
        vm.currentBudget.observe(viewLifecycleOwner) { budget ->
            if (budget == null) {
                b.cardBudget.visibility = View.GONE
            } else {
                b.cardBudget.visibility = View.VISIBLE
                val spent = vm.monthlyExpenseTotal.value ?: 0.0
                val pct = if (budget.amount > 0) (spent / budget.amount * 100).toInt().coerceIn(0, 100) else 0
                b.progressBudget.progress = pct
                b.tvBudgetLabel.text = "本月预算 ¥%.0f  已花 ¥%.2f  (%d%%)".format(budget.amount, spent, pct)
                b.tvBudgetLabel.setTextColor(if (pct >= 100) Color.parseColor("#FF8FA3") else Color.parseColor("#3D2C35"))
            }
        }
    }

    private fun setupPieChart() {
        listOf(b.pieExpense, b.pieIncome).forEach { chart ->
            chart.apply {
                setUsePercentValues(true)
                description.isEnabled = false
                isDrawHoleEnabled = true
                holeRadius = 38f
                setHoleColor(Color.WHITE)
                setDrawEntryLabels(false)
                setNoDataText("暂无数据 🌸")
                legend.apply {
                    isEnabled = true
                    orientation = Legend.LegendOrientation.VERTICAL
                    horizontalAlignment = Legend.LegendHorizontalAlignment.RIGHT
                    verticalAlignment = Legend.LegendVerticalAlignment.CENTER
                }
            }
        }
    }

    private fun setupLineChart() {
        b.lineChart.apply {
            description.isEnabled = false
            setNoDataText("暂无数据 🌸")
            xAxis.setDrawGridLines(false)
            xAxis.granularity = 1f
            axisRight.isEnabled = false
        }
    }

    private fun drawLineChart(expList: List<MonthSummary>, incList: List<MonthSummary>) {
        val months = (expList.map { it.yearMonth } + incList.map { it.yearMonth }).distinct().sorted()
        if (months.isEmpty()) return
        val idx = months.withIndex().associate { (i, m) -> m to i.toFloat() }

        fun makeSet(data: List<MonthSummary>, label: String, color: Int): LineDataSet {
            val entries = months.map { m ->
                Entry(idx[m]!!, (data.firstOrNull { it.yearMonth == m }?.total ?: 0.0).toFloat())
            }
            return LineDataSet(entries, label).apply {
                this.color = color; setCircleColor(color)
                lineWidth = 2.5f; circleRadius = 4f; valueTextSize = 9f
                mode = LineDataSet.Mode.CUBIC_BEZIER
            }
        }

        b.lineChart.xAxis.valueFormatter = object : ValueFormatter() {
            override fun getFormattedValue(v: Float): String {
                val m = months.getOrNull(v.toInt()) ?: return ""
                return try { YearMonth.parse(m).format(DateTimeFormatter.ofPattern("M月")) } catch (e: Exception) { m }
            }
        }
        b.lineChart.data = LineData(
            makeSet(expList, "支出", Color.parseColor("#FF8FA3")),
            makeSet(incList, "收入", Color.parseColor("#7EC8A4"))
        )
        b.lineChart.invalidate()
    }

    override fun onDestroyView() { super.onDestroyView(); _b = null }
}
