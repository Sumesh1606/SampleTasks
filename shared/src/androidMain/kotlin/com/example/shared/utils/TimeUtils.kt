package com.example.shared.utils

import android.os.Build
import androidx.annotation.RequiresApi
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

actual object TimeUtils {

    @RequiresApi(Build.VERSION_CODES.O)
    private val fmt = DateTimeFormatter.ISO_OFFSET_DATE_TIME.withZone(ZoneId.systemDefault())

    @RequiresApi(Build.VERSION_CODES.O)
    actual fun nowIso(): String = fmt.format(Instant.now())
}
