package com.kdt.mcgui

import git.artdeell.mojo.utils.ThemeManager
import android.content.Context
import android.util.AttributeSet
import androidx.core.content.res.ResourcesCompat
import git.artdeell.mojo.R
import androidx.appcompat.widget.AppCompatEditText

class MineEditText : AppCompatEditText {
    constructor(ctx: Context) : super(ctx) {
        initStyle()
    }

    constructor(ctx: Context, attrs: AttributeSet?) : super(ctx, attrs) {
        initStyle()
    }

    fun initStyle() {
        setBackgroundColor(ThemeManager.color(context, R.attr.tc_background_input))
        setPadding(5, 5, 5, 5)
    }
}
