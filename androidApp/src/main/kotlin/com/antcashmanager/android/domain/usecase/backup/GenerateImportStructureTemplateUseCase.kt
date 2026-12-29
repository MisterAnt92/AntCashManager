package com.antcashmanager.android.domain.usecase.backup

import com.antcashmanager.android.data.backup.BackupConstants
import com.antcashmanager.android.data.backup.CategoryBackup
import com.antcashmanager.android.data.backup.TransactionBackup
import com.antcashmanager.domain.usecase.base.NoParamsUseCase
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * Genera un file JSON leggibile che descrive il formato dati atteso per l'import ("Importa
 * dati con AI"): campi di [TransactionBackup]/[CategoryBackup], istruzioni ed esempi.
 *
 * L'utente fornisce questo file, insieme ai propri dati da importare (di un'altra app, Excel
 * o altro formato), a un assistente AI esterno, che genera un file compatibile con lo stesso
 * formato usato da "Ripristina backup" (`BackupService.restoreBackup`).
 */
class GenerateImportStructureTemplateUseCase(
    dispatcher: CoroutineDispatcher = Dispatchers.Default,
) : NoParamsUseCase<String>(dispatcher) {
    private val json = Json { prettyPrint = true }

    override suspend fun execute(params: Unit): String {
        val template =
            ImportStructureTemplate(
                formatVersion = BackupConstants.CURRENT_VERSION,
                instructions =
                    "Questo file descrive il formato dati di AntCashManager. Usa i dati che ti " +
                        "fornisco (export di un'altra app, un file Excel o altro formato) per " +
                        "generare un nuovo file JSON con questa stessa struttura: un oggetto con " +
                        "\"transactions\" (lista di transazioni) e \"categories\" (lista di categorie), " +
                        "seguendo esattamente i nomi e i tipi dei campi elencati qui sotto. Il file " +
                        "generato potrà poi essere importato in AntCashManager da Impostazioni > " +
                        "Gestione Dati > Ripristina backup.",
                transactionFields = TRANSACTION_FIELDS,
                categoryFields = CATEGORY_FIELDS,
                exampleTransaction =
                    TransactionBackup(
                        id = 1,
                        title = "Spesa supermercato",
                        amount = 42.5,
                        category = "Spesa",
                        type = "EXPENSE",
                        timestamp = System.currentTimeMillis(),
                    ),
                exampleCategory =
                    CategoryBackup(
                        id = 1,
                        name = "Spesa",
                        color = 0xFF90A4AE,
                        type = "EXPENSE",
                    ),
            )
        return json.encodeToString(ImportStructureTemplate.serializer(), template)
    }

    private companion object {
        val TRANSACTION_FIELDS =
            listOf(
                FieldDescription("title", "stringa", true, "Titolo della transazione"),
                FieldDescription("amount", "numero decimale", true, "Importo (positivo)"),
                FieldDescription("category", "stringa", true, "Nome della categoria"),
                FieldDescription("type", "stringa", true, "\"EXPENSE\" (spesa) oppure \"INCOME\" (entrata)"),
                FieldDescription(
                    "timestamp",
                    "numero intero",
                    true,
                    "Data/ora in millisecondi dall'epoch Unix (1 Gennaio 1970)",
                ),
                FieldDescription("notes", "stringa", false, "Note libere (default: vuota)"),
                FieldDescription("payee", "stringa", false, "Controparte/beneficiario (default: vuota)"),
                FieldDescription("paymentType", "stringa", false, "\"ELECTRONIC\" o \"CASH\" (default: ELECTRONIC)"),
            )
        val CATEGORY_FIELDS =
            listOf(
                FieldDescription("name", "stringa", true, "Nome della categoria"),
                FieldDescription("color", "numero intero", true, "Colore ARGB come intero (es. 0xFF90A4AE)"),
                FieldDescription("type", "stringa", false, "\"EXPENSE\" o \"INCOME\" (default: EXPENSE)"),
            )
    }
}

@Serializable
private data class ImportStructureTemplate(
    val formatVersion: Int,
    val instructions: String,
    val transactionFields: List<FieldDescription>,
    val categoryFields: List<FieldDescription>,
    val exampleTransaction: TransactionBackup,
    val exampleCategory: CategoryBackup,
)

@Serializable
private data class FieldDescription(
    val name: String,
    val type: String,
    val required: Boolean,
    val description: String,
)
