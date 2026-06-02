package com.radioapp

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.URL

class StationRepository {

    // ⚠️  Replace YOUR_USERNAME and YOUR_REPO with your actual GitHub details
    private val stationsUrl =
        "https://raw.githubusercontent.com/YOUR_USERNAME/YOUR_REPO/main/data/stations.txt"
    private val speakersUrl =
        "https://raw.githubusercontent.com/YOUR_USERNAME/YOUR_REPO/main/data/speakers.txt"

    suspend fun fetchStations(): List<RadioStation> = withContext(Dispatchers.IO) {
        URL(stationsUrl).readText()
            .lines()
            .filter { it.isNotBlank() && !it.startsWith("#") }
            .mapNotNull { line ->
                val parts = line.split("|")
                if (parts.size >= 3) {
                    RadioStation(
                        name        = parts[0].trim(),
                        frequency   = parts[1].trim(),
                        tuneInQuery = parts[2].trim(),
                        genre       = if (parts.size >= 4) parts[3].trim() else ""
                    )
                } else null
            }
    }

    suspend fun fetchSpeakers(): List<Speaker> = withContext(Dispatchers.IO) {
        URL(speakersUrl).readText()
            .lines()
            .filter { it.isNotBlank() && !it.startsWith("#") }
            .mapNotNull { line ->
                val parts = line.split("|")
                if (parts.size >= 3) {
                    Speaker(
                        id            = parts[0].trim(),
                        displayName   = parts[1].trim(),
                        assistantName = parts[2].trim()
                    )
                } else null
            }
    }
}