package ua.sportbook.data.db

import androidx.room.*
import ua.sportbook.data.model.*

class Converters {
    @TypeConverter fun fromCategory(v: Category) = v.name
    @TypeConverter fun toCategory(v: String)    = Category.valueOf(v)
    @TypeConverter fun fromDay(v: DayOfWeek)    = v.name
    @TypeConverter fun toDay(v: String)         = DayOfWeek.valueOf(v)
    @TypeConverter fun fromStatus(v: BookingStatus) = v.name
    @TypeConverter fun toStatus(v: String)      = BookingStatus.valueOf(v)
}

@Database(
    entities  = [User::class, SportClass::class, Booking::class, OtpToken::class],
    version   = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao():      UserDao
    abstract fun classDao():     SportClassDao
    abstract fun bookingDao():   BookingDao
    abstract fun otpDao():       OtpDao
}
