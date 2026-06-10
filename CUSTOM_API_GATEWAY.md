# 🌐 Custom API Gateway Configuration

## What Was Changed

Your app now routes all Branch SDK API calls through your custom gateway at:
```
https://mercury-v2.tongitshub.com/apigw
```

---

## 📊 Request Flow

### **Before (Default)**
```
Your Android App
    ↓
Branch SDK
    ↓
https://api2.branch.io (Branch's servers)
    ↓
Response back to app
```

### **After (Custom Gateway)**
```
Your Android App
    ↓
Branch SDK
    ↓
https://mercury-v2.tongitshub.com/apigw (Your gateway)
    ↓
[Gateway processes/logs request]
    ↓
https://api2.branch.io (Branch's servers)
    ↓
[Gateway processes/logs response]
    ↓
Response back to app
```

---

## 🔧 Implementation Details

### **File: `HelloWorldApplication.kt`**

```kotlin
class HelloWorldApplication : Application() {
    override fun onCreate() {
        super.onCreate()

        // CRITICAL: Set API URL BEFORE Branch.getAutoInstance()
        Branch.setAPIUrl("https://mercury-v2.tongitshub.com/apigw")

        Branch.enableLogging(BranchLogger.BranchLogLevel.VERBOSE)
        Branch.getAutoInstance(this)
    }
}
```

**Order matters:**
1. ✅ `Branch.setAPIUrl()` FIRST
2. ✅ `Branch.getAutoInstance()` SECOND

---

## 🌍 What API Calls Go Through Gateway

All Branch SDK operations now route through your gateway:

### **1. Deep Link Resolution**
```
App opened via link → Gateway → Branch servers → Returns link data
```

### **2. Event Tracking**
```
BranchEvent.logEvent() → Gateway → Branch servers → Logs event
```

### **3. Session Initialization**
```
Branch.sessionBuilder() → Gateway → Branch servers → Returns session
```

### **4. Link Creation**
```
Branch.createBranchLink() → Gateway → Branch servers → Returns short link
```

---

## 🧪 Testing Your Gateway Integration

### **Test 1: Check Initialization**

Run the app and check Logcat for:
```
I/BranchSDK: Using API base URL: https://mercury-v2.tongitshub.com/apigw
I/BranchSDK: Branch init complete!
```

If you see errors:
```
E/BranchSDK: branch init failed. Caused by - [error message]
```
This means the gateway isn't responding correctly.

---

### **Test 2: Deep Link Test**

```bash
# Send a test deep link to the app
adb shell am start -a android.intent.action.VIEW -d "vhsol://open?test=gateway"
```

**What to verify:**
1. Check Logcat for Branch logs
2. Check your gateway logs for incoming request
3. App should display deep link data

---

### **Test 3: Event Tracking Test**

Tap any of the event buttons in the app:
- "Track Simple Event"
- "Track Purchase Event"
- etc.

**What to verify:**
1. Logcat shows: `I/BranchSDK_Event: [Event type] logged`
2. Gateway receives POST request to `/v2/event/standard` or `/v2/event/custom`
3. Branch Dashboard shows the event (may take 30-60 seconds)

---

## 🔍 Expected API Endpoints

Your gateway should forward these Branch API endpoints:

| Branch SDK Call | Gateway Endpoint | HTTP Method |
|----------------|------------------|-------------|
| Session init | `/v1/open` | POST |
| Session re-init | `/v1/open` | POST |
| Close session | `/v1/close` | POST |
| Standard event | `/v2/event/standard` | POST |
| Custom event | `/v2/event/custom` | POST |
| Content event | `/v1/content-events` | POST |
| Create link | `/v1/url` | POST |

---

## 🛠️ Gateway Requirements

Your gateway at `mercury-v2.tongitshub.com/apigw` must:

### **1. Accept Branch SDK Requests**
```http
POST https://mercury-v2.tongitshub.com/apigw/v1/open
Content-Type: application/json

{
  "branch_key": "key_live_osvx3W7KzlssPI04auVcqgkeqslPKFxd",
  "app_version": "1.0",
  "android_id": "...",
  ...
}
```

### **2. Forward to Branch Servers**
```http
POST https://api2.branch.io/v1/open
Content-Type: application/json

[Same body as received]
```

### **3. Return Branch's Response**
```http
HTTP/1.1 200 OK
Content-Type: application/json

{
  "session_id": "...",
  "data": {...},
  ...
}
```

---

## 🔐 Security Considerations

### **HTTPS Required**
✅ Your gateway uses HTTPS - good!

### **API Key Exposure**
⚠️ Branch keys are sent in API requests. Your gateway should:
- Use TLS 1.2+ encryption
- Not log sensitive data
- Validate requests are from your app

### **Request Validation**
Your gateway could add additional security:
```
1. Verify requests come from your app (check app signature)
2. Add rate limiting
3. Filter/sanitize custom event data
4. Add authentication headers
```

