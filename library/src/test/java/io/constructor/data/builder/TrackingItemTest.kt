package io.constructor.data.builder

import io.constructor.data.model.common.TrackingItem
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class TrackingItemTest {

    @Test
    fun trackingItemWithRequiredParamsDefaultsCampaignFieldsToNull() {
        val item = TrackingItem("123", null)
        assertEquals("123", item.itemId)
        assertNull(item.variationId)
        assertNull(item.slCampaignId)
        assertNull(item.slCampaignOwner)
        assertNull(item.itemName)
    }

    @Test
    fun trackingItemWithAllParams() {
        val item = TrackingItem("123", "RED", "cmp123", "ownerA", "Item One")
        assertEquals("123", item.itemId)
        assertEquals("RED", item.variationId)
        assertEquals("cmp123", item.slCampaignId)
        assertEquals("ownerA", item.slCampaignOwner)
        assertEquals("Item One", item.itemName)
    }

    @Test
    fun trackingItemWithoutBlankCampaignFieldsNullsEmptyAndBlankValues() {
        assertEquals(TrackingItem("123", "RED", null, null, "Item One"), TrackingItem("123", "RED", "", "", "Item One").withoutBlankCampaignFields())
        assertEquals(TrackingItem("123", "RED", null, null, "Item One"), TrackingItem("123", "RED", " ", "  ", "Item One").withoutBlankCampaignFields())
    }

    @Test
    fun trackingItemWithoutBlankCampaignFieldsKeepsRealValues() {
        val item = TrackingItem("123", "RED", "cmp123", "ownerA", "Item One")
        assertEquals(item, item.withoutBlankCampaignFields())
    }
}
