package com.wanfengyyds.muxue.cinema

import com.wanfengyyds.muxue.R

enum class Film(val title: String, val genre: String, val description: String, val exclusive: Boolean,
               val cover: Int, val wide: Int, val clip: Int) {
    TRAIN("夜行列车", "都市 · 霓虹", "末班车驶过雨幕，城市还醒着。", false,
        R.drawable.film_cover_0, R.drawable.film_wide_0, R.raw.film_0),
    TIDE("潮汐来信", "海岸 · 治愈", "灯塔每转一圈，就寄出一封信。", true,
        R.drawable.film_cover_1, R.drawable.film_wide_1, R.raw.film_1),
    FIELD("风起荒原", "旅行 · 日落", "向着落日，和候鸟同行。", false,
        R.drawable.film_cover_2, R.drawable.film_wide_2, R.raw.film_2),
    STARS("星落之后", "奇幻 · 星空", "在流星熄灭之前，记住这一刻。", true,
        R.drawable.film_cover_3, R.drawable.film_wide_3, R.raw.film_3);

    fun canWatch(member: Boolean?) = !exclusive || member == true
}
