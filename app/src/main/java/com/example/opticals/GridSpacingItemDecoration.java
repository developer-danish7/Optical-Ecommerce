package com.example.opticals;

import android.graphics.Rect;
import android.view.View;

import androidx.recyclerview.widget.RecyclerView;

/**
 * Adds equal spacing between items in a GridLayoutManager
 * Works for both edges and inner spacing
 */
public class GridSpacingItemDecoration extends RecyclerView.ItemDecoration {

    private final int spanCount;   // number of columns
    private final int spacing;     // spacing in pixels
    private final boolean includeEdge;

    public GridSpacingItemDecoration(int spanCount, int spacing, boolean includeEdge) {
        this.spanCount = spanCount;
        this.spacing = spacing;
        this.includeEdge = includeEdge;
    }

    @Override
    public void getItemOffsets(Rect outRect, View view, RecyclerView parent, RecyclerView.State state) {
        int position = parent.getChildAdapterPosition(view); // item position
        if (position == RecyclerView.NO_POSITION) return;

        int column = position % spanCount; // item column

        if (includeEdge) {
            // spacing on left & right
            outRect.left = spacing - column * spacing / spanCount;
            outRect.right = (column + 1) * spacing / spanCount;

            // top edge for first row
            if (position < spanCount) {
                outRect.top = spacing;
            }
            // bottom edge
            outRect.bottom = spacing;
        } else {
            // spacing without edges
            outRect.left = column * spacing / spanCount;
            outRect.right = spacing - (column + 1) * spacing / spanCount;

            if (position >= spanCount) {
                outRect.top = spacing;
            }
        }
    }
}
