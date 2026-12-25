package com.example.expensedashboard

import android.app.Application
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

/** The one UI state for the Dashboard. */
sealed interface ExpensesUiState {
    /** Nothing saved in Room yet and the first load is still running (D10). */
    data object Loading : ExpensesUiState

    /** The expenses saved in Room. loadFailed = the last load from the API did not work. */
    data class Success(val expenses: List<Expense>, val loadFailed: Boolean = false) : ExpensesUiState

    /** Nothing saved in Room and the load failed: full-screen error with Retry (D11). */
    data object Error : ExpensesUiState
}

private enum class LoadStatus { LOADING, DONE, FAILED }

/**
 * Lab 7: offline first.
 * The list always comes from Room. The API only refreshes Room.
 */
class ExpenseViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = (application as ExpenseApplication).container.expenseRepository

    /** null until Room sends its first list. */
    private var saved by mutableStateOf<List<Expense>?>(null)
    private var loadStatus by mutableStateOf(LoadStatus.LOADING)

    val uiState: ExpensesUiState
        get() {
            val list = saved
            return when {
                list == null -> ExpensesUiState.Loading
                list.isEmpty() && loadStatus == LoadStatus.LOADING -> ExpensesUiState.Loading
                list.isEmpty() && loadStatus == LoadStatus.FAILED -> ExpensesUiState.Error
                else -> ExpensesUiState.Success(list, loadFailed = loadStatus == LoadStatus.FAILED)
            }
        }

    init {
        // 1. Show what is in Room, online or offline. Room sends a new list after every change.
        viewModelScope.launch {
            repository.expenses.collect { saved = it }
        }
        // 2. Then load from the API and save in Room.
        refresh()
    }

    /** Loads from the API into Room. Retry calls it again. A failure saves nothing. */
    fun refresh() {
        loadStatus = LoadStatus.LOADING
        viewModelScope.launch {
            loadStatus = if (request("GET all") { repository.refresh() }) LoadStatus.DONE else LoadStatus.FAILED
        }
    }

    fun find(id: String): Expense? = saved?.firstOrNull { it.id == id }

    /** Save: POST for a new expense, PUT for an edit. Room is updated only if the API accepts it. */
    fun save(expense: Expense, onResult: (Boolean) -> Unit) {
        val isNew = find(expense.id) == null
        viewModelScope.launch {
            val ok = request("${if (isNew) "POST" else "PUT"} ${expense.id}") {
                if (isNew) repository.addExpense(expense) else repository.updateExpense(expense)
            }
            onResult(ok)
        }
    }

    /** Delete: DELETE, then Room removes that one expense. */
    fun delete(expense: Expense, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            onResult(request("DELETE ${expense.id}") { repository.deleteExpense(expense.id) })
        }
    }

    /** Undo after a delete: sends the same expense back with POST. */
    fun restore(expense: Expense, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            onResult(request("POST (undo) ${expense.id}") { repository.addExpense(expense) })
        }
    }

    /** Runs one request; true when it worked. */
    private suspend fun request(what: String, block: suspend () -> Unit): Boolean =
        try {
            block()
            Log.d(TAG, "$what: OK")
            true
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "$what: failed", e)
            false
        }
}
