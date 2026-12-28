package com.kdt.mcgui

import android.content.Context
import android.util.AttributeSet
import android.util.TypedValue
import androidx.appcompat.widget.AppCompatButton
import androidx.core.content.res.ResourcesCompat
import git.artdeell.mojo.R

class MineButton : AppCompatButton {
    constructor(ctx: Context) : this(ctx, null)

    constructor(ctx: Context, attrs: AttributeSet?) : super(ctx, attrs) {
        initStyle()
    }

    fun initStyle() {
        typeface = ResourcesCompat.getFont(context, R.font.noto_sans_bold)
        background = ResourcesCompat.getDrawable(resources, R.drawable.mine_button_background, null)
        setTextSize(TypedValue.COMPLEX_UNIT_PX, resources.getDimensionPixelSize(R.dimen._13ssp).toFloat())
    }
}
