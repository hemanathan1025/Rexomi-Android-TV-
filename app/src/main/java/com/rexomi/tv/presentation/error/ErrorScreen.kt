package com.rexomi.tv.presentation.error

import androidx.compose.runtime.Composable

@Composable
fun ErrorScreen(
    onBack: () -> Unit = {},
    onRetry: (() -> Unit)? = null,
) {
    FailureStateScreen(
        title = "Something went wrong",
        message = "We couldn’t load this right now. Please try again.",
        retryLabel = "Retry",
        backLabel = "Go back",
        onRetry = onRetry ?: onBack,
        onBack = onBack,
    )
}
