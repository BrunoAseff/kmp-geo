package br.com.brunoaseff.geokmp.ui.viewmodel

import br.com.brunoaseff.geokmp.domain.model.LocationPermissionStatus
import br.com.brunoaseff.geokmp.domain.repository.LocationRepository
import br.com.brunoaseff.geokmp.domain.usecase.FormatCoordinateUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class GeoDashboardState(
    val permissionStatus: LocationPermissionStatus = LocationPermissionStatus.Unknown,
    val latitudeText: String = "--",
    val longitudeText: String = "--",
    val isTrackingEnabled: Boolean = false,
    val errorMessage: String? = null,
)

class GeoDashboardViewModel(
    private val locationRepository: LocationRepository,
    private val formatCoordinate: FormatCoordinateUseCase,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val trackingEnabled = MutableStateFlow(false)

    val state: StateFlow<GeoDashboardState> = combine(
        locationRepository.permissionStatus,
        locationRepository.currentLocation,
        locationRepository.errorMessage,
        trackingEnabled,
    ) { permissionStatus, currentLocation, errorMessage, isTrackingEnabled ->
        GeoDashboardState(
            permissionStatus = permissionStatus,
            latitudeText = formatCoordinate.formatLatitude(currentLocation),
            longitudeText = formatCoordinate.formatLongitude(currentLocation),
            isTrackingEnabled = isTrackingEnabled,
            errorMessage = errorMessage,
        )
    }.stateIn(
        scope = scope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = GeoDashboardState(
            permissionStatus = locationRepository.permissionStatus.value,
            latitudeText = formatCoordinate.formatLatitude(locationRepository.currentLocation.value),
            longitudeText = formatCoordinate.formatLongitude(locationRepository.currentLocation.value),
        ),
    )

    init {
        if (locationRepository.permissionStatus.value == LocationPermissionStatus.Granted) {
            setTrackingEnabled(true)
            refreshLocation()
        }
    }

    fun requestPermission() {
        scope.launch {
            locationRepository.requestPermission()
            if (locationRepository.permissionStatus.value == LocationPermissionStatus.Granted) {
                setTrackingEnabled(true)
                refreshLocation()
            }
        }
    }

    fun setTrackingEnabled(enabled: Boolean) {
        trackingEnabled.value = enabled
        if (enabled) {
            locationRepository.startLocationUpdates()
        } else {
            locationRepository.stopLocationUpdates()
        }
    }

    fun refreshLocation() {
        locationRepository.requestCurrentLocation()
    }

    fun clear() {
        locationRepository.stopLocationUpdates()
        val job = scope.coroutineContext[Job]
        job?.cancel()
    }
}

