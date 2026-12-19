package com.childhoodsave.app

/**
 * 右侧边缘系统返回手势排除只用于《打雪仗》这一款 Flash 游戏。
 * 其余 Flash 游戏不应用这个为 SnowCraft 特制的避免拖动中断的规避。
 */
internal fun needsSnowCraftRightEdgeExclusion(gameId: String, isFlash: Boolean): Boolean =
    isFlash && gameId == "snowcraft"
