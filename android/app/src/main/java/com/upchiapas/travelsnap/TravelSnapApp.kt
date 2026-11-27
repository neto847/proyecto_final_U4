package com.upchiapas.travelsnap

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

// Clase de la app, Hilt la necesita para crear las dependencias
@HiltAndroidApp
class TravelSnapApp : Application()
