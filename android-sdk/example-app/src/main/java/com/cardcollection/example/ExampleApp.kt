package com.cardcollection.example

import android.app.Application
import com.cardcollection.sdk.CardCollectionSDK

class ExampleApp : Application() {

    override fun onCreate() {
        super.onCreate()

        // Initialize the SDK with your backend URL
        CardCollectionSDK.initialize(
            context = this,
            baseUrl = "https://harsh-josepha-omerputerman-0882e868.koyeb.app"
        )
    }
}