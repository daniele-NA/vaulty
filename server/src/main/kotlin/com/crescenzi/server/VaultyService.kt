package com.crescenzi.server

import android.app.Service
import android.content.Intent
import android.util.Log
import com.crescenzi.system.User
import com.crescenzi.system.Vaulty


// Provides methods for the client
class VaultyService : Service() {

    private val aidlBinder: Vaulty.Stub = object : Vaulty.Stub() {
        override fun convertEuroToDollar(n: Float) = n * 1.1444f

        override fun convertDollarToEuro(n: Float) = n / 1.1444f

        override fun authenticate(user: User) : Boolean{
            Log.e("MY-LOG-SERVER","Received authentication")
            return (user.name == "admin" && user.password == "1234")
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int) = START_NOT_STICKY
    override fun onBind(intent: Intent?) = aidlBinder
}