package com.example.expensedashboard

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import java.math.BigDecimal
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

/** Shown label for a category key, in the phone's language. */
@Composable
fun categoryLabel(category: String): String = when (category) {
    "Food" -> stringResource(R.string.category_food)
    "Drink" -> stringResource(R.string.category_drink)
    "Transport" -> stringResource(R.string.category_transport)
    "Shopping" -> stringResource(R.string.category_shopping)
    "Entertainment" -> stringResource(R.string.category_entertainment)
    "Study" -> stringResource(R.string.category_study)
    else -> category
}

/** An amount in its own currency: "$3.50" or "8,000 ៛". */
@Composable
fun formatAmount(amount: Double, currency: String): String =
    if (currency == CURRENCY_KHR) stringResource(R.string.amount_khr, amount)
    else stringResource(R.string.amount_usd, amount)

/**
 * Lab 7: a total kept in KHR, shown in the default currency from Settings.
 * 1 USD = 4,000 KHR (the fixed rate from Lab 5).
 */
@Composable
fun formatInCurrency(amountKhr: Double, currency: String): String =
    if (currency == CURRENCY_USD) stringResource(R.string.amount_usd, amountKhr / KHR_PER_USD)
    else stringResource(R.string.amount_khr, amountKhr)

/** A date in the phone's language, e.g. "12 Dec 2026". */
fun formatDate(date: LocalDate): String =
    date.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM))

/** 3.5 -> "3.5", 8000.0 -> "8000". Used to fill the amount field when editing. */
fun amountToText(amount: Double): String =
    BigDecimal.valueOf(amount).stripTrailingZeros().toPlainString()

/** Top bar with a back arrow, shared by Detail, Form and the not-found screen. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BackTopBar(title: String, onBack: () -> Unit, actions: @Composable () -> Unit = {}) {
    TopAppBar(
        title = { Text(title) },
        navigationIcon = {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.back)
                )
            }
        },
        actions = { actions() },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            navigationIconContentColor = MaterialTheme.colorScheme.onPrimaryContainer
        )
    )
}

/** Shown by Detail and Form when their expense id is no longer in the list. */
@Composable
fun ExpenseNotFoundScreen(title: String, onBack: () -> Unit) {
    Scaffold(topBar = { BackTopBar(title = title, onBack = onBack) }) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(dimensionResource(R.dimen.screen_padding)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stringResource(R.string.expense_not_found),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
