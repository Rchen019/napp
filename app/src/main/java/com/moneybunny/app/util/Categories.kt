package com.moneybunny.app.util

object Categories {

    data class Cat(val id: String, val label: String, val colorHex: String)

    val EXPENSE = listOf(
        Cat("transport", "🚌 交通",  "#7EC8E3"),
        Cat("breakfast", "🌅 早餐",  "#FFCE73"),
        Cat("lunch",     "☀️ 午餐",  "#FFB347"),
        Cat("dinner",    "🌙 晚餐",  "#C9AAFF"),
        Cat("daily",     "🛒 日用",  "#7EC8A4"),
        Cat("fun",       "🎮 娱乐",  "#FF8FA3"),
        Cat("shopping",  "👗 购物",  "#F4A0C0"),
        Cat("medical",   "💊 医疗",  "#A8E6CF"),
    )

    val INCOME = listOf(
        Cat("gift",      "🎁 礼物",      "#FF8FA3"),
        Cat("family",    "👨‍👩‍👧 家人",  "#7EC8A4"),
        Cat("allowance", "💰 零花",      "#FFCE73"),
        Cat("salary",    "💼 工资",      "#7EC8E3"),
        Cat("bonus",     "🎉 奖金",      "#C9AAFF"),
    )
}
