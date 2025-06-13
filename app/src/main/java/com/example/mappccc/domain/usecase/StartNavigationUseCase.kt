package com.example.mappccc.domain.usecase

import com.example.mappccc.data.di.qualifier.IoDispatcher
import com.example.mappccc.data.repository.navigation.NavigationRepository
import com.example.mappccc.domain.base.BaseUseCase
import com.example.mappccc.domain.model.Location
import com.example.mappccc.domain.model.Route
import com.google.android.gms.maps.model.LatLng
import kotlinx.coroutines.CoroutineDispatcher
import javax.inject.Inject

interface StartNavigationUseCase : BaseUseCase<Unit, LatLng>

class StartNavigationUseCaseImpl @Inject constructor(
    @IoDispatcher override var dispatcher: CoroutineDispatcher,
    private val navigationRepository: NavigationRepository
) : StartNavigationUseCase {

    override suspend fun execute(params: LatLng) {
        val route = Route(
            points = listOf(Location(params.latitude, params.longitude)),
            distance = 0.0,
            duration = 0L,
        )
        return navigationRepository.startNavigation(route)
    }

}