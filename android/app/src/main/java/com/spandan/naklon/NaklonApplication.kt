package com.spandan.naklon

import android.app.Application
import com.spandan.naklon.data.auth.AuthRepository
import com.spandan.naklon.data.local.AppPreferences
import com.spandan.naklon.data.local.AttachmentStore
import com.spandan.naklon.data.local.NaklonDatabase
import com.spandan.naklon.data.sync.GoogleDriveSyncManager
import com.spandan.naklon.data.updater.GitHubUpdater

class AppContainer(app: Application) {
    val database = NaklonDatabase.getInstance(app)
    val preferences = AppPreferences(app)
    val attachmentStore = AttachmentStore(app)
    val authRepository = AuthRepository(app, preferences)
    val driveSyncManager = GoogleDriveSyncManager(database.noteDao(), attachmentStore, preferences)
    val updater = GitHubUpdater(app)
}

class NaklonApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
