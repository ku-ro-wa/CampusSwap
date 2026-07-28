package com.campusswap.app.data.model

enum class SwapOfferStatus {
    PENDING,
    ACCEPTED,
    DECLINED;

    companion object {
        fun fromString(value: String): SwapOfferStatus =
            entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: PENDING
    }
}

data class SwapOffer(
    val id: String = "",
    val offererId: String = "",
    val offererName: String = "",
    val offeredItemId: String = "",
    val offeredItemTitle: String = "",
    val cashAmount: Double? = null,
    val status: SwapOfferStatus = SwapOfferStatus.PENDING,
    val timestamp: Long = 0L
)
