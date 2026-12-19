package com.childhoodsave.app

import org.json.JSONException
import org.junit.Assert.assertEquals
import org.junit.Test
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.util.concurrent.CancellationException

class ErrorTextTest {

    @Test
    fun technicalNetworkAndJsonErrorsBecomeReadableChinese() {
        assertEquals(
            "网络连接超时，请检查网络后重试",
            friendlyErrorMessage(SocketTimeoutException("Read timed out"))
        )
        assertEquals(
            "无法连接服务器，请检查网络后重试",
            friendlyErrorMessage(UnknownHostException("cdn.example.invalid"))
        )
        assertEquals(
            "内容格式无效，可能已损坏",
            friendlyErrorMessage(JSONException("End of input at character 27 of {\"schema\":1"))
        )
        assertEquals("已取消", friendlyErrorMessage(CancellationException("已取消下载")))
    }

    @Test
    fun businessMessagesAreKeptAndEmptyMessagesUseFallback() {
        assertEquals(
            "下载文件 SHA-256 校验失败",
            friendlyErrorMessage(IllegalArgumentException("下载文件 SHA-256 校验失败"))
        )
        assertEquals("请稍后重试", friendlyErrorMessage(RuntimeException()))
        assertEquals("请稍后重试", friendlyErrorMessage(RuntimeException("   ")))
    }
}
