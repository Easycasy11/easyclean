package com.easycasy11.easyclean

import java.io.File
import java.io.FileInputStream
import java.security.MessageDigest

/**
 * Finds byte-identical files: size first, then a 32 KB head hash, then a full SHA-256.
 * Only files that match at every step are reported.
 */
object DupeScanner {

    private const val MIN_SIZE = 8 * 1024L
    private const val MAX_CANDIDATES = 900
    private const val MAX_FILE_BYTES = 400L * 1024 * 1024

    fun scan(files: List<File>, onProgress: (Int) -> Unit = {}): List<DupeGroup> {
        val candidates = files.filter { it.isFile && it.length() >= MIN_SIZE && it.length() <= MAX_FILE_BYTES }
            .take(MAX_CANDIDATES)
        if (candidates.size < 2) return emptyList()

        // step 1: same size
        val bySize = HashMap<Long, MutableList<File>>()
        for (f in candidates) {
            bySize.getOrPut(f.length()) { ArrayList() }.add(f)
        }
        val sameSize = bySize.values.filter { it.size > 1 }.flatten()
        if (sameSize.size < 2) return emptyList()

        // step 2: same first 32 KB
        val byHead = HashMap<String, MutableList<File>>()
        var done = 0
        for (f in sameSize) {
            val head = hash(f, 32 * 1024, full = false) ?: continue
            byHead.getOrPut("${f.length()}-$head") { ArrayList() }.add(f)
            done++
            if (done % 20 == 0) onProgress(done)
        }
        val sameHead = byHead.values.filter { it.size > 1 }.flatten()
        if (sameHead.size < 2) return emptyList()

        // step 3: full sha-256
        val byFull = HashMap<String, MutableList<File>>()
        for (f in sameHead) {
            val full = hash(f, 0, full = true) ?: continue
            byFull.getOrPut(full) { ArrayList() }.add(f)
        }

        val groups = ArrayList<DupeGroup>()
        for ((_, list) in byFull) {
            if (list.size > 1) {
                list.sortBy { it.absolutePath.length }
                groups.add(DupeGroup(list[0].length(), list))
            }
        }
        groups.sortByDescending { it.wasted }
        return groups
    }

    private fun hash(file: File, limit: Int, full: Boolean): String? {
        return try {
            val md = MessageDigest.getInstance("SHA-256")
            FileInputStream(file).use { input ->
                val buffer = ByteArray(64 * 1024)
                var read = 0
                var remaining = if (full) Long.MAX_VALUE else limit.toLong()
                while (remaining > 0) {
                    val want = minOf(buffer.size.toLong(), remaining).toInt()
                    val n = input.read(buffer, 0, want)
                    if (n <= 0) break
                    md.update(buffer, 0, n)
                    read += n
                    remaining -= n
                }
            }
            md.digest().joinToString("") { b -> String.format("%02x", b) }
        } catch (e: Exception) {
            null
        }
    }
}
