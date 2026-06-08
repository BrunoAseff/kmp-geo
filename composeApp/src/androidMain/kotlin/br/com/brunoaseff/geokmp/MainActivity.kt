package br.com.brunoaseff.geokmp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import br.com.brunoaseff.geokmp.data.location.AndroidLocationRepository

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val locationRepository = AndroidLocationRepository(activity = this)

        setContent {
            App(locationRepository = locationRepository)
        }
    }
}

