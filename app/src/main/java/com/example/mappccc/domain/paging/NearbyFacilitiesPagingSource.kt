package com.example.mappccc.domain.paging

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.example.mappccc.data.model.request.NearbyLocationsRequest
import com.example.mappccc.data.network.service.HomeService
import com.example.mappccc.domain.entities.DestinationNearbyDomainEntity
import com.example.mappccc.utils.Logger

class NearbyFacilitiesPagingSource(
    private val homeService: HomeService,
    private val latitude: Double,
    private val longitude: Double,
    private val type: Int,
    private val pageSize: Int,
) : PagingSource<Int, DestinationNearbyDomainEntity>() {

    companion object {
        private const val STARTING_PAGE_INDEX = 1
        private const val TAG = "NearbyFacilitiesPagingSource"
    }

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, DestinationNearbyDomainEntity> {
        return try {
            val pageNumber = params.key ?: STARTING_PAGE_INDEX

            val request = NearbyLocationsRequest(
                latitude = latitude,
                longitude = longitude,
                pageSize = pageSize,
                type = type,
                pageNumber = pageNumber,
            )

            Logger.d(TAG, "Loading page: $pageNumber with size: ${params.loadSize}")

            val response = homeService.getNearbyFireSupportLocations(request)
            val facilities = response.toDomain().data.orEmpty()

            Logger.d(TAG, "Loaded ${facilities.size} facilities for page $pageNumber")

            LoadResult.Page(
                data = facilities,
                prevKey = if (pageNumber == STARTING_PAGE_INDEX) null else pageNumber - 1,
                nextKey = if (facilities.isEmpty()) null else pageNumber + 1
            )
        } catch (exception: Exception) {
            Logger.e(TAG, "Error loading facilities: ${exception.message}")
            LoadResult.Error(exception)
        }
    }

    override fun getRefreshKey(state: PagingState<Int, DestinationNearbyDomainEntity>): Int? {
        return state.anchorPosition?.let { anchorPosition ->
            state.closestPageToPosition(anchorPosition)?.prevKey?.plus(1)
                ?: state.closestPageToPosition(anchorPosition)?.nextKey?.minus(1)
        }
    }
}