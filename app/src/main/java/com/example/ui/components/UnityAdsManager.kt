package com.example.ui.components

import android.app.Activity
import android.content.Context
import android.util.Log
import android.widget.Toast
import com.unity3d.ads.IUnityAdsInitializationListener
import com.unity3d.ads.IUnityAdsLoadListener
import com.unity3d.ads.IUnityAdsShowListener
import com.unity3d.ads.UnityAds
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object UnityAdsManager {
    private const val TAG = "UnityAdsManager"
    
    // Config properties
    const val GAME_ID = "6157767"
    const val REWARDED_PLACEMENT_ID = "Rewarded_Android"
    const val BANNER_PLACEMENT_ID = "Banner_Android"
    
    private var isInitialized = false
    
    // Reactive State to indicate if preloaded ads are ready
    private val _isRewardedAdLoaded = MutableStateFlow(false)
    val isRewardedAdLoaded: StateFlow<Boolean> = _isRewardedAdLoaded.asStateFlow()

    // Initialize Unity Ads
    fun initialize(context: Context, testMode: Boolean = true) {
        if (isInitialized) return
        
        Log.d(TAG, "Initializing Unity Ads with Game ID: $GAME_ID")
        
        UnityAds.initialize(
            context.applicationContext,
            GAME_ID,
            testMode,
            object : IUnityAdsInitializationListener {
                override fun onInitializationComplete() {
                    Log.d(TAG, "Unity Ads Initialization Complete.")
                    isInitialized = true
                    preloadRewardedAd(context)
                }

                override fun onInitializationFailed(
                    error: UnityAds.UnityAdsInitializationError,
                    message: String
                ) {
                    Log.e(TAG, "Unity Ads Initialization Failed: $error - $message")
                    // Keep mock behavior ready for smooth development and presentation
                    isInitialized = false
                    _isRewardedAdLoaded.value = true // Preload simulated ready
                }
            }
        )
    }

    // Preload Rewarded Ads for instant user playback
    fun preloadRewardedAd(context: Context) {
        if (!isInitialized) {
            _isRewardedAdLoaded.value = true // Enable fallback ad simulation
            return
        }
        
        Log.d(TAG, "Preloading Rewarded Ad: $REWARDED_PLACEMENT_ID")
        _isRewardedAdLoaded.value = false
        
        UnityAds.load(
            REWARDED_PLACEMENT_ID,
            object : IUnityAdsLoadListener {
                override fun onUnityAdsAdLoaded(placementId: String) {
                    Log.d(TAG, "Rewarded Ad Loaded successfully.")
                    _isRewardedAdLoaded.value = true
                }

                override fun onUnityAdsFailedToLoad(
                    placementId: String,
                    error: UnityAds.UnityAdsLoadError,
                    message: String
                ) {
                    Log.e(TAG, "Rewarded Ad Failed to Load: $error - $message")
                    // Graceful fallback to simulated ad so app never blocks
                    _isRewardedAdLoaded.value = true
                }
            }
        )
    }

    // Show Rewarded Ad
    fun showRewardedAd(activity: Activity, onCompleted: () -> Unit) {
        if (!isInitialized) {
            Log.d(TAG, "Unity Ads not initialized. Running mock reward transition.")
            Toast.makeText(activity, "عرض إعلان تجريبي بمكافأة...", Toast.LENGTH_SHORT).show()
            onCompleted()
            return
        }

        UnityAds.show(
            activity,
            REWARDED_PLACEMENT_ID,
            object : IUnityAdsShowListener {
                override fun onUnityAdsShowFailure(
                    placementId: String,
                    error: UnityAds.UnityAdsShowError,
                    message: String
                ) {
                    Log.e(TAG, "Rewarded Ad failed to show: $message")
                    // Execute callback anyway to not lock user out
                    onCompleted()
                    preloadRewardedAd(activity)
                }

                override fun onUnityAdsShowStart(placementId: String) {
                    Log.d(TAG, "Rewarded Ad show started.")
                }

                override fun onUnityAdsShowClick(placementId: String) {
                    Log.d(TAG, "Rewarded Ad clicked.")
                }

                override fun onUnityAdsShowComplete(
                    placementId: String,
                    state: UnityAds.UnityAdsShowCompletionState
                ) {
                    Log.d(TAG, "Rewarded Ad Completed. State: $state")
                    if (state == UnityAds.UnityAdsShowCompletionState.COMPLETED) {
                        Toast.makeText(activity, "تهانينا! تم تفعيل المكافأة والمشاهدة بجودة عالية", Toast.LENGTH_SHORT).show()
                    }
                    onCompleted()
                    preloadRewardedAd(activity) // Preload the next one immediately
                }
            }
        )
    }
}
