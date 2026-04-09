package com.wiom.csp.core.model

data class Task(
    val id: String,
    val taskType: String,
    val currentState: String,
)
