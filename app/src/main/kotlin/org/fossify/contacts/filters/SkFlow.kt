/*
 * 白い熊 fork (sk): views side by side that go to a second line where the first is full.
 */
package org.fossify.contacts.filters

import android.annotation.SuppressLint
import android.content.Context
import android.view.View
import android.view.ViewGroup

/** [gap] lies between two views, [lineGap] between two lines; with [atEnd] every line stands at the right. */
@SuppressLint("ViewConstructor")
class SkFlow(context: Context, private val gap: Int, private val lineGap: Int = gap, private val atEnd: Boolean = false) : ViewGroup(context) {
    private fun shown() = (0 until childCount).map { getChildAt(it) }.filter { it.visibility != View.GONE }

    /** The views line by line; they must have been measured. */
    private fun lines(inner: Int): List<List<View>> {
        val out = ArrayList<ArrayList<View>>()
        var x = 0
        for (v in shown()) {
            if (out.isEmpty() || x + v.measuredWidth > inner) { out += ArrayList<View>(); x = 0 }
            out.last() += v
            x += v.measuredWidth + gap
        }
        return out
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val bounded = MeasureSpec.getMode(widthMeasureSpec) != MeasureSpec.UNSPECIFIED
        val inner = if (bounded) maxOf(0, MeasureSpec.getSize(widthMeasureSpec) - paddingLeft - paddingRight) else Int.MAX_VALUE / 2
        val spec = if (bounded) MeasureSpec.makeMeasureSpec(inner, MeasureSpec.AT_MOST) else MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED)
        for (v in shown()) measureChild(v, spec, MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED))
        val lines = lines(inner)
        val wide = lines.maxOfOrNull { l -> l.sumOf { it.measuredWidth } + gap * (l.size - 1) } ?: 0
        val tall = lines.sumOf { l -> l.maxOf { it.measuredHeight } } + lineGap * maxOf(0, lines.size - 1)
        setMeasuredDimension(
            if (MeasureSpec.getMode(widthMeasureSpec) == MeasureSpec.EXACTLY) MeasureSpec.getSize(widthMeasureSpec) else wide + paddingLeft + paddingRight,
            tall + paddingTop + paddingBottom)
    }

    override fun onLayout(changed: Boolean, l: Int, t: Int, r: Int, b: Int) {
        val inner = width - paddingLeft - paddingRight
        var y = paddingTop
        for (line in lines(inner)) {
            val tall = line.maxOf { it.measuredHeight }
            var x = paddingLeft + if (atEnd) maxOf(0, inner - line.sumOf { it.measuredWidth } - gap * (line.size - 1)) else 0
            for (v in line) {
                val top = y + (tall - v.measuredHeight) / 2
                v.layout(x, top, x + v.measuredWidth, top + v.measuredHeight)
                x += v.measuredWidth + gap
            }
            y += tall + lineGap
        }
    }
}
