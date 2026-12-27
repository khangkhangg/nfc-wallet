package com.tapvault.ui.vm

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import com.tapvault.data.VaultBackup
import com.tapvault.data.repo.CardRepository
import com.tapvault.security.VaultCrypto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class SettingsViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = CardRepository(app)

    sealed interface Status {
        data class Ok(val message: String) : Status
        data class Err(val message: String) : Status
    }

    suspend fun export(uri: Uri, password: CharArray): Status = withContext(Dispatchers.IO) {
        try {
            val cards = repo.getAllOnce()
            if (cards.isEmpty()) return@withContext Status.Err("Vault is empty — nothing to export.")
            val blob = VaultCrypto.encrypt(VaultBackup.export(cards), password)
            val resolver = getApplication<Application>().contentResolver
            resolver.openOutputStream(uri)?.use { it.write(blob) }
                ?: return@withContext Status.Err("Couldn't open the file for writing.")
            Status.Ok("Exported ${cards.size} card${if (cards.size == 1) "" else "s"} (encrypted).")
        } catch (e: Exception) {
            Status.Err(e.message ?: "Export failed.")
        } finally {
            password.fill('\u0000')
        }
    }

    suspend fun import(uri: Uri, password: CharArray): Status = withContext(Dispatchers.IO) {
        try {
            val resolver = getApplication<Application>().contentResolver
            val bytes = resolver.openInputStream(uri)?.use { it.readBytes() }
                ?: return@withContext Status.Err("Couldn't open the file.")
            val plain = VaultCrypto.decrypt(bytes, password)
            val n = repo.importCards(VaultBackup.import(plain))
            Status.Ok("Imported $n card${if (n == 1) "" else "s"}.")
        } catch (e: VaultCrypto.BadPasswordException) {
            Status.Err(e.message ?: "Wrong password.")
        } catch (e: Exception) {
            Status.Err("Import failed: ${e.message}")
        } finally {
            password.fill('\u0000')
        }
    }
}
