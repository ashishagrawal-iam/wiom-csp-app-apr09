package com.wiom.csp.core.model

data class BannerData(
    val id: String = "",
    val type: String,
    val severity: BannerSeverity,
    val textHi: String,
    val textEn: String,
    val dismissible: Boolean = false,
)

enum class BannerSeverity { WARNING, INFO, CRITICAL }
