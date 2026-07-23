package com.dakar.thunder.feature.tasklist.domain.model

enum class Priority(
    val wireValue: String,
) {
    LOW("Low"),
    MEDIUM("Medium"),
    HIGH("High"),
    ;

    companion object {
        fun fromWireValue(value: String): Priority = entries.first { it.wireValue == value }
    }
}
