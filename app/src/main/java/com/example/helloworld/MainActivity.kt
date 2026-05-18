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
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.helloworld.ui.theme.HelloWorldTheme
import io.branch.referral.Branch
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