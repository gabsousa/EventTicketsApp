package com.eventickets.app.data.mapper

import com.google.firebase.Timestamp
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId

private val zone: ZoneId = ZoneId.systemDefault()

fun LocalDateTime.toEpoch(): Long = atZone(zone).toInstant().toEpochMilli()

fun Long.toLocalDateTime(): LocalDateTime = LocalDateTime.ofInstant(Instant.ofEpochMilli(this), zone)

fun LocalDateTime.toTimestamp(): Timestamp = Timestamp(atZone(zone).toInstant().let { java.util.Date.from(it) })

fun Timestamp.toLocalDateTime(): LocalDateTime = toDate().time.toLocalDateTime()
