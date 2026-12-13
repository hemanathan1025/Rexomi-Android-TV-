package com.rexomi.tv.presentation.nonetwork

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.rexomi.tv.presentation.error.FailureStateScreen

@Composable
fun NoNetworkScreen(
    initialMessage: String = "Check your network and try again.",
    onConnected: () -> Unit = {},
    onBack: () -> Unit = {},
) {
    val context = LocalContext.current
    var message by remember(initialMessage) { mutableStateOf(initialMessage) }

    FailureStateScreen(
        title = "No connection",
        message = message,
        retryLabel = "Retry",
        backLabel = "Go back",
        onRetry = {
            if (hasInternetConnection(context)) {
                onConnected()
            } else {
                message = "Still offline. Check your network and try again."
            }
        },
        onBack = onBack,
    )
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
