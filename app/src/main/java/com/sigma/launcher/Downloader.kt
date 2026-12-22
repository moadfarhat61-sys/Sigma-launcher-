package com.sigma.launcher

import android.app.Activity
import android.widget.TextView
import org.json.JSONObject
import java.io.File
import java.net.URL

object Downloader {
    private var busy = false

    fun start(activity: Activity, version: String, button: TextView) {
        if (busy) return
        busy = true
        fun show(t: String) = activity.runOnUiThread { button.text = t }
        show("0%")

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

                val files = mutableListOf<Pair<JSONObject, File>>()
                files.add(info.getJSONObject("downloads").getJSONObject("client") to
                    File(dir, "versions/$version/$version.jar"))
                val libs = info.getJSONArray("libraries")
                for (i in 0 until libs.length()) {
                    val a = libs.getJSONObject(i).optJSONObject("downloads")
                        ?.optJSONObject("artifact") ?: continue
                    files.add(a to File(dir, "libraries/" + a.getString("path")))
                }

                val total = files.sumOf { it.first.getLong("size") }
                var done = 0L
                var last = 0
                for ((a, file) in files) {
                    val size = a.getLong("size")
                    if (file.length() == size) {
                        done += size
                        continue
                    }
                    file.parentFile?.mkdirs()
                    URL(a.getString("url")).openStream().use { input ->
                        file.outputStream().use { out ->
                            val buf = ByteArray(65536)
                            while (true) {
                                val n = input.read(buf)
                                if (n < 0) break
                                out.write(buf, 0, n)
                                done += n
                                val percent = (done * 100 / total).toInt()
                                if (percent != last) {
                                    last = percent
                                    show("$percent%")
                                }
                            }
                        }
                    }
                }
                show("DOWNLOADED ✓")
            } catch (e: Exception) {
                show("RETRY")
            }
            busy = false
        }.start()
    }
}
