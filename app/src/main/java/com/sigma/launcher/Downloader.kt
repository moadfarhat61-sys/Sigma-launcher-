package com.sigma.launcher

import android.app.Activity
import android.widget.TextView
import org.json.JSONObject
import java.io.File
import java.net.URL
import java.util.concurrent.Callable
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicLong

private class Item(val url: String, val file: File, val size: Long)

object Downloader {
    @Volatile private var busy = false

    fun start(activity: Activity, version: String, button: TextView) {
        if (busy) return
        busy = true
        button.keepScreenOn = true
        fun show(t: String) = activity.runOnUiThread { button.text = t }
        show("CHECKING...")

        Thread {
            try {
                val manifest = JSONObject(URL("https://piston-meta.mojang.com/mc/game/version_manifest_v2.json").readText())
                    .getJSONArray("versions")
                val url = (0 until manifest.length())
                    .map { manifest.getJSONObject(it) }
                    .first { it.getString("id") == version }
                    .getString("url")
                val info = JSONObject(URL(url).readText())
                val dir = File(activity.getExternalFilesDir(null), "minecraft")
                val items = mutableListOf<Item>()

                fun add(o: JSONObject, file: File) =
                    items.add(Item(o.getString("url"), file, o.getLong("size")))

                add(info.getJSONObject("downloads").getJSONObject("client"),
                    File(dir, "versions/$version/$version.jar"))

                val libs = info.getJSONArray("libraries")
                for (i in 0 until libs.length()) {
                    val a = libs.getJSONObject(i).optJSONObject("downloads")
                        ?.optJSONObject("artifact") ?: continue
                    add(a, File(dir, "libraries/" + a.getString("path")))
                }

                val index = info.getJSONObject("assetIndex")
                val text = URL(index.getString("url")).readText()
                val indexFile = File(dir, "assets/indexes/" + index.getString("id") + ".json")
                indexFile.parentFile?.mkdirs()
                indexFile.writeText(text)

                val objects = JSONObject(text).getJSONObject("objects")
                for (name in objects.keys()) {
                    val o = objects.getJSONObject(name)
                    val hash = o.getString("hash")
                    val path = hash.take(2) + "/" + hash
                    items.add(Item("https://resources.download.minecraft.net/$path",
                        File(dir, "assets/objects/$path"), o.getLong("size")))
                }

                val all = items.distinctBy { it.file.path }
                val total = all.sumOf { it.size }
                val done = AtomicLong()
                val last = AtomicInteger(-1)

                val pool = Executors.newFixedThreadPool(8)
                try {
                    pool.invokeAll(all.map { item ->
                        Callable {
                            if (item.file.length() != item.size) {
                                item.file.parentFile?.mkdirs()
                                val temp = File(item.file.path + ".part")
                                URL(item.url).openStream().use { input ->
                                    temp.outputStream().use { input.copyTo(it) }
                                }
                                check(temp.length() == item.size)
                                temp.renameTo(item.file)
                            }
                            val percent = (done.addAndGet(item.size) * 100 / total).toInt()
                            if (last.getAndSet(percent) != percent) show("$percent%")
                        }
                    }).forEach { it.get() }
                } finally {
                    pool.shutdown()
                }
                show("READY ✓")
            } catch (e: Exception) {
                show("RETRY")
            }
            busy = false
        }.start()
    }
}
