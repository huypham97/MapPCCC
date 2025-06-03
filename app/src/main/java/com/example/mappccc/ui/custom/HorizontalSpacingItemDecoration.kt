package com.example.mappccc.ui.custom

import android.view.View
import androidx.recyclerview.widget.RecyclerView

class HorizontalSpacingItemDecoration(
    private val itemSpacing: Int,
    private val firstItemStartSpacing: Int,
    private val lastItemEndSpacing: Int
) : RecyclerView.ItemDecoration() {

    override fun getItemOffsets(
        outRect: android.graphics.Rect,
        view: View,
        parent: RecyclerView,
        state: RecyclerView.State
    ) {
        super.getItemOffsets(outRect, view, parent, state)

        val position = parent.getChildAdapterPosition(view)
        val itemCount = parent.adapter?.itemCount ?: 0

        if (position == RecyclerView.NO_POSITION || itemCount == 0) {
            return
        }

        if (position == 0) {
            // Item đầu tiên
            outRect.left = firstItemStartSpacing
        } else {
            outRect.left = itemSpacing / NUMBER_2
        }

        if (position == itemCount - NUMBER_1) {
            // Item cuối cùng
            outRect.right = lastItemEndSpacing
        } else {
            outRect.right = itemSpacing / NUMBER_2
        }

        if (position == 0) {
            outRect.left = firstItemStartSpacing
        }

        if (position < itemCount - NUMBER_1) {
            outRect.right = itemSpacing
        } else {
            outRect.right = lastItemEndSpacing
        }
    }

    companion object {
        private const val NUMBER_2 = 2
        private const val NUMBER_1 = 1
    }
}