package com.wiom.csp.core.data.analytics

import javax.inject.Inject
import javax.inject.Singleton

interface AnalyticsTracker {
    fun track(eventName: String, key: String = "", properties: Map<String, Any> = emptyMap())
    fun identifyUser(userId: String, name: String?, phone: String?)
}

@Singleton
class ScreenContextHolder @Inject constructor() {
    var pageName = ""
    var flow = ""
    var funnelStep = ""

    fun update(pageName: String, flow: String, funnelStep: String) {
        this.pageName = pageName
        this.flow = flow
        this.funnelStep = funnelStep
    }
}

object Events
object ScreenNames
object Flows
object FunnelSteps
