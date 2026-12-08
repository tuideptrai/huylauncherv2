package com.movtery.zalithlauncher.feature.update

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import com.movtery.zalithlauncher.BuildConfig
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.feature.log.Logging
import com.movtery.zalithlauncher.task.TaskExecutors.Companion.runInUIThread
import com.movtery.zalithlauncher.ui.dialog.TipDialog
import com.movtery.zalithlauncher.utils.http.NetworkUtils
import com.movtery.zalithlauncher.utils.path.UrlManager
import okhttp3.Call
import okhttp3.Callback
import okhttp3.Response
import org.json.JSONArray
import java.io.IOException

/**
 * HUYLAUNCHER update checker.
 * Looks at the newest release of the project's own GitHub repository (BuildConfig.UPDATE_REPO),
 * and tells the user to update when the release's build number is higher than the installed one.
 * Build numbers are the trailing number of the tag / version name (e.g. v1.0.0-alpha.7 -> 7).
 */
object HuyUpdateChecker {
    private const val PREFS = "huylauncher_stats"
    private const val KEY_DISMISSED = "dismissed_update"
    private const val COOLDOWN = 5 * 60 * 1000L

    data class UpdateInfo(val tag: String, val url: String, val build: Int)

    fun interface Listener {
        fun onUpdateAvailable(info: UpdateInfo)
    }

    @JvmField
    @Volatile
    var latest: UpdateInfo? = null

    private var lastCheck = 0L
    private val pending = mutableListOf<Listener>()

    private fun buildOf(text: String): Int =
        Regex("(\\d+)$").find(text.trim())?.value?.toIntOrNull() ?: 0

    private fun toast(context: Context, res: Int) {
        runInUIThread { Toast.makeText(context, res, Toast.LENGTH_SHORT).show() }
    }

    @JvmStatic
    fun openRelease(context: Context, info: UpdateInfo) {
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(info.url))
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        } catch (e: Exception) {
            Logging.e("HuyUpdate", e.toString())
        }
    }

    /**
     * @param force true when the user pressed "check for updates" (always shows a result)
     * @param listener optional callback when a newer version exists (used by the home banner)
     */
    @JvmStatic
    @JvmOverloads
    @Synchronized
    fun check(context: Context, force: Boolean, listener: Listener? = null) {
        val now = System.currentTimeMillis()
        if (!force && now - lastCheck < COOLDOWN) {
            val known = latest
            if (known != null) listener?.onUpdateAvailable(known)
            else if (listener != null) pending.add(listener)
            return
        }
        if (!NetworkUtils.isNetworkAvailable(context)) {
            if (force) toast(context, R.string.generic_no_network)
            return
        }
        lastCheck = now
        if (listener != null) pending.add(listener)

        val url = "https://api.github.com/repos/${BuildConfig.UPDATE_REPO}/releases?per_page=5"
        val request = UrlManager.createRequestBuilder(url)
            .header("Accept", "application/vnd.github+json")
            .build()

        UrlManager.createOkHttpClient().newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                if (force) toast(context, R.string.huy_update_failed)
            }

            override fun onResponse(call: Call, response: Response) {
                response.use {
                    if (!it.isSuccessful) {
                        if (force) toast(context, R.string.huy_update_failed)
                        return
                    }
                    try {
                        val arr = JSONArray(it.body!!.string())
                        var info: UpdateInfo? = null
                        for (i in 0 until arr.length()) {
                            val obj = arr.getJSONObject(i)
                            if (obj.optBoolean("draft")) continue
                            val tag = obj.getString("tag_name")
                            info = UpdateInfo(tag, obj.optString("html_url"), buildOf(tag))
                            break
                        }
                        val found = info
                        val current = buildOf(BuildConfig.VERSION_NAME)
                        if (found != null && found.build > current) {
                            latest = found
                            val toNotify = synchronized(this@HuyUpdateChecker) {
                                val copy = pending.toList(); pending.clear(); copy
                            }
                            toNotify.forEach { l -> l.onUpdateAvailable(found) }
                            showDialog(context, found, force)
                        } else {
                            latest = null
                            if (force) toast(context, R.string.huy_update_latest)
                        }
                    } catch (e: Exception) {
                        Logging.e("HuyUpdate", e.toString())
                        if (force) toast(context, R.string.huy_update_failed)
                    }
                }
            }
        })
    }

    private fun showDialog(context: Context, info: UpdateInfo, force: Boolean) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (!force && prefs.getString(KEY_DISMISSED, "") == info.tag) return
        runInUIThread {
            try {
                TipDialog.Builder(context)
                    .setTitle(R.string.huy_update_title)
                    .setMessage(context.getString(R.string.huy_update_message, info.tag, BuildConfig.VERSION_NAME))
                    .setConfirm(R.string.huy_update_now)
                    .setCancel(R.string.huy_update_later)
                    .setCancelable(false)
                    .setConfirmClickListener { openRelease(context, info) }
                    .setCancelClickListener { prefs.edit().putString(KEY_DISMISSED, info.tag).apply() }
                    .showDialog()
            } catch (e: Exception) {
                Logging.e("HuyUpdate", e.toString())
            }
        }
    }
}
