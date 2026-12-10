package com.example.bandrehearsal.data

import android.content.Context
import android.util.AtomicFile
import com.example.bandrehearsal.domain.Song
import java.io.File
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

/** Falha forçada para demonstrar o estado de erro da interface. */
class SimulatedLoadException : IOException("Falha simulada de carregamento")

/**
 * Lê e grava o repertório em um arquivo JSON no armazenamento interno do app.
 * Todo acesso a disco roda em [Dispatchers.IO]. Na primeira execução, o arquivo é
 * criado a partir de `assets/initial_setlist.json`.
 */
class SongsRepository(context: Context) {

    private val appContext = context.applicationContext
    private val writeMutex = Mutex()

    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private val storageFile: File
        get() = File(appContext.filesDir, STORAGE_FILE_NAME)

    suspend fun loadSongs(simulateFailure: Boolean = false): List<Song> =
        withContext(Dispatchers.IO) {
            delay(LOAD_DELAY_MS) // deixa o estado "carregando" perceptível na tela
            if (simulateFailure) throw SimulatedLoadException()
            if (!storageFile.exists()) return@withContext restoreInitialSongs()
            decode(AtomicFile(storageFile).readFully().decodeToString())
        }

    suspend fun saveSongs(songs: List<Song>) = withContext(Dispatchers.IO) {
        writeToDisk(songs)
    }

    suspend fun restoreInitialSongs(): List<Song> = withContext(Dispatchers.IO) {
        val seedText = appContext.assets.open(SEED_ASSET_NAME).bufferedReader().use { it.readText() }
        val songs = decode(seedText)
        writeToDisk(songs)
        songs
    }

    private fun decode(text: String): List<Song> =
        json.decodeFromString<List<SongDto>>(text).map { it.toDomain() }

    private suspend fun writeToDisk(songs: List<Song>) {
        val text = json.encodeToString(songs.map { it.toDto() })
        writeMutex.withLock {
            val atomicFile = AtomicFile(storageFile)
            val stream = atomicFile.startWrite()
            try {
                stream.write(text.toByteArray())
                atomicFile.finishWrite(stream)
            } catch (e: IOException) {
                atomicFile.failWrite(stream)
                throw e
            }
        }
    }

    private companion object {
        const val STORAGE_FILE_NAME = "setlist.json"
        const val SEED_ASSET_NAME = "initial_setlist.json"
        const val LOAD_DELAY_MS = 700L
    }
}
