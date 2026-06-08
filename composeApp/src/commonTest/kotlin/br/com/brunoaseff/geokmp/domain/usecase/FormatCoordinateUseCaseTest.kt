package br.com.brunoaseff.geokmp.domain.usecase

import br.com.brunoaseff.geokmp.domain.model.GeoCoordinate
import kotlin.test.Test
import kotlin.test.assertEquals

class FormatCoordinateUseCaseTest {
    private val useCase = FormatCoordinateUseCase()

    @Test
    fun `formats latitude with hemisphere`() {
        val result = useCase.formatLatitude(GeoCoordinate(latitude = -27.595377, longitude = 0.0))

        assertEquals("27.595377° S", result)
    }

    @Test
    fun `formats longitude with hemisphere`() {
        val result = useCase.formatLongitude(GeoCoordinate(latitude = 0.0, longitude = -48.548050))

        assertEquals("48.548050° W", result)
    }

    @Test
    fun `uses placeholder when coordinate is missing`() {
        assertEquals("--", useCase.formatLatitude(null))
        assertEquals("--", useCase.formatLongitude(null))
    }
}

