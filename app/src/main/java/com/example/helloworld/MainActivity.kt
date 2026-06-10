package com.example.helloworld

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.helloworld.ui.theme.HelloWorldTheme
import io.branch.referral.Branch
import io.branch.referral.util.BranchEvent
import io.branch.referral.util.BRANCH_STANDARD_EVENT
import io.branch.referral.util.CurrencyType
import org.json.JSONObject

class MainActivity : ComponentActivity() {

    // 1. We create a Compose state variable to hold the link data.
    // It starts with a default message.
    private val branchDataState = mutableStateOf("Waiting for link...")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HelloWorldTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    // 2. We use a Column to stack your Greeting and the Branch data vertically
                    Column(modifier = Modifier.padding(innerPadding).padding(16.dp)) {
                        Greeting(name = "Android")

                        Spacer(modifier = Modifier.height(24.dp)) // Adds some visual space

                        Text(text = "Deep Link Payload:", modifier = Modifier.padding(bottom = 8.dp))

                        // 3. This Text widget reads the state. Whenever branchDataState changes, this updates!
                        Text(text = branchDataState.value)

                        Spacer(modifier = Modifier.height(24.dp))

                        // Branch Event Buttons
                        Text(text = "Trigger Branch Events:", modifier = Modifier.padding(bottom = 8.dp))

                        Button(onClick = { trackSimpleEvent() }) {
                            Text("Track Simple Event")
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Button(onClick = { trackPurchaseEvent() }) {
                            Text("Track Purchase Event")
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Button(onClick = { trackAddToCartEvent() }) {
                            Text("Track Add to Cart")
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Button(onClick = { trackCustomEvent() }) {
                            Text("Track Custom Event")
                        }
                    }
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        Branch.sessionBuilder(this).withCallback { branchUniversalObject, linkProperties, error ->
            if (error != null) {
                Log.e("BranchSDK_Tester", "branch init failed. Caused by -" + error.message)
                branchDataState.value = "Error: ${error.message}"
            } else {
                Log.i("BranchSDK_Tester", "branch init complete!")

                var displayString = ""
                if (branchUniversalObject != null) {
                    displayString += "Title: ${branchUniversalObject.title}\n"
                }
                if (linkProperties != null) {
                    displayString += "Channel: ${linkProperties.channel}\n"
                    displayString += "Params: ${linkProperties.controlParams}\n"
                }

                // 4. Update the state with the cold-start data
                if (displayString.isNotBlank()) {
                    branchDataState.value = displayString
                } else {
                    branchDataState.value = "App opened normally (No deep link data)"
                }
            }
        }.withData(this.intent.data).init()
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        this.intent = intent

        if (intent != null) {
            intent.putExtra("branch_force_new_session", true)
        }

        Branch.sessionBuilder(this).withCallback { referringParams: JSONObject?, error ->
            if (error != null) {
                Log.e("BranchSDK_Tester", error.message)
                branchDataState.value = "Error: ${error.message}"
            } else if (referringParams != null) {
                Log.i("BranchSDK_Tester", referringParams.toString())

                // 5. Update the state when a link is clicked while the app is in the background.
                // We use .toString(4) to format the JSON nicely with indents so it's easy to read on screen!
                branchDataState.value = referringParams.toString(4)
            }
        }.reInit()
    }

    // ========== BRANCH EVENT TRACKING FUNCTIONS ==========

    /**
     * Example 1: Simple Event with no parameters
     * Use case: Track basic actions like "Screen Viewed", "Button Clicked"
     */
    private fun trackSimpleEvent() {
        BranchEvent(BRANCH_STANDARD_EVENT.VIEW_ITEM)
            .logEvent(this)

        Log.i("BranchSDK_Event", "Simple event logged: VIEW_ITEM")
    }

    /**
     * Example 2: Purchase Event with full commerce data
     * Use case: Track completed purchases for revenue analytics
     */
    private fun trackPurchaseEvent() {
        BranchEvent(BRANCH_STANDARD_EVENT.PURCHASE)
            .setTransactionID("TXN-12345")
            .setCurrency(CurrencyType.USD)
            .setRevenue(99.99)
            .setShipping(5.0)
            .setTax(8.5)
            .setCoupon("SUMMER2026")
            .addCustomDataProperty("payment_method", "credit_card")
            .addCustomDataProperty("order_notes", "Gift wrap requested")
            .logEvent(this)

        Log.i("BranchSDK_Event", "Purchase event logged: $99.99")
    }

    /**
     * Example 3: Add to Cart Event
     * Use case: Track when users add items to cart (conversion funnel)
     */
    private fun trackAddToCartEvent() {
        BranchEvent(BRANCH_STANDARD_EVENT.ADD_TO_CART)
            .addCustomDataProperty("product_name", "Wireless Headphones")
            .addCustomDataProperty("sku", "SKU-HEADPHONE-001")
            .addCustomDataProperty("price", "149.99")
            .addCustomDataProperty("quantity", "1")
            .addCustomDataProperty("category", "electronics")
            .logEvent(this)

        Log.i("BranchSDK_Event", "Add to Cart event logged")
    }

    /**
     * Example 4: Custom Event with custom name
     * Use case: Track app-specific actions not covered by standard events
     */
    private fun trackCustomEvent() {
        BranchEvent("LEVEL_COMPLETE_Sunny")  // Custom event name
            .setDescription("User completed level 5")
            .addCustomDataProperty("level_number", "5")
            .addCustomDataProperty("score", "9500")
            .addCustomDataProperty("time_taken_seconds", "120")
            .addCustomDataProperty("difficulty", "hard")
            .logEvent(this)

        Log.i("BranchSDK_Event", "Custom event logged: LEVEL_COMPLETE_Sunny")
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    HelloWorldTheme {
        Greeting("Android")
    }
}