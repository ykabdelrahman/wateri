package com.wateri.core.data.datastore

import kotlinx.serialization.json.Json

/** The one JSON configuration for DataStore payloads and backups. */
val WateriJson: Json = Json {
    ignoreUnknownKeys = true
    encodeDefaults = true
}
