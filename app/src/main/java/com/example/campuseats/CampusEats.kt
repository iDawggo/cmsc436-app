package com.example.campuseats

import android.app.Application
import com.google.android.gms.ads.MobileAds

class CampusEats : Application() {
    override fun onCreate() {
        super.onCreate()
        Model.init(this)
        Model.applyDarkSetting()
        MobileAds.initialize(this)
    }
}