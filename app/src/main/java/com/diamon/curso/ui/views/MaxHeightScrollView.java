package com.diamon.curso.ui.views;

import android.content.Context;
import android.util.AttributeSet;
import android.view.View;
import android.widget.ScrollView;

/**
 * A ScrollView that never takes the space the terminal below it needs.
 *
 * It wraps its content like a normal wrap_content ScrollView, but is capped at the
 * parent's height minus {@link #RESERVED_DP}, so the log header, progress bar and a
 * usable piece of the log always stay on screen. When the content is taller than the
 * cap (advanced section open, or the on-screen keyboard up) it scrolls instead of
 * being cut off, and ScrollView keeps the focused field in view.
 *
 * Only meaningful as a wrap_content child of a vertical LinearLayout that also holds
 * a weighted sibling: such a parent hands every child the full height as its limit.
 */
public class MaxHeightScrollView extends ScrollView {

    /** Room kept for the terminal: header (~46dp) plus a log of roughly 130dp. */
    private static final int RESERVED_DP = 180;

    public MaxHeightScrollView(Context context) {
        super(context);
    }

    public MaxHeightScrollView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public MaxHeightScrollView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int mode = View.MeasureSpec.getMode(heightMeasureSpec);
        if (mode == View.MeasureSpec.AT_MOST) {
            int reserved = Math.round(RESERVED_DP * getResources().getDisplayMetrics().density);
            int cap = Math.max(0, View.MeasureSpec.getSize(heightMeasureSpec) - reserved);
            heightMeasureSpec = View.MeasureSpec.makeMeasureSpec(cap, View.MeasureSpec.AT_MOST);
        }
        super.onMeasure(widthMeasureSpec, heightMeasureSpec);
    }
}
