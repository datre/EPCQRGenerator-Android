package com.epcqr.generator.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.epcqr.generator.R
import com.epcqr.generator.data.PaymentDraft
import com.epcqr.generator.ui.theme.EpcBlue

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdvancedPaymentSheet(
    draft: PaymentDraft,
    onDismiss: () -> Unit,
    onSave: (PaymentDraft) -> Unit
) {
    var current by remember { mutableStateOf(draft) }
    var infoMessage by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 32.dp)
        ) {
            // Top bar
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
                    stringResource(R.string.advanced_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                TextButton(onClick = { onSave(current) }) {
                    Text(
                        stringResource(R.string.advanced_button_done),
                        color = EpcBlue,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
            HorizontalDivider()

            // ── Technical fields ─────────────────────────────────────────────
            AdvancedSectionHeader(stringResource(R.string.advanced_section_technical))

            AdvancedField(
                label = stringResource(R.string.advanced_field_servicetag),
                value = current.serviceTag,
                onValueChange = { current = current.copy(serviceTag = it) },
                infoText = stringResource(R.string.advanced_field_servicetag_info),
                onInfo = { infoMessage = it }
            )
            AdvancedField(
                label = stringResource(R.string.advanced_field_version),
                value = current.version,
                onValueChange = { current = current.copy(version = it) },
                infoText = stringResource(R.string.advanced_field_version_info),
                onInfo = { infoMessage = it }
            )
            AdvancedField(
                label = stringResource(R.string.advanced_field_charset),
                value = current.characterSet,
                onValueChange = { current = current.copy(characterSet = it) },
                infoText = stringResource(R.string.advanced_field_charset_info),
                onInfo = { infoMessage = it }
            )
            AdvancedField(
                label = stringResource(R.string.advanced_field_identification),
                value = current.identification,
                onValueChange = { current = current.copy(identification = it) },
                infoText = stringResource(R.string.advanced_field_identification_info),
                onInfo = { infoMessage = it }
            )
            Text(
                stringResource(R.string.advanced_section_technical_footer),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )

            // ── Bank info ────────────────────────────────────────────────────
            AdvancedSectionHeader(stringResource(R.string.advanced_section_bank))

            AdvancedField(
                label = stringResource(R.string.advanced_field_bic),
                value = current.bic,
                onValueChange = { current = current.copy(bic = it) },
                infoText = stringResource(R.string.advanced_field_bic_info),
                onInfo = { infoMessage = it }
            )

            // ── Purpose ──────────────────────────────────────────────────────
            AdvancedSectionHeader(stringResource(R.string.advanced_section_purpose))

            AdvancedField(
                label = stringResource(R.string.advanced_field_purpose_code),
                value = current.purpose,
                onValueChange = { current = current.copy(purpose = it.take(4)) },
                infoText = stringResource(R.string.advanced_field_purpose_code_info),
                onInfo = { infoMessage = it },
                maxLength = 4
            )

            // ── References ───────────────────────────────────────────────────
            AdvancedSectionHeader(stringResource(R.string.advanced_section_references))

            AdvancedField(
                label = stringResource(R.string.advanced_field_structured_ref),
                value = current.structuredReference,
                onValueChange = { current = current.copy(structuredReference = it.take(35)) },
                infoText = stringResource(R.string.advanced_field_structured_ref_info),
                onInfo = { infoMessage = it },
                maxLength = 35
            )
            AdvancedField(
                label = stringResource(R.string.advanced_field_unstructured),
                value = current.unstructuredRemittance,
                onValueChange = { current = current.copy(unstructuredRemittance = it.take(140)) },
                infoText = stringResource(R.string.advanced_field_unstructured_info),
                onInfo = { infoMessage = it },
                maxLength = 140,
                maxLines = 3
            )
            Text(
                stringResource(R.string.advanced_section_references_footer),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )

            // ── Additional ───────────────────────────────────────────────────
            AdvancedSectionHeader(stringResource(R.string.advanced_section_additional))

            AdvancedField(
                label = stringResource(R.string.advanced_field_beneficiary_info),
                value = current.information,
                onValueChange = { current = current.copy(information = it.take(70)) },
                infoText = stringResource(R.string.advanced_field_beneficiary_info_info),
                onInfo = { infoMessage = it },
                maxLength = 70,
                placeholder = stringResource(R.string.advanced_field_beneficiary_info_placeholder)
            )

            Spacer(Modifier.height(16.dp))
        }
    }

    // Info dialog
    infoMessage?.let { msg ->
        AlertDialog(
            onDismissRequest = { infoMessage = null },
            title = { Text(stringResource(R.string.advanced_info_title)) },
            text = { Text(msg) },
            confirmButton = {
                TextButton(onClick = { infoMessage = null }) {
                    Text(stringResource(R.string.advanced_info_ok))
                }
            }
        )
    }
}

@Composable
private fun AdvancedSectionHeader(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 4.dp)
    )
}

@Composable
private fun AdvancedField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    infoText: String,
    onInfo: (String) -> Unit,
    maxLength: Int = Int.MAX_VALUE,
    maxLines: Int = 1,
    placeholder: String? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        verticalAlignment = Alignment.Top
    ) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text(label) },
            placeholder = if (placeholder != null) {{ Text(placeholder) }} else null,
            modifier = Modifier.weight(1f),
            maxLines = maxLines,
            supportingText = if (maxLength < Int.MAX_VALUE) {
                { Text(stringResource(R.string.advanced_chars_count, value.length, maxLength)) }
            } else null
        )
        Spacer(Modifier.width(4.dp))
        IconButton(
            onClick = { onInfo(infoText) },
            modifier = Modifier.padding(top = 8.dp)
        ) {
            Icon(
                Icons.Filled.Info,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}