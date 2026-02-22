package com.epcqr.generator.data

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.io.File

class DraftRepository(context: Context) {

    private val gson = Gson()
    private val draftsFile  = File(context.filesDir, "drafts.json")
    private val foldersFile = File(context.filesDir, "folders.json")

    // ── Drafts ──────────────────────────────────────────────────────────────

    fun saveDrafts(drafts: List<PaymentDraft>) {
        draftsFile.writeText(gson.toJson(drafts))
    }

    fun loadDrafts(): List<PaymentDraft> = try {
        val type = object : TypeToken<List<PaymentDraft>>() {}.type
        gson.fromJson<List<PaymentDraft>>(draftsFile.readText(), type) ?: emptyList()
    } catch (_: Exception) { emptyList() }

    // ── Folders ─────────────────────────────────────────────────────────────

    fun saveFolders(folders: List<DraftFolder>) {
        foldersFile.writeText(gson.toJson(folders))
    }

    fun loadFolders(): List<DraftFolder> = try {
        val type = object : TypeToken<List<DraftFolder>>() {}.type
        gson.fromJson<List<DraftFolder>>(foldersFile.readText(), type) ?: emptyList()
    } catch (_: Exception) { emptyList() }
}