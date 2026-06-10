package com.example.helloworld

import android.app.Application
import io.branch.referral.Branch
import io.branch.referral.BranchLogger

class HelloWorldApplication : Application() {
    override fun onCreate() {
        super.onCreate()

        // Set custom API URL BEFORE initializing Branch
        // This routes all Branch API calls through your custom gateway
        Branch.setAPIUrl("https://mercury-v2.tongitshub.com/apigw")

        // Enable Branch logging for debugging (remove in production)
        Branch.enableLogging(BranchLogger.BranchLogLevel.VERBOSE)

        // Initialize Branch automatically
        Branch.getAutoInstance(this)
    }
}