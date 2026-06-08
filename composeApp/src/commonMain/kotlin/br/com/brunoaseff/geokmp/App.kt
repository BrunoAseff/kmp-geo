package br.com.brunoaseff.geokmp

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import br.com.brunoaseff.geokmp.domain.repository.LocationRepository
import br.com.brunoaseff.geokmp.domain.usecase.FormatCoordinateUseCase
import br.com.brunoaseff.geokmp.ui.screen.GeoDashboardScreen
import br.com.brunoaseff.geokmp.ui.theme.GeoKmpTheme
import br.com.brunoaseff.geokmp.ui.viewmodel.GeoDashboardViewModel

@Composable
fun App(locationRepository: LocationRepository) {
    val viewModel = remember(locationRepository) {
        GeoDashboardViewModel(
            locationRepository = locationRepository,
            formatCoordinate = FormatCoordinateUseCase(),
        )
    }

    DisposableEffect(viewModel) {
        onDispose {
            viewModel.clear()
        }
    }

    GeoKmpTheme {
        GeoDashboardScreen(viewModel = viewModel)
    }
}

