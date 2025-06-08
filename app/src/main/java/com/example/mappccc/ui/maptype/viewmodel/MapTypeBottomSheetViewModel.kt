package com.example.mappccc.ui.maptype.viewmodel

import com.example.mappccc.ui.base.BaseViewModel
import com.google.android.gms.maps.GoogleMap
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

data class MapTypeBottomSheetViewState(
    val mapType: Int = GoogleMap.MAP_TYPE_NORMAL,
)

sealed class MapTypeBottomSheetEvent

@HiltViewModel
class MapTypeBottomSheetViewModel @Inject constructor() :
    BaseViewModel<MapTypeBottomSheetViewState, MapTypeBottomSheetEvent>() {

    override val initialUiState: MapTypeBottomSheetViewState
        get() = MapTypeBottomSheetViewState()

}