package com.eventickets.app.data.mapper

import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId

/** Room guarda datas como epoch millis (Long) — o tipo mais estável para persistência. */
private val zone: ZoneId = ZoneId.systemDefault()

fun LocalDateTime.toEpoch(): Long = atZone(zone).toInstant().toEpochMilli()

fun Long.toLocalDateTime(): LocalDateTime = LocalDateTime.ofInstant(Instant.ofEpochMilli(this), zone)
