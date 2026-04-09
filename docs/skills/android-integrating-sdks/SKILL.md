---
name: android-integrating-sdks
description: Integrates third-party SDKs including payment SDKs (Juspay/Hypercheckout), analytics providers (Firebase, CleverTap), and Firebase/Firestore with lifecycle-safe initialization, Hilt DI wiring, and failure isolation. Use when adding a payment SDK, analytics provider, Firebase, Firestore, or any external third-party library or service.
---

# Integrating SDKs

## Core principles

1. **Lifecycle-safe init** — SDK init in `Application.onCreate()` or `Initializer`, never in Activity/ViewModel
2. **Wrap behind interface** — inject the interface, not the SDK class directly
3. **Isolate failures** — all SDK calls in `runCatching`; SDK failure must never crash app
4. **Debug-only logging** — `if (BuildConfig.DEBUG)` guards on SDK verbose output
5. **No hardcoded credentials** — keys in `local.properties` → `BuildConfig`

---

## Analytics SDK pattern

```kotlin
// Interface (already in project)
interface AnalyticsTracker {
    fun track(eventName: String, key: String = "", properties: Map<String, Any> = emptyMap())
}

// Implementation
class AnalyticsTrackerImpl @Inject constructor(
    private val firebaseAnalytics: FirebaseAnalytics,
) : AnalyticsTracker {
    override fun track(eventName: String, key: String, properties: Map<String, Any>) {
        runCatching {
            val bundle = Bundle().apply {
                properties.forEach { (k, v) ->
                    when (v) {
                        is String -> putString(k, v)
                        is Int -> putInt(k, v)
                        is Long -> putLong(k, v)
                        is Double -> putDouble(k, v)
                        is Boolean -> putBoolean(k, v)
                    }
                }
            }
            firebaseAnalytics.logEvent(eventName, bundle)
        }.onFailure { Timber.e(it, "Analytics track failed: $eventName") }
    }
}
```

---

## Payment SDK (Juspay/Hypercheckout)

Payment SDKs need Activity context — never init in ViewModel.

```kotlin
// Activity — prefetch in onCreate
override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    runCatching { HyperServices.prefetch(this, getPaymentPayload()) }
        .onFailure { Timber.e(it, "Payment SDK prefetch failed") }
}

// Always map SDK callback → sealed class
sealed interface PaymentResult {
    data class Success(val txnId: String, val orderId: String) : PaymentResult
    data class Failure(val errorCode: String, val message: String) : PaymentResult
    data object Cancelled : PaymentResult
}

fun mapPaymentResult(data: JSONObject): PaymentResult = when (data.optString("status")) {
    "charged" -> PaymentResult.Success(data.optString("txnId"), data.optString("orderId"))
    "user_aborted" -> PaymentResult.Cancelled
    else -> PaymentResult.Failure(data.optString("errorCode"), data.optString("errorMessage"))
}

// ViewModel handles result — never touches SDK directly
fun onPaymentResult(result: PaymentResult) {
    viewModelScope.launch {
        when (result) {
            is PaymentResult.Success -> {
                analytics.track(Events.PAYMENT_SUCCESS_PAGE_LOADED, properties = mapOf("txn_id" to result.txnId))
                _navEvent.emit(PaymentNavEvent.NavigateToSuccess)
            }
            is PaymentResult.Failure -> {
                analytics.track(Events.PAYMENT_FAILED_PAGE_LOADED, properties = mapOf("error_code" to result.errorCode))
                _navEvent.emit(PaymentNavEvent.NavigateToFailure(result.message))
            }
            PaymentResult.Cancelled -> _navEvent.emit(PaymentNavEvent.NavigateBack)
        }
    }
}
```

---

## Firebase / Firestore

```kotlin
// Always in Repository — never in ViewModel or Composable
class FirestoreRepository @Inject constructor(
    private val firestore: FirebaseFirestore,
) {
    fun observeMessages(chatId: String): Flow<List<ChatMessage>> = callbackFlow {
        val sub = firestore.collection("chats").document(chatId).collection("messages")
            .orderBy("timestamp")
            .addSnapshotListener { snapshot, error ->
                if (error != null) { Timber.e(error); close(error); return@addSnapshotListener }
                snapshot?.documents?.mapNotNull { it.toObject(ChatMessage::class.java) }?.let { trySend(it) }
            }
        awaitClose { sub.remove() }  // REQUIRED — prevents listener leak
    }
}
```

---

## Hilt registration

```kotlin
@Module
@InstallIn(SingletonComponent::class)
object SdkModule {
    @Provides @Singleton
    fun provideFirebaseAnalytics(@ApplicationContext ctx: Context): FirebaseAnalytics =
        FirebaseAnalytics.getInstance(ctx)

    @Provides @Singleton
    fun provideFirestore(): FirebaseFirestore = FirebaseFirestore.getInstance()
}

@Module
@InstallIn(SingletonComponent::class)
abstract class AnalyticsModule {
    @Binds @Singleton
    abstract fun bindAnalyticsTracker(impl: AnalyticsTrackerImpl): AnalyticsTracker
}
```

---

## Anti-patterns

| Wrong | Right |
|-------|-------|
| SDK init in ViewModel | Init in `Application` or `Initializer` |
| SDK class injected directly | Wrap behind interface |
| No error handling on SDK call | `runCatching` on every SDK call |
| API keys in source | `local.properties` → `BuildConfig` |
| Firestore in Composable | Firestore in Repository only |
| Payment SDK in ViewModel | SDK needs Activity — use wrapper |
| `callbackFlow` without `awaitClose` | Always `awaitClose { listener.remove() }` |

---

## Checklist

- [ ] SDK init in `Application.onCreate()` or `Initializer`
- [ ] SDK wrapped behind project-owned interface
- [ ] All SDK calls in `runCatching`
- [ ] `Timber.e()` on SDK failures
- [ ] Secrets in `local.properties`, not source
- [ ] Hilt module registers new SDK
- [ ] Analytics events for SDK success + failure
- [ ] `awaitClose` in every `callbackFlow`
