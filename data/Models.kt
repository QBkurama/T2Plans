package com.example.t2app.data

enum class Group(val title: String) {
    T2("Т2"),
    MAXIMUS("Максимус")
}

enum class Metric(val id: Int, val title: String, val group: Group, val isMoney: Boolean = false) {
    // --- Т2 ---
    GI(1, "GI", Group.T2),
    MNP(2, "MNP", Group.T2),
    KOR_SIM(3, "Кор Сим", Group.T2),
    ABONEMENT_GOLD(4, "Абонементы / Золото", Group.T2),
    FTP(5, "ФТП", Group.T2),
    AO_RTK(6, "АО РТК", Group.T2, isMoney = true),
    SHPD(7, "ШПД", Group.T2),
    SUBSCRIPTIONS(8, "Подписки", Group.T2, isMoney = true),

    // --- Максимус ---
    TURNOVER(9, "Товарооборот", Group.MAXIMUS, isMoney = true),
    SMARTPHONES(10, "Смартфоны", Group.MAXIMUS, isMoney = true),
    KD(11, "КД", Group.MAXIMUS, isMoney = true),
    ACCESSORIES(12, "Аксессуары", Group.MAXIMUS, isMoney = true),
    PRIOR_ACC(13, "Приор Аксессуары", Group.MAXIMUS, isMoney = true),
    PERO(14, "Перо", Group.MAXIMUS, isMoney = true),
    VISYAK_ACC(15, "Висяк Аксессуары", Group.MAXIMUS, isMoney = true),
    INSURANCE(16, "Страховки", Group.MAXIMUS, isMoney = true),
    SETTINGS(17, "Настройки", Group.MAXIMUS, isMoney = true),
    BESHTAU_DELIVERY(18, "Бештау Доставка", Group.MAXIMUS, isMoney = true),
    COMBO(19, "Комбо", Group.MAXIMUS),
    FILMS(20, "Пленки", Group.MAXIMUS),
    ADAPTER(21, "Адаптер", Group.MAXIMUS);

    companion object {
        fun byId(id: Int): Metric = entries.first { it.id == id }
    }
}
