package com.epcqr.generator.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Save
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
import androidx.navigation.NavController
import com.epcqr.generator.R
import com.epcqr.generator.data.DraftsViewModel
import com.epcqr.generator.data.PaymentDraft
import com.epcqr.generator.ui.theme.EpcBlue
import com.epcqr.generator.utils.EPCQRCodeGenerator
import com.epcqr.generator.utils.IBANValidator

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SimplePaymentScreen(vm: DraftsViewModel, navController: NavController) {
    var draft by remember { mutableStateOf(PaymentDraft()) }
    var ibanInput by remember { mutableStateOf("") }
    var showAdvanced by remember { mutableStateOf(false) }
    var showSaveDraft by remember { mutableStateOf(false) }
    var draftName by remember { mutableStateOf("") }
    var showQRCode by remember { mutableStateOf(false) }

    val isIBANValid = IBANValidator.validate(draft.beneficiaryIBAN)
    val canGenerate = draft.beneficiaryName.isNotBlank() && draft.beneficiaryIBAN.isNotBlank() && isIBANValid

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Spacer(Modifier.height(8.dp))

        // Header
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Filled.QrCode2, contentDescription = null,
                tint = EpcBlue, modifier = Modifier.size(64.dp))
            Spacer(Modifier.height(8.dp))
            Text("EPC QR Code Generator", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(stringResource(R.string.simple_header_subtitle),
                style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        // Form Card
        ElevatedCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {

                // IBAN
                OutlinedTextField(
                    value = ibanInput,
                    onValueChange = { v ->
                        ibanInput = v.uppercase()
                        draft = draft.copy(beneficiaryIBAN = v.uppercase())
                    },
                    label = { Text(stringResource(R.string.simple_field_iban)) },
                    placeholder = { Text(stringResource(R.string.simple_field_iban_placeholder)) },
                    isError = ibanInput.isNotBlank() && !isIBANValid,
                    trailingIcon = {
                        if (ibanInput.isNotBlank()) {
                            if (isIBANValid)
                                Icon(Icons.Filled.CheckCircle, null, tint = MaterialTheme.colorScheme.primary)
                            else
                                Icon(Icons.Outlined.Cancel, null, tint = MaterialTheme.colorScheme.error)
                        }
                    },
                    supportingText = {
                        if (ibanInput.isNotBlank() && !isIBANValid)
                            Text(stringResource(R.string.simple_field_iban_invalid))
                    },
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                // Recipient Name
                OutlinedTextField(
                    value = draft.beneficiaryName,
                    onValueChange = { draft = draft.copy(beneficiaryName = it) },
                    label = { Text(stringResource(R.string.simple_field_recipient)) },
                    placeholder = { Text(stringResource(R.string.simple_field_recipient_placeholder)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                // Amount
                OutlinedTextField(
                    value = draft.amount,
                    onValueChange = { draft = draft.copy(amount = it) },
                    label = { Text(stringResource(R.string.simple_field_amount)) },
                    placeholder = { Text("0.00") },
                    suffix = { Text("EUR") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                // Reference
                OutlinedTextField(
                    value = draft.unstructuredRemittance,
                    onValueChange = { draft = draft.copy(unstructuredRemittance = it) },
                    label = { Text(stringResource(R.string.simple_field_reference)) },
                    placeholder = { Text(stringResource(R.string.simple_field_reference_placeholder)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }
        }

        // Generate QR button
        Button(
            onClick = { showQRCode = true },
            enabled = canGenerate,
            modifier = Modifier.fillMaxWidth().height(52.dp)
        ) {
            Text(stringResource(R.string.simple_button_generate), fontWeight = FontWeight.SemiBold)
        }

        // Advanced + Save row
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(onClick = { showAdvanced = true }, modifier = Modifier.weight(1f)) {
                Icon(Icons.Filled.Settings, null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(stringResource(R.string.simple_button_advanced))
            }
            OutlinedButton(
                onClick = { showSaveDraft = true },
                enabled = canGenerate,
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Outlined.Save, null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(stringResource(R.string.simple_button_save))
            }
        }

        Spacer(Modifier.height(24.dp))
    }

    // Save Draft dialog
    if (showSaveDraft) {
        AlertDialog(
            onDismissRequest = { showSaveDraft = false; draftName = "" },
            title = { Text(stringResource(R.string.simple_alert_save_title)) },
            text = {
                OutlinedTextField(
                    value = draftName,
                    onValueChange = { draftName = it },
                    label = { Text(stringResource(R.string.simple_alert_save_placeholder)) },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    val name = draftName.ifBlank {
                        "Payment to ${draft.beneficiaryName}"
                    }
                    vm.addDraft(draft.copy(name = name))
                    showSaveDraft = false
                    draftName = ""
                }) { Text(stringResource(R.string.simple_alert_save_confirm)) }
            },
            dismissButton = {
                TextButton(onClick = { showSaveDraft = false; draftName = "" }) {
                    Text(stringResource(R.string.simple_alert_save_cancel))
                }
            }
        )
    }

    // Advanced Payment sheet
    if (showAdvanced) {
        AdvancedPaymentSheet(draft = draft, onDismiss = { showAdvanced = false }, onSave = { updated ->
            draft = updated
            showAdvanced = false
        })
    }

    // QR Code dialog
    if (showQRCode) {
        QRCodeDialog(draft = draft, onDismiss = { showQRCode = false })
    }
}

// Trick to get the compose icon — define a local reference
private val Icons.Filled.QrCode2 get() = Icons.Filled.QrCode