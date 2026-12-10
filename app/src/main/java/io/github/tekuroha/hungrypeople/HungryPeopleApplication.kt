package io.github.tekuroha.hungrypeople

import android.app.Application
import io.github.tekuroha.hungrypeople.di.AppContainer

class HungryPeopleApplication : Application() {
    val container: AppContainer by lazy { AppContainer() }
}
