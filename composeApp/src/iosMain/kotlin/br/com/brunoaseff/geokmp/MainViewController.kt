package br.com.brunoaseff.geokmp

import androidx.compose.ui.window.ComposeUIViewController
import br.com.brunoaseff.geokmp.data.location.IosLocationRepository

fun MainViewController() = ComposeUIViewController {
    App(locationRepository = IosLocationRepository())
}

