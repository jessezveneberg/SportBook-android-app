package ua.sportbook.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

// ─── User ────────────────────────────────────────────────────────────────────
@Entity(tableName = "users")
data class User(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val email: String,
    val passwordHash: String,   // PBKDF2-SHA256
    val salt: String,
    val name: String,
    val phone: String = "",
    val failedAttempts: Int = 0,
    val lockedUntil: Long = 0L  // epoch millis; 0 = not locked
)

// ─── Session (stored in EncryptedSharedPreferences) ──────────────────────────
data class SessionToken(
    val token: String,
    val userId: Long,
    val expiresAt: Long
)

// ─── Sport class ─────────────────────────────────────────────────────────────
enum class Category { SWIMMING, YOGA, BOXING, FITNESS, PILATES, CROSSFIT, OTHER }
enum class DayOfWeek { MON, TUE, WED, THU, FRI, SAT, SUN }

@Entity(tableName = "classes")
data class SportClass(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String,
    val category: Category,
    val trainer: String,
    val dayOfWeek: DayOfWeek,
    val timeStart: String,      // "HH:mm"
    val durationMin: Int,
    val capacity: Int,
    val enrolled: Int = 0,
    val imageRes: Int = 0
)

// ─── Booking ─────────────────────────────────────────────────────────────────
enum class BookingStatus { ACTIVE, CANCELLED }

@Entity(tableName = "bookings")
data class Booking(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val classId: Long,
    val createdAt: Long = System.currentTimeMillis(),
    val status: BookingStatus = BookingStatus.ACTIVE
)

// ─── OTP token ───────────────────────────────────────────────────────────────
@Entity(tableName = "otp_tokens")
data class OtpToken(
    @PrimaryKey val email: String,
    val code: String,
    val expiresAt: Long         // epoch millis; valid 30 s
)
