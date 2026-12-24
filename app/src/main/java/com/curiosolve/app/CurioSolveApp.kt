package com.curiosolve.app

import android.app.Application
import com.curiosolve.app.data.CurioSolveRepository
import com.curiosolve.app.data.FirestoreCurioSolveRepository
import com.curiosolve.app.data.LocalDemoRepository
import com.curiosolve.app.data.SharedPrefsSnapshotStore
import com.google.firebase.FirebaseApp

class CurioSolveApp : Application() {
    lateinit var repository: CurioSolveRepository
        private set

    override fun onCreate() {
        super.onCreate()
        val firebaseReady = FirebaseApp.getApps(this).isNotEmpty()
        repository = if (firebaseReady) {
            FirestoreCurioSolveRepository()
        } else {
            LocalDemoRepository(store = SharedPrefsSnapshotStore(this), autoSignInDefault = true)
        }
    }
}
