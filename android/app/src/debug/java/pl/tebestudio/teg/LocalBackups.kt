package pl.tebestudio.teg

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import java.io.File
import java.security.KeyStore
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey

internal data class BackupInfo(val time: Long, val bytes: Long)
internal data class RestoredChild(val id: Long, val points: Long, val minor: Long, val pending: Int)
internal data class BackupStatus(val copies: List<BackupInfo>, val created: Boolean, val overLimit: Boolean)

private fun deviceKey(alias: String, create: Boolean): SecretKey {
    val provider = "AndroidKeyStore"
    val store = KeyStore.getInstance(provider).apply { load(null) }
    (store.getKey(alias, null) as? SecretKey)?.let { return it }
    require(create)
    val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, provider)
    generator.init(KeyGenParameterSpec.Builder(alias, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
        .setKeySize(256).setBlockModes(KeyProperties.BLOCK_MODE_GCM)
        .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE).build())
    return generator.generateKey()
}

internal class LocalBackups(
    private val context: Context, private val store: DemoStore,
    private val now: () -> Long = System::currentTimeMillis,
    private val key: (String, Boolean) -> SecretKey = ::deviceKey
) {
    private val policy get() = store.readableDatabase.archivePolicy()
    // Each removal switches to a new archive directory in the same SQLite transaction.
    // If verification or commit fails, readers still see all original copies.
    private val base get() = File(context.noBackupFilesDir, "archives/" + policy.family)
    private fun directory(batch: String?) = if (batch == null) base else File(base, batch)
    private val folder get() = directory(store.readableDatabase.removalBatches().lastOrNull())

    private fun retireCopies(): Boolean {
        val batches = store.readableDatabase.removalBatches()
        if (batches.isEmpty()) return true
        var ok = true
        for (dir in listOf(base) + batches.dropLast(1).map { directory(it) }) {
            if (!dir.exists()) continue
            val entries = dir.listFiles() ?: return false
            for (file in entries) {
                if (file.isFile && (file.name == "pending.tmp" ||
                        (file.extension == "teg" && file.nameWithoutExtension.toLongOrNull() != null))) {
                    if (!file.delete()) ok = false
                }
            }
        }
        return ok
    }

    fun preview(actor: DemoProfile, child: Long): RemovalPreview = synchronized(lock) {
        require(actor == DemoProfile.PARENT)
        store.transaction { store.removalPreview(actor, child, list(actor)) }
    }

    // Only the owner screen calls this after a fresh successful system credential challenge.
    fun remove(actor: DemoProfile, plan: RemovalPreview, authorized: Boolean): Boolean = synchronized(lock) {
        require(actor == DemoProfile.PARENT && authorized && plan.ready)
        store.transaction { db ->
            require(store.removalPreview(actor, plan.child.id, list(actor)) == plan)
            db.closeProfile(plan)
            // Do not rotate or unlink any old files until the database transaction commits.
            check(saveLocked(actor, true).created)
        }
        retireCopies()
    }
    private fun files() = folder.listFiles().orEmpty().filter {
        it.isFile && it.extension == "teg" && it.nameWithoutExtension.toLongOrNull() != null
    }.sortedByDescending { it.nameWithoutExtension.toLong() }

    private fun File.info() = BackupInfo(nameWithoutExtension.toLong(), length())

    fun list(actor: DemoProfile): List<BackupInfo> = synchronized(lock) {
        require(actor == DemoProfile.PARENT)
        files().map { it.info() }
    }

    private fun read(file: File, codec: ArchiveCodec): ByteArray {
        require(file.length() in 29L..(8L * 1024 * 1024 + 28))
        return codec.open(file.readBytes())
    }

    private fun codec(create: Boolean) = ArchiveCodec(key("teg.local." + policy.family, create), policy.family)

    // The test restore always uses a new, empty, in-memory database. Never replace a live ledger.
    private fun verify(actor: DemoProfile, data: ByteArray) =
        DemoStore(context, database = null).use { target ->
            target.restoreData(actor, data, policy.family)
            target.children().map {
                val state = target.inspectRestored(it.id)
                RestoredChild(it.id, state.points, state.minor, state.pending.size)
            }
        }

    fun restore(actor: DemoProfile, copy: BackupInfo): List<RestoredChild> = synchronized(lock) {
        require(actor == DemoProfile.PARENT)
        val file = files().single { it.info() == copy }
        verify(actor, read(file, codec(false)))
    }

    fun save(actor: DemoProfile, manual: Boolean): BackupStatus = synchronized(lock) {
        require(actor == DemoProfile.PARENT)
        check(retireCopies())
        saveLocked(actor, manual)
    }

    private fun saveLocked(actor: DemoProfile, manual: Boolean): BackupStatus {
        val prior = files()
        val previous = prior.firstOrNull()?.info()
        val time = now()
        val budget = policy.megabytes * 1_000_000L
        fun status(created: Boolean): BackupStatus {
            val current = files().map { it.info() }
            return BackupStatus(current, created, current.sumOf { it.bytes } > budget)
        }
        val codec = codec(previous == null)
        val latest = if (manual) null else prior.firstOrNull()?.let { read(it, codec) }
        if (!manual && previous != null && time - previous.time < 86_400_000L) return status(false)
        val data = store.archiveData(actor)
        if (!manual && latest != null && latest.contentEquals(data)) return status(false)
        val encrypted = codec.seal(data)
        require(encrypted.size <= budget)
        val dir = folder
        check(dir.isDirectory || dir.mkdirs())
        val stamp = maxOf(time, (previous?.time ?: 0L) + 1)
        val target = File(dir, "$stamp.teg")
        val temp = File(dir, "pending.tmp")
        try {
            temp.outputStream().use { out -> out.write(encrypted); out.fd.sync() }
            val decoded = read(temp, codec)
            check(data.contentEquals(decoded))
            verify(actor, decoded)
            check(!target.exists() && temp.renameTo(target))
        } finally { if (temp.exists()) temp.delete() }
        var used = encrypted.size.toLong() + prior.sumOf { it.length() }
        var count = prior.size + 1
        for (old in prior.asReversed()) {
            if (count <= 7 && used <= budget) break
            val size = old.length()
            if (old.delete()) { used -= size; count-- }
        }
        return status(true)
    }

    private companion object { val lock = Any() }
}
