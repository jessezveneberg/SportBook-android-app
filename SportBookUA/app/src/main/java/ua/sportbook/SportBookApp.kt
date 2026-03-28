package ua.sportbook

import android.app.Application
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import ua.sportbook.data.repository.ClassRepository
import ua.sportbook.util.SeedData
import javax.inject.Inject

@HiltAndroidApp
class SportBookApp : Application() {

    @Inject lateinit var classRepository: ClassRepository

    override fun onCreate() {
        super.onCreate()
        // Seed demo classes on first launch
        CoroutineScope(Dispatchers.IO).launch {
            runCatching { classRepository.seed(SeedData.classes) }
        }
    }
}
