package com.example.ui.components

import android.app.Activity
import android.view.Gravity
import android.widget.FrameLayout
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.unity3d.services.banners.BannerView
import com.unity3d.services.banners.UnityBannerSize

@Composable
fun UnityAdsBanner(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val activity = context as? Activity

    if (activity != null) {
        AndroidView(
            factory = { ctx ->
                FrameLayout(ctx).apply {
                    layoutParams = FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.MATCH_PARENT,
                        FrameLayout.LayoutParams.WRAP_CONTENT
                    ).apply {
                        gravity = Gravity.CENTER
                    }

                    try {
                        val bannerView = BannerView(
                            activity,
                            UnityAdsManager.BANNER_PLACEMENT_ID,
                            UnityBannerSize(320, 50)
                        )
                        bannerView.load()
                        addView(bannerView)
                    } catch (e: Exception) {
                        // Fallback simulated layout
                        e.printStackTrace()
                    }
                }
            },
            modifier = modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp)
        )
    }

    // Always show a beautiful matching overlay container as specified in Clean Minimalism design
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(55.dp)
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFF141418))
            .border(1.dp, Color(0xFF2E2E3A), RoundedCornerShape(8.dp)),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "Sponsored • Banner_Android",
                color = Color(0xFF6B7280),
                fontSize = 8.sp,
                letterSpacing = 1.5.sp
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.6f)
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(Color(0xFF22222E))
            )
        }
    }
}