---

## 🎯 Common Issues & Solutions

### **Issue 1: "Branch init failed - Connection timeout"**

**Cause:** Gateway not responding or incorrect URL

**Solutions:**
```kotlin
// Check URL format (no trailing slash)
Branch.setAPIUrl("https://mercury-v2.tongitshub.com/apigw") ✅
Branch.setAPIUrl("https://mercury-v2.tongitshub.com/apigw/") ❌

// Verify gateway is accessible
// Test in browser or curl:
curl https://mercury-v2.tongitshub.com/apigw/v1/open
```

---

### **Issue 2: "Branch init failed - 404 Not Found"**

**Cause:** Gateway doesn't have Branch endpoints configured

**Solution:** Gateway must handle these paths:
- `/v1/open`
- `/v1/close`
- `/v2/event/standard`
- `/v2/event/custom`
- `/v1/url`

---

### **Issue 3: Events not appearing in Branch Dashboard**

**Cause:** Gateway modifying event data or not forwarding correctly

**Debug:**
1. Enable verbose logging (already done)
2. Check Logcat for the actual request being sent
3. Check gateway logs for what it forwards to Branch
4. Compare request/response between gateway and Branch

---

### **Issue 4: Deep links work but events don't**

**Cause:** Gateway may handle `/v1/open` but not `/v2/event/*`

**Solution:** Ensure gateway forwards ALL Branch endpoints, not just session endpoints

---

## 🧪 Manual Testing Commands

### **Test Gateway Connectivity**
```bash
# From terminal
curl -X POST https://mercury-v2.tongitshub.com/apigw/v1/open \
  -H "Content-Type: application/json" \
  -d '{"branch_key": "key_live_osvx3W7KzlssPI04auVcqgkeqslPKFxd"}'
```

Expected: Should return JSON response (not 404)

---

### **Test Event Endpoint**
```bash
curl -X POST https://mercury-v2.tongitshub.com/apigw/v2/event/standard \
  -H "Content-Type: application/json" \
  -d '{
    "name": "VIEW_ITEM",
    "branch_key": "key_live_osvx3W7KzlssPI04auVcqgkeqslPKFxd"
  }'
```

Expected: Should return success response

---

## 🔄 Switching Between Gateway and Direct

If you need to test without the gateway:

```kotlin
class HelloWorldApplication : Application() {
    companion object {
        // Toggle this to enable/disable gateway
        private const val USE_CUSTOM_GATEWAY = true
        private const val GATEWAY_URL = "https://mercury-v2.tongitshub.com/apigw"
    }

    override fun onCreate() {
        super.onCreate()

        // Only use gateway if enabled
        if (USE_CUSTOM_GATEWAY) {
            Branch.setAPIUrl(GATEWAY_URL)
            Log.i("Branch", "Using custom gateway: $GATEWAY_URL")
        } else {
            Log.i("Branch", "Using default Branch API")
        }

        Branch.enableLogging(BranchLogger.BranchLogLevel.VERBOSE)
        Branch.getAutoInstance(this)
    }
}
```

---

## 📊 Monitoring & Analytics

### **What to Monitor on Gateway**

1. **Request volume**: How many Branch API calls per minute
2. **Response times**: Gateway → Branch → back
3. **Error rates**: Failed forwards, timeouts
4. **Endpoint usage**: Which Branch APIs are called most

### **Example Gateway Metrics**
```
/v1/open:           1,200 requests/hour (session inits)
/v2/event/standard:   800 requests/hour (events)
/v1/close:            600 requests/hour (session closes)
Avg latency:          150ms
Error rate:           0.2%
```

---

## 🎓 Summary

### **What Changed**
✅ All Branch API calls now go through `mercury-v2.tongitshub.com/apigw`

### **Benefits**
- Centralized logging of Branch activity
- Can add authentication/validation layer
- Monitor/analyze deep link and event traffic
- Potential for caching/optimization

### **Requirements**
- Gateway must forward requests to `api2.branch.io`
- Gateway must preserve request/response format
- Must support all Branch SDK endpoints

### **Testing**
1. Run app → Check "branch init complete" in Logcat
2. Click deep link → Verify data appears
3. Tap event button → Check event logs in gateway
4. Verify events in Branch Dashboard

---

## 🆘 Need Help?

If you encounter issues:

1. **Check Logcat**: Filter by "Branch" tag
2. **Check Gateway Logs**: Look for incoming Branch requests
3. **Compare with Direct**: Temporarily disable gateway to test
4. **Verify Endpoints**: Ensure gateway implements all required paths

**Current Configuration:**
- Gateway: `https://mercury-v2.tongitshub.com/apigw`
- Branch Key (Live): `key_live_osvx3W7KzlssPI04auVcqgkeqslPKFxd`
- Test Mode: `false` (using live key)
