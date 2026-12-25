package com.tasyatrips.app.data

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "bookings")
data class BookingEntity(
    @PrimaryKey val id: String,
    val tripId: String,
    val tripTitle: String,
    val tripDates: String,
    val customerName: String,
    val phone: String,
    val seats: Int,
    val paymentMode: String, // "full" | "deposit"
    val totalPaid: Int,
    val balanceDue: Int,
    val utr: String,
    val status: String = "Pending", // "Pending" | "Confirmed"
    val boarded: Boolean = false,
    val docGovId: Boolean = false,
    val docPassport: Boolean = false,
    val docWaiver: Boolean = false,
    val mealPref: String = "Veg",
    val seatPref: String = "Window",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "wishlist")
data class WishlistEntity(
    @PrimaryKey val tripId: String,
    val savedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "coupons")
data class CouponEntity(
    @PrimaryKey val code: String,
    val discount: Int,
    val minSeats: Int,
    val scope: String, // "all" | "india" | "international"
    val expiry: String,
    val usedCount: Int = 0
)

@Entity(tableName = "traveler_profile")
data class TravelerProfileEntity(
    @PrimaryKey val id: Int = 1,
    val name: String,
    val phone: String,
    val mealPref: String,
    val seatPref: String
)

@Dao
interface TasyaDao {
    @Query("SELECT * FROM bookings ORDER BY createdAt DESC")
    fun observeBookings(): Flow<List<BookingEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBooking(booking: BookingEntity)

    @Query("SELECT * FROM wishlist")
    fun observeWishlist(): Flow<List<WishlistEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addWishlist(item: WishlistEntity)

    @Query("DELETE FROM wishlist WHERE tripId = :tripId")
    suspend fun removeWishlist(tripId: String)

    @Query("SELECT * FROM coupons ORDER BY code ASC")
    fun observeCoupons(): Flow<List<CouponEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCoupon(coupon: CouponEntity)

    @Query("DELETE FROM coupons WHERE code = :code")
    suspend fun deleteCoupon(code: String)

    @Query("SELECT * FROM traveler_profile WHERE id = 1")
    fun observeProfile(): Flow<TravelerProfileEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveProfile(profile: TravelerProfileEntity)
}

@Database(
    entities = [BookingEntity::class, WishlistEntity::class, CouponEntity::class, TravelerProfileEntity::class],
    version = 1,
    exportSchema = false
)
abstract class TasyaDatabase : RoomDatabase() {
    abstract fun dao(): TasyaDao

    companion object {
        @Volatile private var INSTANCE: TasyaDatabase? = null

        fun get(context: Context): TasyaDatabase = INSTANCE ?: synchronized(this) {
            INSTANCE ?: Room.databaseBuilder(
                context.applicationContext,
                TasyaDatabase::class.java,
                "tasya_trips_offline.db"
            ).build().also { INSTANCE = it }
        }
    }
}
