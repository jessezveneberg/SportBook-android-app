package ua.sportbook.data.db

import androidx.room.*
import kotlinx.coroutines.flow.Flow
import ua.sportbook.data.model.*

// ─── UserDao ─────────────────────────────────────────────────────────────────
@Dao
interface UserDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(user: User): Long

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun findByEmail(email: String): User?

    @Query("UPDATE users SET failedAttempts = :attempts, lockedUntil = :until WHERE id = :id")
    suspend fun updateLock(id: Long, attempts: Int, until: Long)

    @Query("UPDATE users SET failedAttempts = 0, lockedUntil = 0 WHERE id = :id")
    suspend fun resetLock(id: Long)

    @Update
    suspend fun update(user: User)
}

// ─── SportClassDao ────────────────────────────────────────────────────────────
@Dao
interface SportClassDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(classes: List<SportClass>)

    @Query("SELECT * FROM classes ORDER BY dayOfWeek, timeStart")
    fun getAll(): Flow<List<SportClass>>

    @Query("SELECT * FROM classes WHERE dayOfWeek = :day ORDER BY timeStart")
    fun getByDay(day: DayOfWeek): Flow<List<SportClass>>

    @Query("SELECT * FROM classes WHERE category = :cat ORDER BY dayOfWeek, timeStart")
    fun getByCategory(cat: Category): Flow<List<SportClass>>

    @Query("SELECT * FROM classes ORDER BY enrolled DESC LIMIT :limit")
    fun getPopular(limit: Int = 5): Flow<List<SportClass>>

    @Query("UPDATE classes SET enrolled = enrolled + 1 WHERE id = :id AND enrolled < capacity")
    suspend fun incrementEnrolled(id: Long)

    @Query("UPDATE classes SET enrolled = MAX(0, enrolled - 1) WHERE id = :id")
    suspend fun decrementEnrolled(id: Long)
}

// ─── BookingDao ───────────────────────────────────────────────────────────────
@Dao
interface BookingDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(booking: Booking): Long

    @Query("SELECT * FROM bookings WHERE userId = :uid ORDER BY createdAt DESC")
    fun getForUser(uid: Long): Flow<List<Booking>>

    @Query("SELECT * FROM bookings WHERE userId = :uid AND classId = :cid AND status = 'ACTIVE' LIMIT 1")
    suspend fun findActive(uid: Long, cid: Long): Booking?

    @Query("UPDATE bookings SET status = 'CANCELLED' WHERE id = :id")
    suspend fun cancel(id: Long)
}

// ─── OtpDao ───────────────────────────────────────────────────────────────────
@Dao
interface OtpDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(token: OtpToken)

    @Query("SELECT * FROM otp_tokens WHERE email = :email LIMIT 1")
    suspend fun find(email: String): OtpToken?

    @Query("DELETE FROM otp_tokens WHERE email = :email")
    suspend fun delete(email: String)
}
