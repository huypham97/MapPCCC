package com.example.mappccc.ui.common

import android.content.Context
import android.graphics.Rect
import android.util.Log
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.PopupWindow
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.mappccc.databinding.ItemFilterDropdownBinding
import com.example.mappccc.domain.entities.LayerLevel2TypeDomainEntity
import com.example.mappccc.domain.entities.LayerTypeDomainEntity
import com.example.mappccc.ui.home.view.FilterDropdownAdapter

class FilterDropdownHelper(
    private val context: Context,
    private val onItemSelected: (LayerLevel2TypeDomainEntity) -> Unit,
) {

    private var popupWindow: PopupWindow? = null
    private var dropdownAdapter: FilterDropdownAdapter? = null

    var onDropdownShown: (() -> Unit)? = null
    var onDropdownDismissed: (() -> Unit)? = null

    fun showDropdown(
        anchorView: View,
        layerType: LayerTypeDomainEntity
    ) {
        // Dismiss existing dropdown if any
        dismissDropdown()

        val subTypes = when (layerType) {
            is LayerTypeDomainEntity.Organization -> layerType.subTypes
            is LayerTypeDomainEntity.Vehicle -> layerType.subTypes
            is LayerTypeDomainEntity.ManagementObject -> layerType.subTypes
            else -> return // Should not happen for WaterSource and FireHydrant
        }

        if (subTypes.isEmpty()) return

        // Create dropdown layout
        val binding = ItemFilterDropdownBinding.inflate(
            LayoutInflater.from(context),
            null,
            false,
        )

        // Setup RecyclerView
        dropdownAdapter = FilterDropdownAdapter().apply {
            refreshList(subTypes)
            onSelectItemListener = { selectedItem, _ ->
                onItemSelected(selectedItem)
                dismissDropdown()
            }
        }

        binding.rvDropdownItems.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = dropdownAdapter
        }

        // Create PopupWindow
        popupWindow = PopupWindow(
            binding.root,
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT,
            true
        ).apply {
            isOutsideTouchable = true
            isFocusable = true

            // Show dropdown below the anchor view
            setOnDismissListener {
                onDropdownDismissed?.invoke()
                popupWindow = null
                dropdownAdapter = null
            }
            showDropdown(anchorView, this)
        }

        // Trigger callback
        onDropdownShown?.invoke()
    }

    private fun showDropdown(anchorView: View, popup: PopupWindow) {
        val location = IntArray(2)
        anchorView.getLocationOnScreen(location)

        val anchorRect = Rect(
            location[0],
            location[1],
            location[0] + anchorView.width,
            location[1] + anchorView.height
        )

        val contentView = popup.contentView
        contentView.measure(
            View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED),
            View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
        )

        val displayMetrics = context.resources.displayMetrics
        val maxWidth = displayMetrics.widthPixels - 64
        val maxHeight = displayMetrics.heightPixels / 3

        val measuredWidth = contentView.measuredWidth
        val measuredHeight = contentView.measuredHeight

        popup.width = maxOf(600, minOf(measuredWidth, maxWidth)) // Minimum 200dp
        popup.height = if (measuredHeight > 0) minOf(
            measuredHeight,
            maxHeight
        ) else ViewGroup.LayoutParams.WRAP_CONTENT

        val xPos = anchorRect.left
        val yPos = anchorRect.bottom + 16

        Log.d("Dropdown", "Popup size: ${popup.width} x ${popup.height}")
        Log.d("Dropdown", "Measured size: $measuredWidth x $measuredHeight")

        try {
            popup.showAtLocation(anchorView, Gravity.NO_GRAVITY, xPos, yPos)
        } catch (e: Exception) {
            Log.e("Dropdown", "Error showing popup", e)
            popup.showAsDropDown(anchorView, 0, 16)
        }
    }

    fun dismissDropdown() {
        popupWindow?.dismiss()
    }

    fun isDropdownShowing(): Boolean {
        return popupWindow?.isShowing == true
    }

    fun refreshItemStates(isEnabledWithDataChecker: (LayerLevel2TypeDomainEntity) -> Boolean) {
        dropdownAdapter?.apply {
            isSubTypeEnabledWithData = isEnabledWithDataChecker
            refreshItemStates()
        }
    }
}