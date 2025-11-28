package com.trace.slhkb.data

data class Habit(
    val id: String = java.util.UUID.randomUUID().toString(),
    val name: String,
    val icon: String,
    val color: Long,
    val targetDays: Int = 7,
    val completedDates: List<String> = emptyList(),
    val createdAt: Long = System.currentTimeMillis()
)


