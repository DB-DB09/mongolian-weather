package org.mnweather.data

/** What home shows under the picture, in the order it starts out with. */
enum class HomeCard {
    HOURLY, DAILY, MAP, AIR, UV, WIND, HUMIDITY, SUN, PRESSURE, VISIBILITY;

    /** Cards of one kind that follow each other share their space: tiles pair up, for example. */
    private val kind: Int
        get() = when (this) {
            HOURLY, DAILY -> 0
            MAP -> 1
            else -> 2
        }

    companion object {
        /** [cards] in order, with neighbours of one kind together. */
        fun blocks(cards: List<HomeCard>): List<List<HomeCard>> {
            val blocks = mutableListOf<MutableList<HomeCard>>()
            for (card in cards) {
                val last = blocks.lastOrNull()
                if (last != null && last.first().kind == card.kind) last += card else blocks += mutableListOf(card)
            }
            return blocks
        }

        /**
         * The order saved as names. Names no longer known are dropped, and cards added since it was
         * saved go after the card they follow to begin with, so an update never hides a new card.
         */
        fun orderFrom(names: List<String>): List<HomeCard> {
            val order = names.mapNotNull { name -> entries.firstOrNull { it.name == name } }.distinct().toMutableList()
            for (card in entries) {
                if (card in order) continue
                val before = entries.getOrNull(card.ordinal - 1)
                order.add(order.indexOf(before) + 1, card)
            }
            return order
        }
    }
}

/** The cards home shows, in the chosen order. */
fun AppSettings.shownCards(): List<HomeCard> = homeOrder.filter { it !in hiddenCards }

fun AppSettings.withCardMoved(from: Int, to: Int): AppSettings {
    if (from !in homeOrder.indices || to !in homeOrder.indices) return this
    return copy(homeOrder = homeOrder.toMutableList().apply { add(to, removeAt(from)) })
}

fun AppSettings.withCardShown(card: HomeCard, shown: Boolean): AppSettings =
    copy(hiddenCards = if (shown) hiddenCards - card else hiddenCards + card)
