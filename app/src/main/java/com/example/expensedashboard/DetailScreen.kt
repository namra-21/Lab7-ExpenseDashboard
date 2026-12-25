package com.example.expensedashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.example.expensedashboard.ui.theme.ExpenseDashboardTheme

/**
 * D6: a hero amount card on top, then one info row per field, then Edit and Delete.
 */
@Composable
fun DetailScreen(
    expense: Expense,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onConfirmDelete: () -> Unit
) {
    // rememberSaveable: the dialog stays open after a rotation.
    var showDeleteDialog by rememberSaveable { mutableStateOf(false) }
    val spacing = dimensionResource(R.dimen.item_spacing)

    Scaffold(
        topBar = { BackTopBar(title = stringResource(R.string.detail_title), onBack = onBack) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(dimensionResource(R.dimen.screen_padding)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.section_spacing))
        ) {
            // Hero amount
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                )
            ) {
                Column(modifier = Modifier.padding(dimensionResource(R.dimen.card_padding))) {
                    Text(
                        text = stringResource(R.string.label_amount),
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(dimensionResource(R.dimen.small_spacing)))
                    Text(
                        text = formatAmount(expense.amount, expense.currency),
                        style = MaterialTheme.typography.displayMedium
                    )
                }
            }

            // All fields as info rows
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(dimensionResource(R.dimen.card_padding))) {
                    InfoRow(stringResource(R.string.label_currency), expense.currency)
                    HorizontalDivider(modifier = Modifier.padding(vertical = spacing))
                    InfoRow(stringResource(R.string.label_category), categoryLabel(expense.category))
                    HorizontalDivider(modifier = Modifier.padding(vertical = spacing))
                    InfoRow(stringResource(R.string.label_date), formatDate(expense.date))
                    HorizontalDivider(modifier = Modifier.padding(vertical = spacing))
                    InfoRow(
                        stringResource(R.string.label_remark),
                        expense.remark ?: stringResource(R.string.no_remark)
                    )
                }
            }

            // Edit + Delete
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.item_spacing))
            ) {
                Button(onClick = onEdit, modifier = Modifier.weight(1f)) {
                    Icon(
                        Icons.Filled.Edit,
                        contentDescription = null,
                        modifier = Modifier.size(dimensionResource(R.dimen.button_icon_size))
                    )
                    Spacer(modifier = Modifier.width(spacing))
                    Text(stringResource(R.string.edit))
                }
                OutlinedButton(
                    onClick = { showDeleteDialog = true },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Icon(
                        Icons.Filled.Delete,
                        contentDescription = null,
                        modifier = Modifier.size(dimensionResource(R.dimen.button_icon_size))
                    )
                    Spacer(modifier = Modifier.width(spacing))
                    Text(stringResource(R.string.delete))
                }
            }
        }
    }

    // Delete asks first. Confirm deletes and goes back; Cancel changes nothing.
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text(stringResource(R.string.delete_dialog_title)) },
            text = { Text(stringResource(R.string.delete_dialog_text)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        onConfirmDelete()
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) { Text(stringResource(R.string.delete)) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(0.4f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(0.6f)
        )
    }
}

@Preview(showBackground = true)
@Composable
fun DetailScreenPreview() {
    ExpenseDashboardTheme(dynamicColor = false) {
        DetailScreen(
            expense = previewExpenses.first(),
            onBack = {},
            onEdit = {},
            onConfirmDelete = {}
        )
    }
}
