package com.example.mappccc.ui.base

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.databinding.ViewDataBinding
import androidx.paging.PagingDataAdapter
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView

abstract class BasePagingAdapter<B : ViewDataBinding, E : Any>(
    diffCallback: DiffUtil.ItemCallback<E>
) : PagingDataAdapter<E, BaseViewHolder<B>>(diffCallback) {

    protected lateinit var context: Context

    var onSelectItemListener: ((E, Int) -> Unit)? = null

    override fun onAttachedToRecyclerView(recyclerView: RecyclerView) {
        super.onAttachedToRecyclerView(recyclerView)
        context = recyclerView.context
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BaseViewHolder<B> {
        val layoutInflater: LayoutInflater = LayoutInflater.from(parent.context)
        val binding: B = DataBindingUtil.inflate(
            layoutInflater,
            getLayoutIdForViewType(viewType),
            parent, false
        )
        initView(binding)
        return BaseViewHolder(binding)
    }

    open fun initView(binding: B) {}

    protected abstract fun getLayoutIdForViewType(viewType: Int): Int

    override fun onBindViewHolder(holder: BaseViewHolder<B>, position: Int) {
        val item = getItem(position)
        initViewHolder(holder, position, item)
        setEventListener(holder, position, item)
    }

    protected open fun initViewHolder(
        holder: BaseViewHolder<B>,
        position: Int,
        item: E?,
    ) {
    }

    protected open fun setEventListener(
        holder: BaseViewHolder<B>,
        position: Int,
        item: E?,
    ) {
    }
}