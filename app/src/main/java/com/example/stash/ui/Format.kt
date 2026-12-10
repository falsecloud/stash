package com.example.stash.ui

import java.time.LocalTime
import java.time.format.DateTimeFormatter

private val TIME_FORMAT = DateTimeFormatter.ofPattern("h:mm a")

/** 9, 5 -> "9:05 AM". */
fun formatTime(hour: Int, minute: Int): String =
    LocalTime.of(hour, minute).format(TIME_FORMAT)
