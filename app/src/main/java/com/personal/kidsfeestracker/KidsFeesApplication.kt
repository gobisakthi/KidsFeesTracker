package com.personal.kidsfeestracker

import android.app.Application
import androidx.room.Room
import com.personal.kidsfeestracker.data.local.KidsFeesDatabase
import com.personal.kidsfeestracker.di.AppContainer
import com.personal.kidsfeestracker.di.KidsFeesViewModelFactory

class KidsFeesApplication : Application() {

    lateinit var container: AppContainer
        private set

    lateinit var viewModelFactory: KidsFeesViewModelFactory
        private set

    override fun onCreate() {
        super.onCreate()
        val database = Room.databaseBuilder(
            applicationContext,
            KidsFeesDatabase::class.java,
            KidsFeesDatabase.DATABASE_NAME,
        )
            .addMigrations(*com.personal.kidsfeestracker.data.local.Migrations.ALL)
            .build()
        container = AppContainer(database, applicationContext)
        viewModelFactory = KidsFeesViewModelFactory(container)
    }
}