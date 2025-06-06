package com.example.mappccc.ui.search.view

import com.example.mappccc.R
import com.example.mappccc.databinding.ItemSearchResultBinding
import com.example.mappccc.domain.entities.LocationSuggestionDomainEntity
import com.example.mappccc.ui.base.BaseAdapter
import com.example.mappccc.ui.base.BaseViewHolder
import com.example.tachiyomi_clone.utils.view.setOnSafeClickListener

class SearchResultAdapter : BaseAdapter<ItemSearchResultBinding, LocationSuggestionDomainEntity>() {

    override fun getLayoutIdForViewType(viewType: Int): Int = R.layout.item_search_result

    override fun initViewHolder(
        holder: BaseViewHolder<ItemSearchResultBinding>,
        position: Int,
        item: LocationSuggestionDomainEntity?,
    ) {
        super.initViewHolder(holder, position, item)
        holder.binding.tvSearchResultTitle.text = item?.description
    }

    override fun setEventListener(
        holder: BaseViewHolder<ItemSearchResultBinding>,
        position: Int,
        item: LocationSuggestionDomainEntity?,
    ) {
        super.setEventListener(holder, position, item)
        holder.binding.root.setOnSafeClickListener {
            if (item != null) {
                onSelectItemListener?.invoke(item, position)
            }
        }
    }
}