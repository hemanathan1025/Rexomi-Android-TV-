package com.rexomi.tv.presentation.nonetwork

import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Text
import com.rexomi.tv.components.controls.TvActionButton
import com.rexomi.tv.core.theme.RexomiColors

@Composable
fun NoNetworkScreen(onConnected: () -> Unit = {}, onBack: () -> Unit = {}) {
    val context = LocalContext.current
    val retryFocus = remember { FocusRequester() }
    var status by remember { mutableStateOf("Check your network and try again.") }
    BackHandler(onBack = onBack)
    LaunchedEffect(Unit) { retryFocus.requestFocus() }

    Column(
        modifier = Modifier.fillMaxSize().padding(48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        DisconnectedWifiIcon()
        Spacer(Modifier.height(28.dp))
        Text("No connection", color = RexomiColors.Text, fontSize = 36.sp)
        Spacer(Modifier.height(12.dp))
        Text(status, color = RexomiColors.Primary, fontSize = 18.sp)
        Spacer(Modifier.height(30.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
            TvActionButton("Retry", selected = true, focusRequester = retryFocus) {
                if (hasInternetConnection(context)) onConnected()
                else status = "Still offline. Check your network and try again."
            }
            TvActionButton("Open Settings") {
                try {
                    context.startActivity(Intent(Settings.ACTION_WIFI_SETTINGS))
                } catch (_: Exception) {
                    context.startActivity(Intent(Settings.ACTION_SETTINGS))
                }
            }
        }
    }
}

@Composable
private fun DisconnectedWifiIcon() {
    Canvas(Modifier.size(104.dp)) {
        val strokeWidth = 6.dp.toPx()
        val arcSize = size.width * 0.72f
        val left = (size.width - arcSize) / 2f
        listOf(0.08f, 0.30f, 0.52f).forEach { inset ->
            val arc = arcSize * (1f - inset)
            drawArc(
                color = RexomiColors.Accent,
                startAngle = 225f,
                sweepAngle = 90f,
                useCenter = false,
                topLeft = androidx.compose.ui.geometry.Offset(left + arcSize * inset / 2f, size.height * 0.12f + arcSize * inset / 2f),
                size = androidx.compose.ui.geometry.Size(arc, arc),
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
            )
        }
        drawLine(
            color = Color(0xFFB8C9B2),
            start = androidx.compose.ui.geometry.Offset(size.width * 0.28f, size.height * 0.28f),
            end = androidx.compose.ui.geometry.Offset(size.width * 0.72f, size.height * 0.72f),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round,
        )
    }
}

private fun hasInternetConnection(context: Context): Boolean {
    return try {
        val manager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = manager.activeNetwork ?: return false
        val capabilities = manager.getNetworkCapabilities(network) ?: return false
        capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
            capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
    } catch (_: Exception) {
        false
    }
}
