package com.example.mappccc.domain.usecase

import com.example.mappccc.data.di.qualifier.IoDispatcher
import com.example.mappccc.data.model.request.DirectionsRequest
import com.example.mappccc.data.repository.home.HomeRepository
import com.example.mappccc.domain.base.BaseUseCase
import com.example.mappccc.domain.model.Location
import com.example.mappccc.domain.model.Route
import com.example.mappccc.domain.usecase.GetDirectionsUseCase.Params
import com.example.mappccc.domain.utilities.PolylineDecoder
import com.example.mappccc.utils.Logger
import com.example.mappccc.utils.extentions.TAG
import com.example.mappccc.utils.extentions.orNull
import kotlinx.coroutines.CoroutineDispatcher
import javax.inject.Inject

abstract class GetDirectionsUseCase : BaseUseCase<Route, Params> {
    data class Params(
        val origin: Location,
        val destination: Location,
    )
}

class GetDirectionsUseCaseImpl @Inject constructor(
    @IoDispatcher override var dispatcher: CoroutineDispatcher,
    private val homeRepository: HomeRepository,
    private val polylineDecoder: PolylineDecoder,
) : GetDirectionsUseCase() {

    override suspend fun execute(params: Params): Route {
        Logger.d(
            TAG,
            "GetDirectionsUseCase: Fetching directions from ${params.origin} to ${params.destination}",
        )
        val request = DirectionsRequest(
            originLat = params.origin.latitude.toString(),
            originLng = params.origin.longitude.toString(),
            destLat = params.destination.latitude.toString(),
            destLng = params.destination.longitude.toString(),
        )

        val result = homeRepository.getDirections(request)

        return if (!result.data?.routes.isNullOrEmpty()) {
            val route = result.data.routes.first()
            val durationString = route.duration
            val durationInSeconds = durationString?.removeSuffix("s")?.toLongOrNull()
            return Route(
                points = polylineDecoder.decode(route.polyline?.encodedPolyline.toString())
                    .map { Location(it.latitude, it.longitude) },
                distance = route.distanceMeters?.toDouble().orNull(),
                duration = durationInSeconds.orNull(),
            )
        } else {
            throw Exception("Invalid route data received from service.")
        }
    }

}