package ua.sportbook.data.repository

import kotlinx.coroutines.flow.Flow
import ua.sportbook.data.db.*
import ua.sportbook.data.model.*
import ua.sportbook.util.Security
import javax.inject.Inject
import javax.inject.Singleton

// ─── AuthRepository ───────────────────────────────────────────────────────────
@Singleton
class AuthRepository @Inject constructor(
    private val userDao: UserDao,
    private val otpDao:  OtpDao
) {
    sealed class AuthResult {
        data class Success(val user: User) : AuthResult()
        object WrongPassword : AuthResult()
        object UserNotFound  : AuthResult()
        data class Locked(val until: Long) : AuthResult()
        object OtpRequired   : AuthResult()
    }

    suspend fun register(
        email: String,
        password: String,
        name: String,
        phone: String
    ): Result<User> = runCatching {
        if (userDao.findByEmail(email) != null)
            throw IllegalStateException("Користувач з таким email вже існує")
        val salt = Security.generateSalt()
        val hash = Security.hashPassword(password, salt)
        val user = User(email = email, passwordHash = hash, salt = salt, name = name, phone = phone)
        val id   = userDao.insert(user)
        user.copy(id = id)
    }

    suspend fun login(email: String, password: String): AuthResult {
        val user = userDao.findByEmail(email) ?: return AuthResult.UserNotFound

        if (Security.isLocked(user.lockedUntil))
            return AuthResult.Locked(user.lockedUntil)

        val expected = Security.hashPassword(password, user.salt)
        return if (Security.constantTimeEquals(expected, user.passwordHash)) {
            userDao.resetLock(user.id)
            AuthResult.OtpRequired   // next step: send OTP
        } else {
            val newAttempts = user.failedAttempts + 1
            val lockUntil   = if (Security.shouldLock(user.failedAttempts)) Security.lockUntil() else 0L
            userDao.updateLock(user.id, newAttempts, lockUntil)
            AuthResult.WrongPassword
        }
    }

    suspend fun generateAndStoreOtp(email: String): String {
        val code  = Security.generateOtp()
        val token = OtpToken(
            email     = email,
            code      = code,
            expiresAt = System.currentTimeMillis() + 30_000L
        )
        otpDao.upsert(token)
        return code
    }

    suspend fun verifyOtp(email: String, inputCode: String): Boolean {
        val stored = otpDao.find(email) ?: return false
        val valid  = Security.isOtpValid(inputCode, stored.code, stored.expiresAt)
        if (valid) otpDao.delete(email)
        return valid
    }

    suspend fun findByEmail(email: String) = userDao.findByEmail(email)
}

// ─── ClassRepository ──────────────────────────────────────────────────────────
@Singleton
class ClassRepository @Inject constructor(
    private val classDao: SportClassDao
) {
    fun getAll()                       = classDao.getAll()
    fun getByDay(day: DayOfWeek)       = classDao.getByDay(day)
    fun getByCategory(cat: Category)   = classDao.getByCategory(cat)
    fun getPopular()                   = classDao.getPopular()
    suspend fun seed(classes: List<SportClass>) = classDao.insertAll(classes)
}

// ─── BookingRepository ────────────────────────────────────────────────────────
@Singleton
class BookingRepository @Inject constructor(
    private val bookingDao: BookingDao,
    private val classDao:   SportClassDao
) {
    fun getBookingsForUser(uid: Long): Flow<List<Booking>> =
        bookingDao.getForUser(uid)

    suspend fun book(uid: Long, classId: Long): Result<Booking> = runCatching {
        if (bookingDao.findActive(uid, classId) != null)
            throw IllegalStateException("Ви вже записані на це заняття")
        val booking = Booking(userId = uid, classId = classId)
        val id      = bookingDao.insert(booking)
        classDao.incrementEnrolled(classId)
        booking.copy(id = id)
    }

    suspend fun cancel(booking: Booking) {
        bookingDao.cancel(booking.id)
        classDao.decrementEnrolled(booking.classId)
    }
}
