package com.example.cursed

import android.app.Application
import org.conscrypt.Conscrypt
import java.security.Security

class WeatherApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        installModernTlsProvider()
    }

    private fun installModernTlsProvider() {
        if (Security.getProvider(CONSCRYPT_PROVIDER_NAME) == null) {
            Security.insertProviderAt(Conscrypt.newProvider(), 1)
        }
    }

    private companion object {
        const val CONSCRYPT_PROVIDER_NAME = "Conscrypt"
    }
}
