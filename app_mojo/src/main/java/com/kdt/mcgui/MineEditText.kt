package com.kdt.mcgui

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
        setBackgroundColor(ResourcesCompat.getColor(resources, R.color.background_input, null))
        setPadding(5, 5, 5, 5)
    }
}
