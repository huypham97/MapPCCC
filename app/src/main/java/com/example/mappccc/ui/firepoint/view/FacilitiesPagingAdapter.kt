package com.example.mappccc.ui.firepoint.view

import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import com.example.mappccc.R
import com.example.mappccc.databinding.ItemFacilityBinding
import com.example.mappccc.domain.entities.DestinationNearbyDomainEntity
import com.example.mappccc.ui.base.BasePagingAdapter
import com.example.mappccc.ui.base.BaseViewHolder
import com.example.mappccc.utils.StringUtils.toFormattedDistanceKm
import com.example.tachiyomi_clone.utils.view.setOnSafeClickListener

class FacilitiesPagingAdapter :
    BasePagingAdapter<ItemFacilityBinding, DestinationNearbyDomainEntity>(COMPARATOR) {

    companion object {
        private val COMPARATOR = object : DiffUtil.ItemCallback<DestinationNearbyDomainEntity>() {
            override fun areItemsTheSame(
                oldItem: DestinationNearbyDomainEntity,
                newItem: DestinationNearbyDomainEntity
            ): Boolean {
                return oldItem.property?.name == newItem.property?.name &&
                        oldItem.distanceM == newItem.distanceM
            }

            override fun areContentsTheSame(
                oldItem: DestinationNearbyDomainEntity,
                newItem: DestinationNearbyDomainEntity
            ): Boolean {
                return oldItem == newItem
            }
        }
    }

    override fun getLayoutIdForViewType(viewType: Int): Int = R.layout.item_facility

    override fun initViewHolder(
        holder: BaseViewHolder<ItemFacilityBinding>,
        position: Int,
        item: DestinationNearbyDomainEntity?,
    ) {
        super.initViewHolder(holder, position, item)
        with(holder) {
            binding.tvSearchResultTitle.text = item?.property?.name
            binding.tvNote.text = item?.property?.note.apply {
                binding.tvNote.isVisible = !this.isNullOrEmpty()
            }
            binding.tvDistance.text = item?.distanceM.toFormattedDistanceKm()
        }
    }

    override fun setEventListener(
        holder: BaseViewHolder<ItemFacilityBinding>,
        position: Int,
        item: DestinationNearbyDomainEntity?,
    ) {
        super.setEventListener(holder, position, item)
        holder.binding.root.setOnSafeClickListener {
            if (item != null) {
                onSelectItemListener?.invoke(item, position)
            }
        }
    }
}