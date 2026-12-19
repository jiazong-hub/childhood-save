package com.childhoodsave.app

/**
 * 本次进程（冷启动）的更新状态。
 *
 * 放在进程级对象里而不是 Activity 字段里：换主题等导致 Activity 重建时，
 * 已检查到的更新提醒仍然保留；进程被杀后的下一次冷启动才重新检查。
 */
internal object UpdateState {
    /** 是否已安排过本次进程的冷启动检查（只检查一次，失败不重试）。 */
    var coldStartChecked: Boolean = false

    /** 有新版本时记录（仅内存，不自动下载）。 */
    var launcherUpdate: UpdateClient.Release? = null

    /** 已安装游戏有可用数据包更新的在线条目（id → 在线条目）。 */
    val gameUpdates: LinkedHashMap<String, GameInfo> = LinkedHashMap()
}
