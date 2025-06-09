package com.example.mappccc.domain.usecase

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.example.mappccc.data.di.qualifier.IoDispatcher
import com.example.mappccc.data.network.service.HomeService
import com.example.mappccc.domain.base.BaseUseCase
import com.example.mappccc.domain.entities.DestinationNearbyDomainEntity
import com.example.mappccc.domain.paging.NearbyFacilitiesPagingSource
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

abstract class FetchNearbyFacilitiesUseCase :
    BaseUseCase<Flow<PagingData<DestinationNearbyDomainEntity>>, FetchNearbyFacilitiesUseCase.Params> {
    data class Params(
        val lat: Double,
        val long: Double,
        val type: Int,
        val pageSize: Int = 10,
    )
}

class FetchNearbyFacilitiesUseCaseImpl @Inject constructor(
    @IoDispatcher override var dispatcher: CoroutineDispatcher,
    private val homeService: HomeService,
) : FetchNearbyFacilitiesUseCase() {
    override suspend fun execute(params: Params): Flow<PagingData<DestinationNearbyDomainEntity>> {
        return Pager(
            config = PagingConfig(
                pageSize = params.pageSize,
                enablePlaceholders = false,
            ),
            pagingSourceFactory = {
                NearbyFacilitiesPagingSource(
                    homeService = homeService,
                    latitude = params.lat,
                    longitude = params.long,
                    type = params.type,
                    pageSize = params.pageSize,
                )
            }
        ).flow
    }

}