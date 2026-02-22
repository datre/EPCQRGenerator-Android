package com.epcqr.generator.ui.screens

import android.graphics.BitmapFactory
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.epcqr.generator.R
import com.epcqr.generator.data.DraftFolder
import com.epcqr.generator.data.DraftsViewModel
import com.epcqr.generator.data.PaymentDraft
import com.epcqr.generator.ui.theme.EpcBlue
import com.epcqr.generator.utils.EPCQRCodeGenerator
import com.epcqr.generator.utils.IBANValidator
import java.text.SimpleDateFormat
import java.util.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun DraftsScreen(vm: DraftsViewModel, navController: NavController) {
    var searchQuery by remember { mutableStateOf("") }
    var showNewFolder by remember { mutableStateOf(false) }
    var newFolderName by remember { mutableStateOf("") }
    var folderToDelete by remember { mutableStateOf<DraftFolder?>(null) }
    var folderToRename by remember { mutableStateOf<DraftFolder?>(null) }
    var renameText by remember { mutableStateOf("") }
    var draftToEdit by remember { mutableStateOf<PaymentDraft?>(null) }
    var draftToMove by remember { mutableStateOf<PaymentDraft?>(null) }
    var draftForQR by remember { mutableStateOf<PaymentDraft?>(null) }
    var openFolder by remember { mutableStateOf<DraftFolder?>(null) }
    var importedDraft by remember { mutableStateOf<PaymentDraft?>(null) }
    var importError by remember { mutableStateOf<String?>(null) }
    var importDraftName by remember { mutableStateOf("") }
    var isImporting by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    val pickImage = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        uri ?: return@rememberLauncherForActivityResult
        isImporting = true
        coroutineScope.launch(Dispatchers.IO) {
            val bitmap = try {
                context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) }
            } catch (_: Exception) { null }

            val errorNoQr  = context.getString(R.string.import_error_no_qr)
            val errorNotEpc = context.getString(R.string.import_error_not_epc)
            val errorLoad  = context.getString(R.string.import_error_load)

            val (draft, error) = when {
                bitmap == null -> null to errorLoad
                else -> {
                    val text = EPCQRCodeGenerator.decodeQRFromBitmap(bitmap)
                    when {
                        text == null -> null to errorNoQr
                        else -> {
                            val parsed = EPCQRCodeGenerator.parseEPCString(text)
                            if (parsed != null) parsed to null else null to errorNotEpc
                        }
                    }
                }
            }

            withContext(Dispatchers.Main) {
                isImporting = false
                if (draft != null) {
                    importDraftName = if (draft.beneficiaryName.isNotBlank())
                        context.getString(R.string.simple_draft_default_name, draft.beneficiaryName)
                    else context.getString(R.string.import_dialog_title)
                    importedDraft = draft
                } else {
                    importError = error
                }
            }
        }
    }

    val unfiledDrafts = vm.unfiledDrafts()
    val isSearching = searchQuery.isNotBlank()
    val searchResults = if (isSearching) vm.searchDrafts(searchQuery) else emptyList()
    val isEmpty = vm.drafts.isEmpty() && vm.folders.isEmpty()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(openFolder?.name ?: stringResource(R.string.drafts_title)) },
                navigationIcon = {
                    if (openFolder != null) {
                        IconButton(onClick = { openFolder = null }) {
                            Icon(Icons.Filled.ArrowBack, contentDescription = null)
                        }
                    }
                },
                actions = {
                    if (openFolder == null) {
                        if (isImporting) {
                            Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                            }
                        } else {
                            IconButton(onClick = {
                                pickImage.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            }) {
                                Icon(Icons.Filled.AddPhotoAlternate, contentDescription = stringResource(R.string.import_button_hint))
                            }
                        }
                        IconButton(onClick = { showNewFolder = true }) {
                            Icon(Icons.Filled.CreateNewFolder, contentDescription = stringResource(R.string.drafts_folder_new_title))
                        }
                    }
                }
            )
        }
    ) { padding ->

        Column(modifier = Modifier.fillMaxSize().padding(padding)) {

            // Search bar
            if (openFolder == null) SearchBar(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                onSearch = {},
                active = false,
                onActiveChange = {},
                placeholder = { Text(stringResource(R.string.drafts_search_prompt)) },
                leadingIcon = { Icon(Icons.Filled.Search, null) },
                trailingIcon = {
                    if (searchQuery.isNotBlank())
                        IconButton(onClick = { searchQuery = "" }) { Icon(Icons.Filled.Clear, null) }
                },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp)
            ) {}

            when {
                openFolder != null -> {
                    val folderDrafts = vm.draftsInFolder(openFolder!!.id)
                    if (folderDrafts.isEmpty()) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Outlined.FolderOpen, null, Modifier.size(80.dp),
                                    tint = MaterialTheme.colorScheme.outlineVariant)
                                Text(stringResource(R.string.drafts_empty_title),
                                    style = MaterialTheme.typography.titleMedium)
                            }
                        }
                    } else {
                        LazyColumn(modifier = Modifier.fillMaxSize()) {
                            items(folderDrafts, key = { it.id }) { draft ->
                                DraftListItem(
                                    draft = draft,
                                    folderName = null,
                                    onClick = { draftToEdit = draft },
                                    onQR = { draftForQR = draft },
                                    onMove = { draftToMove = draft },
                                    onDelete = { vm.deleteDraft(draft) }
                                )
                            }
                            item { Spacer(Modifier.height(16.dp)) }
                        }
                    }
                }

                isEmpty -> {
                    // Empty state
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Outlined.FolderOpen, null, Modifier.size(80.dp), tint = MaterialTheme.colorScheme.outlineVariant)
                            Text(stringResource(R.string.drafts_empty_title), style = MaterialTheme.typography.titleMedium)
                            Text(stringResource(R.string.drafts_empty_subtitle),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 40.dp))
                        }
                    }
                }

                isSearching -> {
                    if (searchResults.isEmpty()) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(stringResource(R.string.drafts_search_no_results), color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    } else {
                        LazyColumn {
                            items(searchResults, key = { it.id }) { draft ->
                                DraftListItem(
                                    draft = draft,
                                    folderName = vm.folderName(draft.folderId),
                                    onClick = { draftToEdit = draft },
                                    onQR = { draftForQR = draft },
                                    onMove = { draftToMove = draft },
                                    onDelete = { vm.deleteDraft(draft) }
                                )
                            }
                        }
                    }
                }

                else -> {
                    LazyColumn(modifier = Modifier.fillMaxSize()) {

                        // ── Folders section ──────────────────────────────────────────
                        if (vm.folders.isNotEmpty()) {
                            item {
                                ListSectionHeader(text = stringResource(R.string.drafts_section_folders))
                            }
                            items(vm.folders, key = { it.id }) { folder ->
                                FolderListItem(
                                    folder = folder,
                                    count = vm.draftCount(folder.id),
                                    onClick = { openFolder = folder },
                                    onRename = { renameText = folder.name; folderToRename = folder },
                                    onDelete = { folderToDelete = folder }
                                )
                            }
                        }

                        // ── Unfiled drafts section ───────────────────────────────────
                        if (unfiledDrafts.isNotEmpty()) {
                            item {
                                if (vm.folders.isNotEmpty()) {
                                    ListSectionHeader(text = stringResource(R.string.drafts_section_drafts))
                                }
                            }
                            items(unfiledDrafts, key = { it.id }) { draft ->
                                DraftListItem(
                                    draft = draft,
                                    folderName = null,
                                    onClick = { draftToEdit = draft },
                                    onQR = { draftForQR = draft },
                                    onMove = { draftToMove = draft },
                                    onDelete = { vm.deleteDraft(draft) }
                                )
                            }
                        }

                        item { Spacer(Modifier.height(16.dp)) }
                    }
                }
            }
        }
    }

    // ── Dialogs ──────────────────────────────────────────────────────────────

    if (showNewFolder) {
        AlertDialog(
            onDismissRequest = { showNewFolder = false; newFolderName = "" },
            title = { Text(stringResource(R.string.drafts_folder_new_title)) },
            text = {
                OutlinedTextField(
                    value = newFolderName,
                    onValueChange = { newFolderName = it },
                    label = { Text(stringResource(R.string.drafts_folder_new_placeholder)) },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    if (newFolderName.isNotBlank()) vm.addFolder(newFolderName)
                    showNewFolder = false; newFolderName = ""
                }) { Text(stringResource(R.string.simple_alert_save_confirm)) }
            },
            dismissButton = {
                TextButton(onClick = { showNewFolder = false; newFolderName = "" }) {
                    Text(stringResource(R.string.simple_alert_save_cancel))
                }
            }
        )
    }

    folderToDelete?.let { folder ->
        AlertDialog(
            onDismissRequest = { folderToDelete = null },
            title = { Text(stringResource(R.string.drafts_folder_delete_title)) },
            text  = { Text(stringResource(R.string.drafts_folder_delete_message)) },
            confirmButton = {
                TextButton(onClick = { vm.deleteFolder(folder); folderToDelete = null },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)) {
                    Text(stringResource(R.string.drafts_folder_delete_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { folderToDelete = null }) {
                    Text(stringResource(R.string.simple_alert_save_cancel))
                }
            }
        )
    }

    folderToRename?.let { folder ->
        AlertDialog(
            onDismissRequest = { folderToRename = null },
            title = { Text(stringResource(R.string.drafts_folder_rename_title)) },
            text = {
                OutlinedTextField(
                    value = renameText,
                    onValueChange = { renameText = it },
                    label = { Text(stringResource(R.string.drafts_folder_new_placeholder)) },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    if (renameText.isNotBlank()) vm.renameFolder(folder, renameText)
                    folderToRename = null
                }) { Text(stringResource(R.string.simple_alert_save_confirm)) }
            },
            dismissButton = {
                TextButton(onClick = { folderToRename = null }) {
                    Text(stringResource(R.string.simple_alert_save_cancel))
                }
            }
        )
    }

    draftToEdit?.let { draft ->
        EditDraftSheet(
            draft = draft,
            vm = vm,
            onDismiss = { draftToEdit = null }
        )
    }

    draftToMove?.let { draft ->
        MoveDraftSheet(
            draft = draft,
            vm = vm,
            onDismiss = { draftToMove = null }
        )
    }

    draftForQR?.let { draft ->
        QRCodeDialog(draft = draft, onDismiss = { draftForQR = null })
    }

    importedDraft?.let { draft ->
        AlertDialog(
            onDismissRequest = { importedDraft = null },
            title = { Text(stringResource(R.string.import_dialog_title)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (draft.beneficiaryName.isNotBlank())
                        Text("${stringResource(R.string.qr_label_recipient)}: ${draft.beneficiaryName}",
                            style = MaterialTheme.typography.bodyMedium)
                    if (draft.beneficiaryIBAN.isNotBlank())
                        Text("${stringResource(R.string.qr_label_iban)}: ${IBANValidator.format(draft.beneficiaryIBAN)}",
                            style = MaterialTheme.typography.bodyMedium)
                    if (draft.hasAmount)
                        Text("${stringResource(R.string.qr_label_amount)}: ${draft.amount} EUR",
                            style = MaterialTheme.typography.bodyMedium)
                    if (draft.unstructuredRemittance.isNotBlank())
                        Text("${stringResource(R.string.qr_label_reference)}: ${draft.unstructuredRemittance}",
                            style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(4.dp))
                    OutlinedTextField(
                        value = importDraftName,
                        onValueChange = { importDraftName = it },
                        label = { Text(stringResource(R.string.simple_alert_save_placeholder)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        vm.addDraft(draft.copy(name = importDraftName.ifBlank { "Imported Payment" }))
                        importedDraft = null
                    }
                ) { Text(stringResource(R.string.simple_alert_save_confirm)) }
            },
            dismissButton = {
                TextButton(onClick = { importedDraft = null }) {
                    Text(stringResource(R.string.simple_alert_save_cancel))
                }
            }
        )
    }

    importError?.let { error ->
        AlertDialog(
            onDismissRequest = { importError = null },
            title = { Text(stringResource(R.string.import_error_title)) },
            text = { Text(error) },
            confirmButton = {
                TextButton(onClick = { importError = null }) {
                    Text(stringResource(R.string.advanced_info_ok))
                }
            }
        )
    }
}

// ── Reusable list items ───────────────────────────────────────────────────────

@Composable
fun ListSectionHeader(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FolderListItem(
    folder: DraftFolder,
    count: Int,
    onClick: () -> Unit,
    onRename: () -> Unit,
    onDelete: () -> Unit
) {
    var showMenu by remember { mutableStateOf(false) }

    ListItem(
        headlineContent = { Text(folder.name, fontWeight = FontWeight.Medium) },
        supportingContent = { Text(stringResource(R.string.drafts_folder_draft_count, count)) },
        leadingContent = {
            Icon(Icons.Filled.Folder, null, tint = EpcBlue, modifier = Modifier.size(28.dp))
        },
        trailingContent = {
            Box {
                IconButton(onClick = { showMenu = true }) {
                    Icon(Icons.Filled.MoreVert, null)
                }
                DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.drafts_folder_rename)) },
                        onClick = { showMenu = false; onRename() },
                        leadingIcon = { Icon(Icons.Filled.Edit, null) }
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.drafts_folder_delete_confirm),
                            color = MaterialTheme.colorScheme.error) },
                        onClick = { showMenu = false; onDelete() },
                        leadingIcon = { Icon(Icons.Filled.Delete, null,
                            tint = MaterialTheme.colorScheme.error) }
                    )
                }
            }
        },
        modifier = Modifier.combinedClickable(onClick = onClick)
    )
    HorizontalDivider(modifier = Modifier.padding(start = 56.dp))
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DraftListItem(
    draft: PaymentDraft,
    folderName: String?,
    onClick: () -> Unit,
    onQR: () -> Unit,
    onMove: () -> Unit,
    onDelete: () -> Unit
) {
    var showMenu by remember { mutableStateOf(false) }

    ListItem(
        headlineContent = { Text(draft.name, fontWeight = FontWeight.Medium) },
        supportingContent = {
            Column {
                Text("${draft.beneficiaryName}  •  ${IBANValidator.format(draft.beneficiaryIBAN)}",
                    style = MaterialTheme.typography.bodySmall)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (draft.hasAmount) {
                        Text("${draft.amount} EUR  •  ",
                            style = MaterialTheme.typography.bodySmall,
                            color = EpcBlue,
                            fontWeight = FontWeight.SemiBold)
                    }
                    Text(relativeDate(draft.updatedAt),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (folderName != null) {
                        Text("  •  📁 $folderName",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        },
        trailingContent = {
            Box {
                IconButton(onClick = { showMenu = true }) { Icon(Icons.Filled.MoreVert, null) }
                DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.drafts_swipe_qrcode)) },
                        onClick = { showMenu = false; onQR() },
                        leadingIcon = { Icon(Icons.Filled.QrCode, null) }
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.drafts_swipe_move)) },
                        onClick = { showMenu = false; onMove() },
                        leadingIcon = { Icon(Icons.Filled.DriveFileMove, null) }
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.drafts_swipe_delete),
                            color = MaterialTheme.colorScheme.error) },
                        onClick = { showMenu = false; onDelete() },
                        leadingIcon = { Icon(Icons.Filled.Delete, null,
                            tint = MaterialTheme.colorScheme.error) }
                    )
                }
            }
        },
        modifier = Modifier.combinedClickable(onClick = onClick)
    )
    HorizontalDivider(modifier = Modifier.padding(start = 16.dp))
}

private fun relativeDate(timestamp: Long): String {
    val diff = System.currentTimeMillis() - timestamp
    return when {
        diff < 60_000         -> "just now"
        diff < 3_600_000      -> "${diff / 60_000}m ago"
        diff < 86_400_000     -> "${diff / 3_600_000}h ago"
        else                  -> SimpleDateFormat("d MMM", Locale.getDefault()).format(Date(timestamp))
    }
}