package com.epcqr.generator.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.epcqr.generator.R
import com.epcqr.generator.data.PaymentDraft
import com.epcqr.generator.utils.EPCQRCodeGenerator
import com.epcqr.generator.utils.IBANValidator
import java.io.File
import java.io.FileOutputStream

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QRCodeDialog(draft: PaymentDraft, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val errors = remember { EPCQRCodeGenerator.validate(draft) }
    val qrBitmap = remember {
        if (errors.isEmpty()) EPCQRCodeGenerator.generateQRBitmap(draft) else null
    }
    val compositeImage = remember {
        qrBitmap?.let { EPCQRCodeGenerator.generateCompositeImage(context, it, draft) }
    }
    var showCopied by remember { mutableStateOf(false) }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 32.dp)
        ) {
            // Header row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Spacer(Modifier.width(80.dp))
                Text(
                    stringResource(R.string.qr_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                TextButton(onClick = onDismiss) {
                    Text(stringResource(R.string.qr_button_done))
                }
            }
            HorizontalDivider()

            if (errors.isNotEmpty()) {
                // Validation errors
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        stringResource(R.string.qr_validation_title),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.error
                    )
                    Spacer(Modifier.height(8.dp))
                    errors.forEach { error ->
                        Text(
                            "• $error",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(vertical = 2.dp)
                        )
                    }
                }
            } else if (qrBitmap != null) {

                // QR code display area
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFF2F2F7))
                        .padding(vertical = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Image(
                                bitmap = qrBitmap.asImageBitmap(),
                                contentDescription = stringResource(R.string.qr_title),
                                modifier = Modifier
                                    .size(220.dp)
                                    .padding(8.dp)
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        Text(
                            stringResource(R.string.qr_scan_hint),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Payment details
                Spacer(Modifier.height(8.dp))
                Text(
                    stringResource(R.string.qr_section_details),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )

                if (draft.beneficiaryName.isNotBlank()) {
                    QRDetailRow(stringResource(R.string.qr_label_recipient), draft.beneficiaryName)
                }
                if (draft.beneficiaryIBAN.isNotBlank()) {
                    QRDetailRow(stringResource(R.string.qr_label_iban), IBANValidator.format(draft.beneficiaryIBAN))
                }
                if (draft.hasAmount) {
                    QRDetailRow(
                        stringResource(R.string.qr_label_amount),
                        stringResource(R.string.qr_amount_format, draft.amount)
                    )
                }
                if (draft.unstructuredRemittance.isNotBlank()) {
                    QRDetailRow(stringResource(R.string.qr_label_reference), draft.unstructuredRemittance)
                }
                if (draft.bic.isNotBlank()) {
                    QRDetailRow(stringResource(R.string.qr_label_bic), draft.bic)
                }

                Spacer(Modifier.height(16.dp))

                // Action buttons
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { compositeImage?.let { shareImage(context, it) } },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Filled.Share, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.qr_button_share))
                    }
                    OutlinedButton(
                        onClick = {
                            val epcString = EPCQRCodeGenerator.createEPCString(draft)
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            clipboard.setPrimaryClip(ClipData.newPlainText("EPC", epcString))
                            showCopied = true
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Filled.ContentCopy, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.qr_button_copy_epc))
                    }
                }
            }
        }
    }

    if (showCopied) {
        AlertDialog(
            onDismissRequest = { showCopied = false },
            title = { Text(stringResource(R.string.qr_alert_copied_title)) },
            text = { Text(stringResource(R.string.qr_alert_copied_message)) },
            confirmButton = {
                TextButton(onClick = { showCopied = false }) { Text("OK") }
            }
        )
    }
}

@Composable
private fun QRDetailRow(label: String, value: String) {
    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
    }
    HorizontalDivider(modifier = Modifier.padding(start = 16.dp))
}

private fun shareImage(context: Context, bitmap: Bitmap) {
    try {
        val sharedImagesDir = File(context.cacheDir, "shared_images")
        sharedImagesDir.mkdirs()
        val file = File(sharedImagesDir, "epc_qr_code.png")
        FileOutputStream(file).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Share QR Code"))
    } catch (_: Exception) { }
}