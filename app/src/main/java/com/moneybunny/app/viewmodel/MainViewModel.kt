package com.moneybunny.app.viewmodel

import androidx.lifecycle.*
import com.moneybunny.app.data.dao.CategorySummary
import com.moneybunny.app.data.dao.MonthSummary
import com.moneybunny.app.data.entity.*
import com.moneybunny.app.data.repository.AppRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModel(private val repo: AppRepository) : ViewModel() {

    val ledgers: LiveData<List<Ledger>> = repo.allLedgers.asLiveData()

    fun insertLedger(l: Ledger) = viewModelScope.launch { repo.insertLedger(l) }
    fun deleteLedger(l: Ledger) = viewModelScope.launch { repo.deleteLedger(l) }

    // Active ledger id
    private val _activeLedgerId = MutableStateFlow<Long?>(null)
    fun setActiveLedger(id: Long) { _activeLedgerId.value = id }
    fun getActiveLedgerId(): Long? = _activeLedgerId.value

    // Date helpers
    private val today = LocalDate.now()
    val todayStr: String     = today.format(DateTimeFormatter.ISO_LOCAL_DATE)
    val thisMonthStr: String = today.format(DateTimeFormatter.ofPattern("yyyy-MM"))
    val thisYearStr: String  = today.format(DateTimeFormatter.ofPattern("yyyy"))

    // Range mode
    enum class RangeMode { DAY, MONTH, YEAR }
    private val _rangeMode = MutableStateFlow(RangeMode.MONTH)
    fun setRange(m: RangeMode) { _rangeMode.value = m }

    // All records unfiltered (for the record list tab)
    val allRecords: LiveData<List<Record>> = _activeLedgerId
        .filterNotNull()
        .flatMapLatest { repo.recordsByLedger(it) }
        .asLiveData()

    fun insertRecord(r: Record) = viewModelScope.launch { repo.insertRecord(r) }
    fun deleteRecordById(id: Long) = viewModelScope.launch { repo.deleteRecordById(id) }

    // Stats: category breakdown reacts to range mode
    val expenseBreakdown: LiveData<List<CategorySummary>> =
        _activeLedgerId.filterNotNull().flatMapLatest { id ->
            _rangeMode.flatMapLatest { mode ->
                when (mode) {
                    RangeMode.DAY   -> repo.categoryBreakdownDay(id, "expense", todayStr)
                    RangeMode.MONTH -> repo.categoryBreakdown(id, "expense", thisMonthStr)
                    RangeMode.YEAR  -> repo.categoryBreakdownYear(id, "expense", thisYearStr)
                }
            }
        }.asLiveData()

    val incomeBreakdown: LiveData<List<CategorySummary>> =
        _activeLedgerId.filterNotNull().flatMapLatest { id ->
            _rangeMode.flatMapLatest { mode ->
                when (mode) {
                    RangeMode.DAY   -> repo.categoryBreakdownDay(id, "income", todayStr)
                    RangeMode.MONTH -> repo.categoryBreakdown(id, "income", thisMonthStr)
                    RangeMode.YEAR  -> repo.categoryBreakdownYear(id, "income", thisYearStr)
                }
            }
        }.asLiveData()

    // Trend line chart - last 6 months
    val expenseTrend: LiveData<List<MonthSummary>> = _activeLedgerId.filterNotNull()
        .flatMapLatest { repo.monthlyTrend(it, "expense", 6) }.asLiveData()

    val incomeTrend: LiveData<List<MonthSummary>> = _activeLedgerId.filterNotNull()
        .flatMapLatest { repo.monthlyTrend(it, "income", 6) }.asLiveData()

    // Monthly totals (for stats header cards)
    val monthlyExpenseTotal: LiveData<Double> = _activeLedgerId.filterNotNull()
        .flatMapLatest { repo.monthlyExpense(it, thisMonthStr) }.asLiveData()

    val monthlyIncomeTotal: LiveData<Double> = _activeLedgerId.filterNotNull()
        .flatMapLatest { repo.monthlyIncome(it, thisMonthStr) }.asLiveData()

    // Budget
    val currentBudget: LiveData<Budget?> = _activeLedgerId.filterNotNull()
        .flatMapLatest { repo.budget(it, thisMonthStr) }.asLiveData()

    fun upsertBudget(b: Budget) = viewModelScope.launch { repo.upsertBudget(b) }
    fun deleteBudget(b: Budget) = viewModelScope.launch { repo.deleteBudget(b) }

    // Custom categories
    val customExpenseCats: LiveData<List<CustomCategory>> = repo.customExpenseCategories().asLiveData()
    val customIncomeCats: LiveData<List<CustomCategory>>  = repo.customIncomeCategories().asLiveData()
    fun insertCategory(c: CustomCategory) = viewModelScope.launch { repo.insertCategory(c) }
    fun deleteCategory(c: CustomCategory) = viewModelScope.launch { repo.deleteCategory(c) }

    class Factory(private val repo: AppRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T = MainViewModel(repo) as T
    }
}
