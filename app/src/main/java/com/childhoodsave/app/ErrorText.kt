package com.childhoodsave.app

import org.json.JSONException
import java.io.FileNotFoundException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.util.concurrent.CancellationException
import java.util.zip.ZipException
import javax.net.ssl.SSLException

/**
 * 把底层异常翻译成用户能读懂的一句话，避免 Dialog 里出现
 * "End of input at character 27 of …" 或 "Read timed out" 这类技术文本。
 * 带中文说明的业务异常（如包校验、下载校验）保留原文。
 */
fun friendlyErrorMessage(error: Throwable): String = when (error) {
    is CancellationException -> tr("已取消")
    is SocketTimeoutException -> tr("网络连接超时，请检查网络后重试")
    is UnknownHostException, is ConnectException -> tr("无法连接服务器，请检查网络后重试")
    is SSLException -> tr("安全连接失败，请稍后重试")
    is JSONException -> tr("内容格式无效，可能已损坏")
    is ZipException -> tr("文件不是有效的数据包")
    is FileNotFoundException -> tr("找不到所选文件或无法读取")
    else -> error.message?.trim()?.takeIf { it.isNotEmpty() } ?: tr("请稍后重试")
}
