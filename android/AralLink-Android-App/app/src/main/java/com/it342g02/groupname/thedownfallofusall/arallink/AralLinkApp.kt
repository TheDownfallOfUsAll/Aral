package com.it342g02.groupname.thedownfallofusall.arallink

import android.app.Application
import com.it342g02.groupname.thedownfallofusall.arallink.data.ApiClient
import com.it342g02.groupname.thedownfallofusall.arallink.data.PersistentCookieJar
import com.it342g02.groupname.thedownfallofusall.arallink.data.SettingsStore

class AralLinkApp : Application() {
    lateinit var api: ApiClient
        private set

    override fun onCreate() {
        super.onCreate()
        api = ApiClient(SettingsStore(this), PersistentCookieJar(this))
    }
}
