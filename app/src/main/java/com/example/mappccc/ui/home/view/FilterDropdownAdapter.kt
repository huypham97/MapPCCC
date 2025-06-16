package com.example.mappccc.ui.home.view

import android.annotation.SuppressLint
import androidx.core.view.isVisible
import com.example.mappccc.R
import com.example.mappccc.databinding.ItemDropdownOptionBinding
import com.example.mappccc.domain.entities.LayerLevel2TypeDomainEntity
import com.example.mappccc.ui.base.BaseAdapter
import com.example.mappccc.ui.base.BaseViewHolder
import com.example.mappccc.utils.extentions.setOnSafeClickListener

class FilterDropdownAdapter :
    BaseAdapter<ItemDropdownOptionBinding, LayerLevel2TypeDomainEntity>() {

    // Lambda to check the enabled state and data of the subtype
    var isSubTypeEnabledWithData: ((LayerLevel2TypeDomainEntity) -> Boolean)? = null

    override fun getLayoutIdForViewType(viewType: Int): Int = R.layout.item_dropdown_option

    override fun initViewHolder(
        holder: BaseViewHolder<ItemDropdownOptionBinding>,
        position: Int,
        item: LayerLevel2TypeDomainEntity?,
    ) {
        with(holder.binding) {
            item?.let { subType ->
                tvDropdownText.text = subType.displayName

                val isEnabledWithData = isSubTypeEnabledWithData?.invoke(subType) == true
                updateTickVisibility(this, isEnabledWithData)
            }
        }
    }

    override fun setEventListener(
        holder: BaseViewHolder<ItemDropdownOptionBinding>,
        position: Int,
        item: LayerLevel2TypeDomainEntity?
    ) {
        holder.binding.root.setOnSafeClickListener {
            if (item != null) {
                onSelectItemListener?.invoke(item, position)
            }
        }
    }

    private fun updateTickVisibility(binding: ItemDropdownOptionBinding, showTick: Boolean) {
        with(binding) {
            ivTickIcon.isVisible = showTick
        }
    }

    @SuppressLint("NotifyDataSetChanged")
    fun refreshItemStates() {
        notifyDataSetChanged()
    }
}