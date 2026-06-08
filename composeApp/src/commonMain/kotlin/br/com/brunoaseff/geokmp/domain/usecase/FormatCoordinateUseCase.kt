package br.com.brunoaseff.geokmp.domain.usecase

import br.com.brunoaseff.geokmp.domain.model.GeoCoordinate
import kotlin.math.absoluteValue
import kotlin.math.round

class FormatCoordinateUseCase {
    fun formatLatitude(coordinate: GeoCoordinate?): String = coordinate?.latitude?.toHemisphere(
        positiveHemisphere = "N",
        negativeHemisphere = "S",
    ) ?: placeholder

    fun formatLongitude(coordinate: GeoCoordinate?): String = coordinate?.longitude?.toHemisphere(
        positiveHemisphere = "E",
        negativeHemisphere = "W",
    ) ?: placeholder

    private fun Double.toHemisphere(
        positiveHemisphere: String,
        negativeHemisphere: String,
    ): String {
        val hemisphere = if (this >= 0) positiveHemisphere else negativeHemisphere
        return "${absoluteValue.format(6)}° $hemisphere"
    }

    private fun Double.format(decimals: Int): String {
        val factor = 10.0.pow(decimals)
        val rounded = round(this * factor) / factor
        val parts = rounded.toString().split('.')
        val whole = parts.first()
        val fraction = parts.getOrElse(1) { "" }.padEnd(decimals, '0').take(decimals)
        return "$whole.$fraction"
    }

    companion object {
        private const val placeholder = "--"
    }
}

private fun Double.pow(exponent: Int): Double {
    var result = 1.0
    repeat(exponent) {
        result *= this
    }
    return result
}
