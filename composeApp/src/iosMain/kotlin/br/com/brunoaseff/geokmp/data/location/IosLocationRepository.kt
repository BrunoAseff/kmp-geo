package br.com.brunoaseff.geokmp.data.location

import br.com.brunoaseff.geokmp.domain.model.GeoCoordinate
import br.com.brunoaseff.geokmp.domain.model.LocationPermissionStatus
import br.com.brunoaseff.geokmp.domain.repository.LocationRepository
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.useContents
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import platform.CoreLocation.CLAuthorizationStatus
import platform.CoreLocation.CLLocation
import platform.CoreLocation.CLLocationManager
import platform.CoreLocation.CLLocationManagerDelegateProtocol
import platform.CoreLocation.kCLAuthorizationStatusAuthorizedAlways
import platform.CoreLocation.kCLAuthorizationStatusAuthorizedWhenInUse
import platform.CoreLocation.kCLAuthorizationStatusDenied
import platform.CoreLocation.kCLAuthorizationStatusNotDetermined
import platform.CoreLocation.kCLLocationAccuracyNearestTenMeters
import platform.Foundation.NSError
import platform.darwin.NSObject

@OptIn(ExperimentalForeignApi::class)
class IosLocationRepository : NSObject(), LocationRepository, CLLocationManagerDelegateProtocol {
    private val locationManager = CLLocationManager()
    private val mutablePermissionStatus = MutableStateFlow(readPermissionStatus())
    private val mutableCurrentLocation = MutableStateFlow<GeoCoordinate?>(null)
    private val mutableErrorMessage = MutableStateFlow<String?>(null)

    override val permissionStatus: StateFlow<LocationPermissionStatus> = mutablePermissionStatus.asStateFlow()
    override val currentLocation: StateFlow<GeoCoordinate?> = mutableCurrentLocation.asStateFlow()
    override val errorMessage: StateFlow<String?> = mutableErrorMessage.asStateFlow()

    init {
        locationManager.delegate = this
        locationManager.desiredAccuracy = kCLLocationAccuracyNearestTenMeters
    }

    override suspend fun requestPermission() {
        locationManager.requestWhenInUseAuthorization()
    }

    override fun startLocationUpdates() {
        if (permissionStatus.value != LocationPermissionStatus.Granted) {
            mutableErrorMessage.value = "Conceda a permissao de localizacao para iniciar o rastreamento."
            return
        }
        locationManager.startUpdatingLocation()
    }

    override fun stopLocationUpdates() {
        locationManager.stopUpdatingLocation()
    }

    override fun requestCurrentLocation() {
        if (permissionStatus.value != LocationPermissionStatus.Granted) {
            return
        }
        locationManager.requestLocation()
    }

    override fun locationManagerDidChangeAuthorization(manager: CLLocationManager) {
        mutablePermissionStatus.value = readPermissionStatus()
        if (mutablePermissionStatus.value == LocationPermissionStatus.Denied) {
            mutableErrorMessage.value = "A permissao de localizacao foi negada no iOS."
        } else {
            mutableErrorMessage.value = null
        }
    }

    override fun locationManager(
        manager: CLLocationManager,
        didChangeAuthorizationStatus: CLAuthorizationStatus,
    ) {
        mutablePermissionStatus.value = mapAuthorizationStatus(didChangeAuthorizationStatus)
    }

    override fun locationManager(
        manager: CLLocationManager,
        didUpdateLocations: List<*>,
    ) {
        val location = didUpdateLocations.lastOrNull() as? CLLocation ?: return
        val coordinate = location.coordinate.useContents {
            GeoCoordinate(
                latitude = latitude,
                longitude = longitude,
            )
        }
        mutableCurrentLocation.value = coordinate
        mutableErrorMessage.value = null
    }

    override fun locationManager(
        manager: CLLocationManager,
        didFailWithError: NSError,
    ) {
        mutableErrorMessage.value = didFailWithError.localizedDescription
    }

    private fun readPermissionStatus(): LocationPermissionStatus =
        mapAuthorizationStatus(CLLocationManager.authorizationStatus())

    private fun mapAuthorizationStatus(status: CLAuthorizationStatus): LocationPermissionStatus = when (status) {
        kCLAuthorizationStatusAuthorizedAlways,
        kCLAuthorizationStatusAuthorizedWhenInUse,
        -> LocationPermissionStatus.Granted

        kCLAuthorizationStatusDenied -> LocationPermissionStatus.Denied
        kCLAuthorizationStatusNotDetermined -> LocationPermissionStatus.Unknown
        else -> LocationPermissionStatus.Denied
    }
}
