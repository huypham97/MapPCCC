package com.example.mappccc.domain.usecase

import com.example.mappccc.data.di.qualifier.IoDispatcher
import com.example.mappccc.data.repository.navigation.NavigationRepository
import com.example.mappccc.domain.base.BaseUseCase
import com.example.mappccc.domain.model.Location
import com.example.mappccc.domain.model.Route
import kotlinx.coroutines.CoroutineDispatcher
import javax.inject.Inject

/**
 * Use case for starting navigation to a destination
 */
interface StartNavigationToLocationUseCase : BaseUseCase<Route, StartNavigationToLocationUseCase.Params> {
    data class Params(val destination: Location)
}

class StartNavigationToLocationUseCaseImpl @Inject constructor(
    @IoDispatcher override var dispatcher: CoroutineDispatcher,
    private val navigationRepository: NavigationRepository,
    private val getDirectionsUseCase: GetDirectionsUseCase
) : StartNavigationToLocationUseCase {
    
    override suspend fun execute(params: StartNavigationToLocationUseCase.Params): Route {
        // Get current location
        val currentLocation = navigationRepository.getCurrentLocation()
        
        // Calculate route
        val route = getDirectionsUseCase.execute(
            GetDirectionsUseCase.Params(currentLocation, params.destination)
        )
        
        // Start navigation
        navigationRepository.startNavigation(route)
        
        return route
    }
}