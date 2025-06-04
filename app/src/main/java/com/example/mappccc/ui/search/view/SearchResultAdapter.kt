package com.example.mappccc.ui.search.view

import com.example.mappccc.R
import com.example.mappccc.databinding.ItemSearchResultBinding
import com.example.mappccc.ui.base.BaseAdapter
import com.example.mappccc.ui.base.BaseViewHolder

class SearchResultAdapter : BaseAdapter<ItemSearchResultBinding, String>() {

    override fun getLayoutIdForViewType(viewType: Int): Int = R.layout.item_search_result

    override fun initViewHolder(
        holder: BaseViewHolder<ItemSearchResultBinding>,
        position: Int,
        item: String?
    ) {
        super.initViewHolder(holder, position, item)
        holder.binding.tvSearchResultTitle.text = item
    }

    override fun setEventListener(
        holder: BaseViewHolder<ItemSearchResultBinding>,
        position: Int,
        item: String?
    ) {
        super.setEventListener(holder, position, item)
        holder.binding.root.setOnClickListener {
            onSelectItemListener?.invoke(item ?: "", position)
        }
    }
}