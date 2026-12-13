package ai.bfb.azkar.data.user

import android.content.Context
import android.util.AtomicFile
import ai.bfb.azkar.domain.personal.PersonalDhikrLibrary
import ai.bfb.azkar.domain.personal.PersonalDhikrLibraryJsonCodec
import ai.bfb.azkar.domain.personal.PersonalDhikrLibraryRepository
import java.io.File
import java.io.FileOutputStream

/**
 * Atomic, versioned local persistence for user-authored Dhikr.
 * A malformed/newer payload is surfaced and is never replaced by an empty library.
 */
class PersonalDhikrLibraryStore private constructor(
    private val atomicFile: AtomicFile
) : PersonalDhikrLibraryRepository {

    constructor(context: Context) : this(
        AtomicFile(
            File(
                context.applicationContext.filesDir.apply { resolve("azkar_user_content").mkdirs() },
                "azkar_user_content/personal_dhikr_v1.json"
            )
        )
    )

    internal constructor(baseFile: File, testOnly: Boolean = true) : this(AtomicFile(baseFile)) {
        require(testOnly)
        baseFile.parentFile?.let { check(it.exists() || it.mkdirs()) }
    }

    override fun load(): PersonalDhikrLibrary = synchronized(PROCESS_LOCK) {
        val base = atomicFile.baseFile
        if (!base.exists() && !File(base.path + ".bak").exists()) return@synchronized PersonalDhikrLibrary(emptyList())
        atomicFile.openRead().bufferedReader(Charsets.UTF_8).use { reader ->
            PersonalDhikrLibraryJsonCodec.decode(reader.readText())
        }
    }

    override fun save(library: PersonalDhikrLibrary) = synchronized(PROCESS_LOCK) {
        // Validate the current payload first; never overwrite corruption or a future schema.
        load()
        val encoded = PersonalDhikrLibraryJsonCodec.encode(library)
        var output: FileOutputStream? = null
        try {
            val stream = atomicFile.startWrite()
            output = stream
            stream.write(encoded.toByteArray(Charsets.UTF_8))
            stream.fd.sync()
            atomicFile.finishWrite(stream)
        } catch (failure: Exception) {
            output?.let(atomicFile::failWrite)
            throw failure
        }
    }

    private companion object {
        val PROCESS_LOCK = Any()
    }
}
