package com.tasyatrips.app

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.tasyatrips.app.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class TasyaViewModel(app: Application) : AndroidViewModel(app) {
    private val dao = TasyaDatabase.get(app).dao()

    val bookings: StateFlow<List<BookingEntity>> =
        dao.observeBookings().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val wishlistIds: StateFlow<Set<String>> =
        dao.observeWishlist().map { list -> list.map { it.tripId }.toSet() }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val coupons: StateFlow<List<CouponEntity>> =
        dao.observeCoupons().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val profile: StateFlow<TravelerProfileEntity?> =
        dao.observeProfile().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    init {
        viewModelScope.launch {
            if (dao.observeCoupons().first().isEmpty()) {
                dao.upsertCoupon(CouponEntity("TASYA250", 250, 1, "all", "2027-12-31"))
                dao.upsertCoupon(CouponEntity("WEEKEND300", 300, 2, "india", "2027-06-30"))
                dao.upsertCoupon(CouponEntity("INTL1000", 1000, 1, "international", "2027-12-31"))
            }
        }
    }

    fun toggleWishlist(tripId: String) = viewModelScope.launch {
        if (wishlistIds.value.contains(tripId)) dao.removeWishlist(tripId)
        else dao.addWishlist(WishlistEntity(tripId))
    }

    fun createBooking(booking: BookingEntity) = viewModelScope.launch {
        dao.upsertBooking(booking)
    }

    fun updateBooking(booking: BookingEntity) = viewModelScope.launch {
        dao.upsertBooking(booking)
    }

    fun saveProfile(name: String, phone: String, meal: String, seat: String) = viewModelScope.launch {
        dao.saveProfile(TravelerProfileEntity(1, name, phone, meal, seat))
    }

    fun addCoupon(code: String, discount: Int, minSeats: Int, scope: String) = viewModelScope.launch {
        dao.upsertCoupon(CouponEntity(code.trim().uppercase(), discount, minSeats, scope, "2027-12-31"))
    }

    fun deleteCoupon(code: String) = viewModelScope.launch {
        dao.deleteCoupon(code)
    }

    fun squadDiscountPerSeat(seats: Int): Int = when {
        seats >= 6 -> 500
        seats >= 3 -> 300
        else -> 0
    }

    fun evaluateCoupon(code: String, trip: TripItem, seats: Int): Pair<Int, String> {
        val c = code.trim().uppercase()
        if (c.isBlank()) return 0 to ""
        val match = coupons.value.firstOrNull { it.code.equals(c, ignoreCase = true) }
            ?: return 0 to "Invalid code. Try TASYA250, WEEKEND300, or INTL1000."
        if (seats < match.minSeats) return 0 to "Requires at least ${match.minSeats} seat(s)."
        if (match.scope == "india" && trip.isInternational) return 0 to "Valid only on India trips."
        if (match.scope == "international" && !trip.isInternational) return 0 to "Valid only on International trips."
        return match.discount to "Applied ${match.code} (−₹${match.discount})"
    }
}
