package com.epcqr.generator.data

import android.app.Application
import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.AndroidViewModel
import java.util.UUID

class DraftsViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = DraftRepository(application)

    val drafts  = mutableStateListOf<PaymentDraft>()
    val folders = mutableStateListOf<DraftFolder>()

    init {
        drafts.addAll(repo.loadDrafts())
        folders.addAll(repo.loadFolders())
    }

    // ── Drafts ──────────────────────────────────────────────────────────────

    fun addDraft(draft: PaymentDraft) {
        val new = draft.copy(
            id        = UUID.randomUUID().toString(),
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis()
        )
        drafts.add(0, new)
        repo.saveDrafts(drafts)
    }

    fun updateDraft(draft: PaymentDraft) {
        val idx = drafts.indexOfFirst { it.id == draft.id }
        if (idx >= 0) {
            drafts[idx] = draft.copy(updatedAt = System.currentTimeMillis())
            repo.saveDrafts(drafts)
        }
    }

    fun deleteDraft(draft: PaymentDraft) {
        drafts.removeAll { it.id == draft.id }
        repo.saveDrafts(drafts)
    }

    fun moveDraft(draft: PaymentDraft, folderId: String?) {
        val idx = drafts.indexOfFirst { it.id == draft.id }
        if (idx >= 0) {
            drafts[idx] = drafts[idx].copy(
                folderId  = folderId,
                updatedAt = System.currentTimeMillis()
            )
            repo.saveDrafts(drafts)
        }
    }

    fun saveAsNewDraft(draft: PaymentDraft, newName: String) {
        addDraft(draft.copy(id = UUID.randomUUID().toString(), name = newName))
    }

    // ── Folders ─────────────────────────────────────────────────────────────

    fun addFolder(name: String): DraftFolder {
        val folder = DraftFolder(name = name)
        folders.add(0, folder)
        repo.saveFolders(folders)
        return folder
    }

    fun renameFolder(folder: DraftFolder, newName: String) {
        val idx = folders.indexOfFirst { it.id == folder.id }
        if (idx >= 0) {
            folders[idx] = folder.copy(name = newName)
            repo.saveFolders(folders)
        }
    }

    fun deleteFolder(folder: DraftFolder) {
        // Move contained drafts back to root
        for (i in drafts.indices) {
            if (drafts[i].folderId == folder.id) {
                drafts[i] = drafts[i].copy(folderId = null)
            }
        }
        folders.removeAll { it.id == folder.id }
        repo.saveDrafts(drafts)
        repo.saveFolders(folders)
    }

    fun draftCount(folderId: String): Int = drafts.count { it.folderId == folderId }

    fun draftsInFolder(folderId: String): List<PaymentDraft> =
        drafts.filter { it.folderId == folderId }

    fun unfiledDrafts(): List<PaymentDraft> = drafts.filter { it.folderId == null }

    fun folderName(folderId: String?): String? =
        folderId?.let { id -> folders.firstOrNull { it.id == id }?.name }

    fun searchDrafts(query: String): List<PaymentDraft> {
        if (query.isBlank()) return emptyList()
        val q = query.trim().lowercase()
        return drafts.filter { d ->
            d.name.lowercase().contains(q) ||
            d.beneficiaryName.lowercase().contains(q) ||
            d.beneficiaryIBAN.lowercase().contains(q) ||
            d.unstructuredRemittance.lowercase().contains(q)
        }
    }
}