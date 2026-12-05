package ru.omgtu.babikova.spacelaunches.domain

import kotlinx.serialization.Serializable

@Serializable
data class Launch(
    val id: String,
    val name: String,
    val status: LaunchStatus,
    val net: String,
    val provider: LaunchProvider,
    val rocket: RocketConfiguration,
    val mission: Mission?,
    val pad: LaunchPad,
    val imageUrl: String?,
)

@Serializable
data class LaunchStatus(
    val id: Int,
    val name: String,
    val abbrev: String,
    val description: String,
)

@Serializable
data class LaunchProvider(
    val id: Int,
    val name: String,
    val type: String,
)

@Serializable
data class RocketConfiguration(
    val id: Int,
    val name: String,
    val fullName: String,
    val variant: String,
)

@Serializable
data class Mission(
    val id: Int,
    val name: String,
    val description: String,
    val type: String,
    val orbit: Orbit?,
)

@Serializable
data class Orbit(
    val name: String,
    val abbrev: String,
)

@Serializable
data class LaunchPad(
    val id: Int,
    val name: String,
    val latitude: String,
    val longitude: String,
    val location: PadLocation,
)

@Serializable
data class PadLocation(
    val id: Int,
    val name: String,
    val countryCode: String,
)
