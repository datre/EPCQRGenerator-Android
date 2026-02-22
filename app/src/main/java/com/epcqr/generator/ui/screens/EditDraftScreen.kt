package com.epcqr.generator.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Cancel
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.epcqr.generator.R
import com.epcqr.generator.data.DraftsViewModel
import com.epcqr.generator.data.PaymentDraft
import com.epcqr.generator.utils.IBANValidator

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditDraftSheet(
    draft: PaymentDraft,
    vm: DraftsViewModel,
    onDismiss: () -> Unit
) {
    var current by remember { mutableStateOf(draft) }
    var ibanInput by remember { mutableStateOf(draft.beneficiaryIBAN) }
    var showSaveMenu by remember { mutableStateOf(false) }
    var showSaveAsNew by remember { mutableStateOf(false) }
    var newDraftName by remember { mutableStateOf("") }
    var showAdvanced by remember { mutableStateOf(false) }
    var showQRCode by remember { mutableStateOf(false) }

    val isIBANValid = IBANValidator.validate(current.beneficiaryIBAN)
    val canSave = current.beneficiaryName.isNotBlank() &&
            current.beneficiaryIBAN.isNotBlank() && isIBANValid

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 32.dp)
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onDismiss) {
                    Text(stringResource(R.string.edit_button_cancel))
                }
                Text(
                    stringResource(R.string.edit_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                // Save menu
                Box {
                    TextButton(onClick = { showSaveMenu = true }) {
                        Text(
                            stringResource(R.string.edit_button_save),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    DropdownMenu(
                        expanded = showSaveMenu,
                        onDismissRequest = { showSaveMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.edit_button_save)) },
                            onClick = {
                                showSaveMenu = false
                                vm.updateDraft(current)
                                onDismiss()
                            },
                            leadingIcon = { Icon(Icons.Filled.Save, null) }
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.edit_button_save_as_new)) },
                            onClick = {
                                showSaveMenu = false
                                newDraftName = current.name
                                showSaveAsNew = true
                            },
                            leadingIcon = { Icon(Icons.Filled.ContentCopy, null) }
                        )
                    }
                }
            }
            HorizontalDivider()

            Spacer(Modifier.height(8.dp))

            // Draft name section
            Text(
                stringResource(R.string.edit_section_name),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )
            OutlinedTextField(
                value = current.name,
                onValueChange = { current = current.copy(name = it) },
                label = { Text(stringResource(R.string.edit_field_draft_name)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                singleLine = true
            )

            Spacer(Modifier.height(8.dp))

            // Payment details section
            Text(
                stringResource(R.string.edit_section_details),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )

            // IBAN
            OutlinedTextField(
                value = ibanInput,
                onValueChange = { v ->
                    ibanInput = v.uppercase()
                    current = current.copy(beneficiaryIBAN = v.uppercase())
                },
                label = { Text(stringResource(R.string.edit_field_iban)) },
                isError = ibanInput.isNotBlank() && !isIBANValid,
                supportingText = {
                    if (ibanInput.isNotBlank() && !isIBANValid)
                        Text(stringResource(R.string.simple_field_iban_invalid))
                },
                trailingIcon = {
                    if (ibanInput.isNotBlank()) {
                        if (isIBANValid)
                            Icon(Icons.Filled.CheckCircle, null, tint = MaterialTheme.colorScheme.primary)
                        else
                            Icon(Icons.Outlined.Cancel, null, tint = MaterialTheme.colorScheme.error)
                    }
                },
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                singleLine = true
            )

            // Recipient
            OutlinedTextField(
                value = current.beneficiaryName,
                onValueChange = { current = current.copy(beneficiaryName = it) },
                label = { Text(stringResource(R.string.edit_field_recipient)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                singleLine = true
            )

            // Amount
            OutlinedTextField(
                value = current.amount,
                onValueChange = { current = current.copy(amount = it) },
                label = { Text(stringResource(R.string.edit_field_amount)) },
                suffix = { Text("EUR") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                singleLine = true
            )

            // Reference
            OutlinedTextField(
                value = current.unstructuredRemittance,
                onValueChange = { current = current.copy(unstructuredRemittance = it) },
                label = { Text(stringResource(R.string.edit_field_reference)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                singleLine = true
            )

            Spacer(Modifier.height(16.dp))

            // Action buttons
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = { showAdvanced = true },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Filled.Settings, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(stringResource(R.string.edit_button_advanced))
                }
                Button(
                    onClick = { showQRCode = true },
                    enabled = canSave,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Filled.QrCode, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(stringResource(R.string.edit_button_generate))
                }
            }
        }
    }

    // Save as New dialog
    if (showSaveAsNew) {
        AlertDialog(
            onDismissRequest = { showSaveAsNew = false },
            title = { Text(stringResource(R.string.edit_alert_save_new_title)) },
            text = {
                OutlinedTextField(
                    value = newDraftName,
                    onValueChange = { newDraftName = it },
                    label = { Text(stringResource(R.string.edit_alert_save_new_placeholder)) },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    vm.saveAsNewDraft(current, newDraftName.ifBlank { current.name })
                    showSaveAsNew = false
                    onDismiss()
                }) { Text(stringResource(R.string.simple_alert_save_confirm)) }
            },
            dismissButton = {
                TextButton(onClick = { showSaveAsNew = false }) {
                    Text(stringResource(R.string.simple_alert_save_cancel))
                }
            }
        )
    }

    // Advanced sheet
    if (showAdvanced) {
        AdvancedPaymentSheet(
            draft = current,
            onDismiss = { showAdvanced = false },
            onSave = { updated ->
                current = updated
                showAdvanced = false
            }
        )
    }

    // QR Code dialog
    if (showQRCode) {
        QRCodeDialog(draft = current, onDismiss = { showQRCode = false })
    }
}