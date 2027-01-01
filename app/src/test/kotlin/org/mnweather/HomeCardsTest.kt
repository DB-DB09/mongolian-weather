package org.mnweather

import org.junit.Assert.assertEquals
import org.junit.Test
import org.mnweather.data.AppSettings
import org.mnweather.data.HomeCard
import org.mnweather.data.HomeCard.AIR
import org.mnweather.data.HomeCard.DAILY
import org.mnweather.data.HomeCard.HOURLY
import org.mnweather.data.HomeCard.MAP
import org.mnweather.data.HomeCard.UV
import org.mnweather.data.HomeCard.WIND
import org.mnweather.data.shownCards
import org.mnweather.data.withCardMoved
import org.mnweather.data.withCardShown

class HomeCardsTest {
    @Test fun nothingSavedIsTheUsualOrder() {
        assertEquals(HomeCard.entries, HomeCard.orderFrom(listOf("")))
        assertEquals(HomeCard.entries, AppSettings().shownCards())
    }

    @Test fun aSavedOrderKeepsNewCardsAndDropsUnknownOnes() {
        val order = HomeCard.orderFrom(listOf("WIND", "POLLEN", "MAP", "HOURLY", "WIND"))
        assertEquals(HomeCard.entries.toSet(), order.toSet())
        assertEquals(HomeCard.entries.size, order.size)
        assertEquals(listOf(WIND, MAP, HOURLY), order.filter { it in listOf(WIND, MAP, HOURLY) })
        // Each card that wasn't saved follows the one it usually follows.
        assertEquals(order.indexOf(HOURLY) + 1, order.indexOf(DAILY))
        assertEquals(order.indexOf(MAP) + 1, order.indexOf(AIR))
    }

    @Test fun neighboursOfAKindShareABlock() {
        assertEquals(
            listOf(listOf(AIR), listOf(MAP), listOf(UV, WIND), listOf(DAILY, HOURLY)),
            HomeCard.blocks(listOf(AIR, MAP, UV, WIND, DAILY, HOURLY)),
        )
        assertEquals(emptyList<List<HomeCard>>(), HomeCard.blocks(emptyList()))
    }

    @Test fun hidingKeepsACardsPlace() {
        val hidden = AppSettings().withCardShown(MAP, false)
        assertEquals(HomeCard.entries - MAP, hidden.shownCards())
        assertEquals(HomeCard.entries, hidden.withCardShown(MAP, true).shownCards())
        assertEquals(MAP, hidden.withCardMoved(2, 0).homeOrder.first())
        assertEquals(hidden, hidden.withCardMoved(0, 99))
    }
}
