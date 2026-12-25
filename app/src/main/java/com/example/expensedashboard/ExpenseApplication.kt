package com.example.expensedashboard

import android.app.Application
import android.content.Context
import com.example.expensedashboard.data.CsvExporter
import com.example.expensedashboard.data.ExpenseDatabase
import com.example.expensedashboard.data.ExpenseRepository
import com.example.expensedashboard.data.NetworkModule
import com.example.expensedashboard.data.SettingsRepository

/**
 * Creates the database, the repositories and the exporter once for the whole app.
 * Registered in AndroidManifest.xml with android:name=".ExpenseApplication".
 */
class ExpenseApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}

class AppContainer(context: Context) {
    private val database = ExpenseDatabase.create(context)

    val expenseRepository = ExpenseRepository(
        api = NetworkModule.api,
        dao = database.expenseDao()
    )
    val settingsRepository = SettingsRepository(context)
    val csvExporter = CsvExporter(context)
}
