package com.example.mappccc.ui.home.view

import android.annotation.SuppressLint
import com.example.mappccc.R
import com.example.mappccc.databinding.ItemFilterChipBinding
import com.example.mappccc.domain.entities.LayerTypeDomainEntity
import com.example.mappccc.ui.base.BaseAdapter
import com.example.mappccc.ui.base.BaseViewHolder
import com.example.mappccc.utils.extentions.setOnSafeClickListener

class FilterChipAdapter : BaseAdapter<ItemFilterChipBinding, LayerTypeDomainEntity>() {

    var isLayerEnabledChecker: ((LayerTypeDomainEntity) -> Boolean)? = null

    override fun getLayoutIdForViewType(viewType: Int): Int = R.layout.item_filter_chip

    override fun initViewHolder(
        holder: BaseViewHolder<ItemFilterChipBinding>,
        position: Int,
        item: LayerTypeDomainEntity?,
    ) {
        with(holder.binding) {
            item?.let { layerType ->
                layerType.icon?.let { ivIconChip.setImageResource(it) }
                tvTextChip.text = layerType.title

                val isEnabled = isLayerEnabledChecker?.invoke(layerType) == true
                updateChipState(this, isEnabled)
            }
        }
    }

    override fun setEventListener(
        holder: BaseViewHolder<ItemFilterChipBinding>,
        position: Int,
        item: LayerTypeDomainEntity?,
    ) {
        holder.binding.cardChip.setOnSafeClickListener {
            if (item != null) {
                onSelectItemListener?.invoke(item, position)
            }
        }
    }

    private fun updateChipState(binding: ItemFilterChipBinding, isEnabled: Boolean) {
        with(binding) {
            vBorder.isSelected = isEnabled
        }
    }

    // Method to set the dimmed state for dropdown types
    fun setChipDimmed(holder: BaseViewHolder<*>, isDimmed: Boolean) {
        if (holder.binding !is ItemFilterChipBinding) return
        holder.binding.cardChip.alpha = if (isDimmed) DIM_0_5 else DIM_1
    }

    @SuppressLint("NotifyDataSetChanged")
    fun refreshChipStates() {
        notifyDataSetChanged()
    }

    companion object {
        private const val DIM_0_5 = 0.5f
        private const val DIM_1 = 1.0f
    }
}