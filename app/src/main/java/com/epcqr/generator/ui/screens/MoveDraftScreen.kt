package com.epcqr.generator.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.epcqr.generator.R
import com.epcqr.generator.data.DraftsViewModel
import com.epcqr.generator.data.PaymentDraft
import com.epcqr.generator.ui.theme.EpcBlue

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MoveDraftSheet(
    draft: PaymentDraft,
    vm: DraftsViewModel,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 32.dp)
        ) {
            // Title
            Text(
                stringResource(R.string.drafts_move_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
            )
            HorizontalDivider()

            // "No Folder" option — moves draft to root
            ListItem(
                headlineContent = { Text(stringResource(R.string.drafts_move_no_folder)) },
                leadingContent = {
                    Icon(
                        Icons.Outlined.FolderOpen,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(24.dp)
                    )
                },
                modifier = Modifier.clickable {
                    vm.moveDraft(draft, null)
                    onDismiss()
                }
            )
            HorizontalDivider()

            // Folder list
            LazyColumn {
                items(vm.folders) { folder ->
                    ListItem(
                        headlineContent = { Text(folder.name) },
                        supportingContent = {
                            Text(
                                stringResource(R.string.drafts_folder_draft_count, vm.draftCount(folder.id)),
                                style = MaterialTheme.typography.bodySmall
                            )
                        },
                        leadingContent = {
                            Icon(
                                Icons.Filled.Folder,
                                contentDescription = null,
                                tint = EpcBlue,
                                modifier = Modifier.size(24.dp)
                            )
                        },
                        modifier = Modifier.clickable {
                            vm.moveDraft(draft, folder.id)
                            onDismiss()
                        }
                    )
                    HorizontalDivider(modifier = Modifier.padding(start = 56.dp))
                }
            }
        }
    }
}