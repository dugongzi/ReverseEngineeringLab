package com.wanfengyyds.muxue.catalog

import android.content.Context

class Training(context: Context) {
    private val prefs = context.getSharedPreferences("challenge_progress", Context.MODE_PRIVATE)

    fun favorite(item: Challenge) = prefs.getBoolean("star:" + item.name, false)
    fun done(item: Challenge) = prefs.getBoolean("done:" + item.name, false)
    fun setFavorite(item: Challenge, value: Boolean) =
        prefs.edit().putBoolean("star:" + item.name, value).apply()
    fun setDone(item: Challenge, value: Boolean) =
        prefs.edit().putBoolean("done:" + item.name, value).apply()

    fun recent(): List<Challenge> = prefs.getString("recent", "").orEmpty()
        .split(',').mapNotNull { id -> Challenge.all.find { it.name == id } }

    fun visit(item: Challenge) {
        val history = (listOf(item) + recent()).distinct().take(6)
        prefs.edit().putString("recent", history.joinToString(",") { it.name }).apply()
    }

    fun achievements(): List<Pair<String, Boolean>> {
        val count = Challenge.all.count(::done)
        val covered = TopicRepository.all.count { it.challenges.any(::done) }
        return listOf(
            "初次完成　·　完成 1 项" to (count > 0),
            "渐入佳境　·　完成一半" to (count * 2 >= Challenge.all.size),
            "全能选手　·　每个专题至少完成一项" to (covered == TopicRepository.all.size),
            "全场通关　·　全部完成" to (count == Challenge.all.size)
        )
    }
}
