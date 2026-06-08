package br.com.brunoaseff.geokmp.data.location

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import br.com.brunoaseff.geokmp.domain.model.GeoCoordinate
import br.com.brunoaseff.geokmp.domain.model.LocationPermissionStatus
import br.com.brunoaseff.geokmp.domain.repository.LocationRepository
import kotlinx.coroutines.CancellableContinuation
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

class AndroidLocationRepository(
    private val activity: ComponentActivity,
) : LocationRepository {
    private val locationManager = activity.getSystemService(Context.LOCATION_SERVICE) as LocationManager
    private val mutablePermissionStatus = MutableStateFlow(readPermissionStatus())
    private val mutableCurrentLocation = MutableStateFlow<GeoCoordinate?>(null)
    private val mutableErrorMessage = MutableStateFlow<String?>(null)

    override val permissionStatus: StateFlow<LocationPermissionStatus> = mutablePermissionStatus.asStateFlow()
    override val currentLocation: StateFlow<GeoCoordinate?> = mutableCurrentLocation.asStateFlow()
    override val errorMessage: StateFlow<String?> = mutableErrorMessage.asStateFlow()

    private var permissionContinuation: CancellableContinuation<Unit>? = null
    private var isTracking = false

    private val permissionLauncher: ActivityResultLauncher<String> =
        activity.activityResultRegistry.register(
            "location_permission_request",
            ActivityResultContracts.RequestPermission(),
        ) { isGranted ->
            mutablePermissionStatus.value = if (isGranted) {
                LocationPermissionStatus.Granted
            } else {
                LocationPermissionStatus.Denied
            }
            if (!isGranted) {
                mutableErrorMessage.value = "A permissao de localizacao foi negada no Android."
            } else {
                mutableErrorMessage.value = null
            }
            permissionContinuation?.resume(Unit)
            permissionContinuation = null
        }

    private val locationListener = object : LocationListener {
        override fun onLocationChanged(location: Location) {
            mutableCurrentLocation.value = location.toDomain()
            mutableErrorMessage.value = null
        }

        override fun onProviderDisabled(provider: String) {
            mutableErrorMessage.value = "Ative um provedor de localizacao para continuar."
        }
    }

    override suspend fun requestPermission() {
        if (readPermissionStatus() == LocationPermissionStatus.Granted) {
            mutablePermissionStatus.value = LocationPermissionStatus.Granted
            mutableErrorMessage.value = null
            return
        }

        suspendCancellableCoroutine { continuation ->
            permissionContinuation = continuation
            permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }

    @SuppressLint("MissingPermission")
    override fun startLocationUpdates() {
        if (readPermissionStatus() != LocationPermissionStatus.Granted) {
            mutablePermissionStatus.value = LocationPermissionStatus.Denied
            mutableErrorMessage.value = "Conceda a permissao de localizacao para iniciar o rastreamento."
            return
        }
        if (isTracking) {
            return
        }

        providerNames().forEach { provider ->
            locationManager.requestLocationUpdates(
                provider,
                2_000L,
                5f,
                locationListener,
                Looper.getMainLooper(),
            )
        }
        isTracking = true
        requestCurrentLocation()
    }

    override fun stopLocationUpdates() {
        if (!isTracking) {
            return
        }
        locationManager.removeUpdates(locationListener)
        isTracking = false
    }

    @SuppressLint("MissingPermission")
    override fun requestCurrentLocation() {
        if (readPermissionStatus() != LocationPermissionStatus.Granted) {
            return
        }

        val lastKnownLocation = providerNames()
            .mapNotNull(locationManager::getLastKnownLocation)
            .maxByOrNull(Location::getTime)

        if (lastKnownLocation != null) {
            mutableCurrentLocation.value = lastKnownLocation.toDomain()
            mutableErrorMessage.value = null
        } else if (providerNames().isEmpty()) {
            mutableErrorMessage.value = "Nenhum provedor de localizacao esta ativo no dispositivo."
        }
    }

    private fun providerNames(): List<String> = buildList {
        if (locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
            add(LocationManager.GPS_PROVIDER)
        }
        if (locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
            add(LocationManager.NETWORK_PROVIDER)
        }
    }

    private fun readPermissionStatus(): LocationPermissionStatus {
        val result = ContextCompat.checkSelfPermission(
            activity,
            Manifest.permission.ACCESS_FINE_LOCATION,
        )
        return if (result == android.content.pm.PackageManager.PERMISSION_GRANTED) {
            LocationPermissionStatus.Granted
        } else {
            LocationPermissionStatus.Unknown
        }
    }

    private fun Location.toDomain(): GeoCoordinate = GeoCoordinate(
        latitude = latitude,
        longitude = longitude,
    )
}

