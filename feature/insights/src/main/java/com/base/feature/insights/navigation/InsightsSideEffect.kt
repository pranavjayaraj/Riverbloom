package com.base.feature.insights.navigation

/**
 * Feature-local one-shot effects for Insights. Navigation (back) is NOT here — it goes through the
 * injected [com.base.navigation.Navigator].
 */
sealed class InsightsSideEffect {
    data class ShowMessage(val message: String) : InsightsSideEffect()
}
