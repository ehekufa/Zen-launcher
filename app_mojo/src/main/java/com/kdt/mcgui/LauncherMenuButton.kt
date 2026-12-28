package com.kdt.mcgui

import android.content.Context
import android.util.AttributeSet
import android.util.TypedValue
import android.view.Gravity
import fr.spse.extended_view.ExtendedButton
import git.artdeell.mojo.R

class LauncherMenuButton : ExtendedButton {
    constructor(context: Context) : super(context) {
        setSettings()
    }

    constructor(context: Context, attrs: AttributeSet?) : super(context, attrs) {
        setSettings()
    }

    /** Set style stuff */
    private fun setSettings() {
        val res = context.resources

        val padding = res.getDimensionPixelSize(R.dimen._22sdp)
        compoundDrawablePadding = padding
        setPaddingRelative(padding, 0, 0, 0)
        gravity = Gravity.CENTER_VERTICAL

        setTextSize(TypedValue.COMPLEX_UNIT_PX, resources.getDimensionPixelSize(R.dimen._12ssp).toFloat())

        // Set drawable size
        val sizes = extendedViewData.sizeCompounds
        sizes[0] = res.getDimensionPixelSize(R.dimen._30sdp)
        extendedViewData.sizeCompounds = sizes
        postProcessDrawables()
    }
}
