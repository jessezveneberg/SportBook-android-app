package ua.sportbook.di

import android.content.Context
import androidx.room.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import ua.sportbook.data.db.*
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides @Singleton
    fun provideDatabase(@ApplicationContext ctx: Context): AppDatabase =
        Room.databaseBuilder(ctx, AppDatabase::class.java, "sportbook.db")
            .fallbackToDestructiveMigration()
            .build()

    @Provides fun provideUserDao(db: AppDatabase)    = db.userDao()
    @Provides fun provideClassDao(db: AppDatabase)   = db.classDao()
    @Provides fun provideBookingDao(db: AppDatabase) = db.bookingDao()
    @Provides fun provideOtpDao(db: AppDatabase)     = db.otpDao()
}
