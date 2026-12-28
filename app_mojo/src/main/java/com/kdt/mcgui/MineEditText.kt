package com.kdt.mcgui

import android.content.Context
import android.graphics.Color
import android.util.AttributeSet
import androidx.appcompat.widget.AppCompatEditText

class MineEditText : AppCompatEditText {
    constructor(ctx: Context) : super(ctx) {
        initStyle()
    }

    constructor(ctx: Context, attrs: AttributeSet?) : super(ctx, attrs) {
        initStyle()
    }

    fun initStyle() {
        setBackgroundColor(Color.parseColor("#131313"))
        setPadding(5, 5, 5, 5)
    }
}
