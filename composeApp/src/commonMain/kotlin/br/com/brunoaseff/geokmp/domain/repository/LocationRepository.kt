package br.com.brunoaseff.geokmp.domain.repository

import br.com.brunoaseff.geokmp.domain.model.GeoCoordinate
import br.com.brunoaseff.geokmp.domain.model.LocationPermissionStatus
import kotlinx.coroutines.flow.StateFlow

interface LocationRepository {
    val permissionStatus: StateFlow<LocationPermissionStatus>
    val currentLocation: StateFlow<GeoCoordinate?>
    val errorMessage: StateFlow<String?>

    suspend fun requestPermission()
    fun startLocationUpdates()
    fun stopLocationUpdates()
    fun requestCurrentLocation()
}

