package io.github.freshglitch4j.abfahrt

import io.github.freshglitch4j.abfahrt.core.Settings
import io.github.freshglitch4j.abfahrt.core.defaultConnections
import java.time.LocalTime

/** Die Tests spielen im November 2026 – also mit dem Fahrplan vor dem Wechsel am 13.12.2026. */
fun settings2026(accessId: String = ""): Settings = Settings(
    accessId = accessId,
    connections = defaultConnections().map {
        when (it.id) {
            "hin-kombi-rex" -> it.copy(time = LocalTime.of(6, 54))
            "heim-rex" -> it.copy(time = LocalTime.of(16, 59))
            else -> it
        }
    },
)
