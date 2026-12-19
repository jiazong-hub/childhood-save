package com.childhoodsave.app

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.Intent
import androidx.core.content.FileProvider
import java.io.File
import java.nio.file.Files
import java.nio.file.StandardCopyOption

/** 分享入口：文字链接与内置的双二维码分享卡；两者都包含 Gitee 和 GitHub 地址。 */
internal object ShareCenter {
    const val GITEE_PAGE = "https://gitee.com/jiazong-hub/childhood-save-mirror"
    const val GITHUB_PAGE = "https://github.com/jiazong-hub/childhood-save"

    fun shareLink(activity: Activity) {
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, tr("分享童年存档"))
            putExtra(
                Intent.EXTRA_TEXT,
                trf(
                    "童年存档 —— 把小时候的快乐分享给你。\n\nGitee（国内下载）：{0}\nGitHub：{1}",
                    GITEE_PAGE, GITHUB_PAGE
                )
            )
        }
        launchChooser(activity, send)
    }

    fun shareQrCard(activity: Activity) {
        val file = runCatching {
            val dir = File(activity.cacheDir, "shares").apply { mkdirs() }
            val target = File(dir, "childhood-save-share-card.png")
            val temp = File.createTempFile("share-card-", ".png", dir)
            try {
                activity.resources.openRawResource(R.raw.share_qr_card).use { input ->
                    temp.outputStream().use { output -> input.copyTo(output) }
                }
                Files.move(temp.toPath(), target.toPath(), StandardCopyOption.REPLACE_EXISTING)
            } finally {
                temp.delete()
            }
            target
        }.getOrElse { error ->
            activity.showThemedDialog(tr("无法分享图片"), friendlyErrorMessage(error))
            return
        }
        val uri = runCatching {
            FileProvider.getUriForFile(activity, "${activity.packageName}.updates", file)
        }.getOrElse { error ->
            activity.showThemedDialog(tr("无法分享图片"), friendlyErrorMessage(error))
            return
        }
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, tr("分享童年存档"))
            clipData = ClipData.newUri(activity.contentResolver, "share-card", uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        launchChooser(activity, send)
    }

    private fun launchChooser(activity: Activity, send: Intent) {
        val chooser = Intent.createChooser(send, tr("分享童年存档"))
        try {
            activity.startActivity(chooser)
        } catch (_: ActivityNotFoundException) {
            activity.showThemedDialog(tr("无法分享"), tr("没有可用的分享应用。"))
        }
    }
}

/** 设置 → 应用信息 → 分享：同时提供链接与二维码图片两种方式。 */
internal fun Activity.showShareDialog() {
    showThemedDialog(
        title = tr("分享童年存档"),
        message = tr("把下载页链接分享给朋友，或发送带 Gitee 和 GitHub 两个二维码的分享图片。"),
        positive = tr("分享链接"),
        neutral = tr("分享二维码图片"),
        negative = tr("取消"),
        onPositive = { ShareCenter.shareLink(this) },
        onNeutral = { ShareCenter.shareQrCard(this) }
    )
}
