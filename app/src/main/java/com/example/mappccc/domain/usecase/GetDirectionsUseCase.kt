package com.example.mappccc.domain.usecase

import com.example.mappccc.data.di.qualifier.IoDispatcher
import com.example.mappccc.data.model.request.DirectionsRequest
import com.example.mappccc.data.repository.home.HomeRepository
import com.example.mappccc.domain.base.BaseUseCase
import com.example.mappccc.domain.usecase.GetDirectionsUseCase.Params
import com.example.mappccc.domain.utilities.PolylineDecoder
import com.example.mappccc.ui.home.model.DirectionsResult
import com.example.mappccc.utils.Logger
import com.example.mappccc.utils.StringUtils.toFormattedDistanceKm
import com.example.mappccc.utils.extentions.TAG
import com.google.android.gms.maps.model.LatLng
import kotlinx.coroutines.CoroutineDispatcher
import javax.inject.Inject

abstract class GetDirectionsUseCase : BaseUseCase<DirectionsResult?, Params> {
    data class Params(
        val origin: LatLng?,
        val destination: LatLng?,
    )
}

class GetDirectionsUseCaseImpl @Inject constructor(
    @IoDispatcher override var dispatcher: CoroutineDispatcher,
    private val homeRepository: HomeRepository,
    private val polylineDecoder: PolylineDecoder,
) : GetDirectionsUseCase() {

    override suspend fun execute(params: Params): DirectionsResult? {
        Logger.d(
            TAG,
            "GetDirectionsUseCase: Fetching directions from ${params.origin} to ${params.destination}",
        )
        val request = DirectionsRequest(
            originLat = params.origin?.latitude.toString(),
            originLng = params.origin?.longitude.toString(),
            destLat = params.destination?.latitude.toString(),
            destLng = params.destination?.longitude.toString(),
        )

        val result = homeRepository.getDirections(request)

        return if (!result.data?.routes.isNullOrEmpty()) {
            val route = result.data.routes.first()
            DirectionsResult(
                routePoints = polylineDecoder.decode(route.polyline?.encodedPolyline.toString()),
                distance = route.distanceMeters?.toFormattedDistanceKm().toString(),
                duration = route.duration.toString(),
            )
        } else {
            null
        }
    }

}