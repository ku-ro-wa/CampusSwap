package com.campusswap.app

import android.app.Application
import com.campusswap.app.di.AppContainer

class CampusSwapApp : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        container.itemRepository.startActiveItemsSync()
    }
}
