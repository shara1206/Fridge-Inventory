package com.sharawang.fridge.data.backup

import android.content.Context
import android.net.Uri
import com.sharawang.fridge.data.local.ConsumptionEvent
import com.sharawang.fridge.data.local.FoodItem
import com.sharawang.fridge.data.local.isFinished
import com.sharawang.fridge.data.names.NameMemory
import com.sharawang.fridge.data.names.NameMemoryRepository
import com.sharawang.fridge.data.repo.InventoryRepository
import com.sharawang.fridge.receipt.ReceiptTextExport
import java.time.LocalDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** How an import should treat what is already in the database. */
enum class ImportMode {
    /** Fold the file into the current kitchen, merging repeats by name and area. */
    MERGE,

    /** Wipe first. For moving to a new phone, where "merge" would double everything. */
    REPLACE
}

/**
 * Export and import of the whole inventory as a file the user owns.
 *
 * Writes through the Storage Access Framework, so the app needs no storage permission and
 * the user picks where the file lands.
 */
class BackupRepository(
    private val context: Context,
    private val repository: InventoryRepository,
    private val names: NameMemoryRepository
) {

    /** Suggested filename; the user can rename it in the system picker. */
    fun suggestedFileName(today: LocalDate = LocalDate.now()): String =
        "fridge-inventory-$today.json"

    /** @return how many item rows were written. The consumption log rides along. */
    suspend fun exportTo(uri: Uri): Int = withContext(Dispatchers.IO) {
        val items = repository.allItems()
        val text = InventoryBackup.encode(
            items,
            events = repository.allEvents(),
            names = NameMemory.toList(names.all())
        )
        context.contentResolver.openOutputStream(uri, "wt")?.use { stream ->
            stream.write(text.toByteArray())
        } ?: throw BackupFormatException("Could not open that file for writing")
        items.size
    }

    fun suggestedReceiptTextFileName(today: LocalDate = LocalDate.now()): String =
        "fridge-receipts-ocr-$today.txt"

    /**
     * Writes the raw OCR text of every scanned receipt to a text file, for reporting bad
     * parses. Not a backup: receipts are not read back in.
     *
     * @return how many receipts were written.
     */
    suspend fun exportReceiptText(uri: Uri): Int = withContext(Dispatchers.IO) {
        val purchases = repository.allPurchases()
        context.contentResolver.openOutputStream(uri, "wt")?.use { stream ->
            stream.write(ReceiptTextExport.format(purchases).toByteArray())
        } ?: throw BackupFormatException("Could not open that file for writing")
        purchases.size
    }

    /** @return how many rows were read out of the file. */
    suspend fun importFrom(uri: Uri, mode: ImportMode): Int = withContext(Dispatchers.IO) {
        val text = context.contentResolver.openInputStream(uri)?.use { stream ->
            stream.readBytes().decodeToString()
        } ?: throw BackupFormatException("Could not open that file")

        val items = InventoryBackup.decode(text)
        val events = InventoryBackup.decodeEvents(text)
        val remembered = InventoryBackup.decodeNames(text)
        when (mode) {
            ImportMode.REPLACE -> repository.replaceAll(items, events)
            ImportMode.MERGE -> merge(items, events)
        }
        // After the inventory, which is what matters if this fails. A file from before names
        // were backed up has none, and replacing with that would wipe this phone's for nothing.
        if (remembered.isNotEmpty()) {
            names.import(remembered, replace = mode == ImportMode.REPLACE)
        }
        items.size
    }

    /**
     * Finished rows are history and simply appended — merging them would rewrite the past.
     * Live rows go through the same merge path as a repeat purchase, so importing a backup
     * onto a kitchen that already has spinach in it reads as "2 spinach", not two lines.
     *
     * One transaction for the whole file: a failure on row 40 should not leave 39 of them
     * imported, because importing the same file again would then double those 39.
     */
    private suspend fun merge(items: List<FoodItem>, events: List<ConsumptionEvent>): Unit =
        repository.inTransaction {
            val (history, live) = items.partition { it.isFinished }
            if (history.isNotEmpty()) repository.insertAll(history)
            live.forEach { repository.addOrMerge(it) }
            // Log entries are appended for the same reason: they are dated statements about the
            // past. Importing the same file twice will duplicate them, which is the honest
            // failure — silently discarding entries would lose a kitchen's history.
            if (events.isNotEmpty()) repository.insertAllEvents(events)
        }
}
