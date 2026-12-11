package com.rexomi.tv.presentation.error

import androidx.compose.runtime.Composable

@Composable
fun ErrorScreen(
    message: String = "We couldn’t load this right now. Please try again.",
    onBack: () -> Unit = {},
    onRetry: (() -> Unit)? = null,
) {
    FailureStateScreen(
        title = "Something went wrong",
        message = message,
        retryLabel = "Retry",
        backLabel = "Go back",
        onRetry = onRetry ?: onBack,
        onBack = onBack,
    )
}
