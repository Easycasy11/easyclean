package com.easycasy11.easyclean

import android.content.Context
import android.os.Environment
import java.io.File
import java.util.Locale

/**
 * Walks shared storage once and classifies what it finds.
 * Everything here is a real file on the device; nothing is estimated.
 */
object StorageScanner {

    private const val MAX_FILES = 60000
    private const val MAX_DEPTH = 12

    class Junk(val key: String) {
        val files = ArrayList<File>()
        var size = 0L
        fun add(f: File, s: Long) {
            files.add(f)
            size += s
        }
    }

    class Result(
        val junk: List<Junk>,
        val largest: List<FoundFile>,
        val typeCounts: Map<String, LongArray>,
        val emptyDirs: List<File>,
        val apkFiles: List<File>,
        val typeFiles: Map<String, List<File>>,
        val allFiles: List<File>,
        val scannedFiles: Int,
        val totalBytes: Long
    ) {
        val junkBytes: Long get() = junk.sumOf { it.size }
        val junkFiles: Int get() = junk.sumOf { it.files.size }
    }

    fun typeOf(name: String): String {
        val n = name.lowercase(Locale.US)
        return when {
            n.endsWith(".jpg") || n.endsWith(".jpeg") || n.endsWith(".png") || n.endsWith(".webp") ||
                n.endsWith(".gif") || n.endsWith(".bmp") || n.endsWith(".heic") -> "image"
            n.endsWith(".mp4") || n.endsWith(".mkv") || n.endsWith(".avi") || n.endsWith(".mov") ||
                n.endsWith(".3gp") || n.endsWith(".webm") -> "video"
            n.endsWith(".mp3") || n.endsWith(".m4a") || n.endsWith(".aac") || n.endsWith(".wav") ||
                n.endsWith(".ogg") || n.endsWith(".opus") -> "audio"
            n.endsWith(".pdf") || n.endsWith(".doc") || n.endsWith(".docx") || n.endsWith(".xls") ||
                n.endsWith(".xlsx") || n.endsWith(".ppt") || n.endsWith(".pptx") || n.endsWith(".txt") -> "doc"
            n.endsWith(".zip") || n.endsWith(".rar") || n.endsWith(".7z") || n.endsWith(".tar") ||
                n.endsWith(".gz") -> "archive"
            n.endsWith(".apk") -> "apk"
            else -> "other"
        }
    }

    private fun isTemp(name: String): Boolean {
        val n = name.lowercase(Locale.US)
        return n.endsWith(".tmp") || n.endsWith(".temp") || n.endsWith(".part") ||
            n.endsWith(".crdownload") || n.endsWith(".bak") || n.endsWith(".log") ||
            n == ".ds_store" || n.endsWith(".download") || n.startsWith("~$")
    }

    private fun isThumb(path: String, name: String): Boolean {
        val p = path.lowercase(Locale.US)
        return p.contains("/.thumbnails") || p.contains("/thumbnails/") ||
            (name.lowercase(Locale.US).startsWith("thumb") && p.contains("dcim"))
    }

    fun scan(context: Context, onProgress: (String) -> Unit = {}): Result {
        val junkMap = LinkedHashMap<String, Junk>()
        val largest = ArrayList<FoundFile>()
        val typeCounts = HashMap<String, LongArray>()
        val emptyDirs = ArrayList<File>()
        val apks = ArrayList<File>()
        val typeFiles = HashMap<String, MutableList<File>>()
        val allFiles = ArrayList<File>()
        var scanned = 0
        var totalBytes = 0L

        val roots = ArrayList<File>()
        try {
            Environment.getExternalStorageDirectory()?.let { roots.add(it) }
        } catch (e: Exception) {
            // ignore
        }

        val ownDir = context.filesDir.absolutePath
        val stack = ArrayList<Pair<File, Int>>()
        roots.forEach { stack.add(Pair(it, 0)) }
        val seenDirs = HashSet<String>()
        val now = System.currentTimeMillis()

        while (stack.isNotEmpty() && scanned < MAX_FILES) {
            val (dir, depth) = stack.removeAt(stack.size - 1)
            if (depth > MAX_DEPTH) continue
            val dirPath = dir.absolutePath
            if (!seenDirs.add(dirPath)) continue
            if (dirPath.contains("/Android/data") || dirPath.contains("/Android/obb")) continue
            if (dirPath.startsWith(ownDir)) continue

            val children = try {
                dir.listFiles()
            } catch (e: Exception) {
                null
            } ?: continue

            if (children.isEmpty() && depth > 1 && !dirPath.endsWith("/0")) {
                emptyDirs.add(dir)
                continue
            }

            for (f in children) {
                if (scanned >= MAX_FILES) break
                try {
                    if (f.isDirectory) {
                        stack.add(Pair(f, depth + 1))
                        continue
                    }
                    if (!f.isFile) continue
                    val size = f.length()
                    scanned++
                    totalBytes += size
                    val name = f.name
                    val path = f.absolutePath

                    val type = typeOf(name)
                    val counts = typeCounts.getOrPut(type) { LongArray(2) }
                    counts[0] = counts[0] + 1
                    counts[1] = counts[1] + size

                    if (type == "apk") apks.add(f)
                    val list = typeFiles.getOrPut(type) { ArrayList() }
                    if (list.size < 200) list.add(f)
                    if (size >= 8 * 1024 && allFiles.size < 20000) allFiles.add(f)

                    // junk rules
                    if (size == 0L) {
                        junkMap.getOrPut("empty") { Junk("empty") }.add(f, size)
                    } else if (isTemp(name)) {
                        junkMap.getOrPut("temp") { Junk("temp") }.add(f, size)
                    } else if (isThumb(path, name)) {
                        junkMap.getOrPut("thumb") { Junk("thumb") }.add(f, size)
                    } else if (type == "apk" && now - f.lastModified() > 30L * 24 * 3600 * 1000) {
                        junkMap.getOrPut("oldapk") { Junk("oldapk") }.add(f, size)
                    }

                    // biggest files
                    if (size > 1024 * 1024) {
                        largest.add(FoundFile(f, size, type))
                        if (largest.size > 200) {
                            largest.sortByDescending { it.size }
                            while (largest.size > 20) largest.removeAt(largest.size - 1)
                        }
                    }
                } catch (e: Exception) {
                    // unreadable entry, skip it
                }
            }
            if (scanned % 500 == 0) onProgress("$scanned")
        }

        largest.sortByDescending { it.size }
        val topLargest = if (largest.size > 20) largest.subList(0, 20) else largest

        val junkList = ArrayList<Junk>()
        for (key in listOf("temp", "thumb", "empty", "oldapk")) {
            junkMap[key]?.let { if (it.files.isNotEmpty()) junkList.add(it) }
        }

        return Result(
            junk = junkList,
            largest = ArrayList(topLargest),
            typeCounts = typeCounts,
            emptyDirs = emptyDirs,
            apkFiles = apks,
            typeFiles = typeFiles,
            allFiles = allFiles,
            scannedFiles = scanned,
            totalBytes = totalBytes
        )
    }
}
