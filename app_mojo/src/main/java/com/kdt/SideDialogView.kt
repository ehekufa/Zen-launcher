package com.kdt

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ObjectAnimator
import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AccelerateDecelerateInterpolator
import android.widget.Button
import android.widget.TextView
import androidx.annotation.LayoutRes
import androidx.annotation.StringRes
import androidx.core.content.res.ResourcesCompat
import git.artdeell.mojo.R

/**
 * The base class for side dialog views
 * A side dialog is a dialog appearing from one side of the screen
 */
abstract class SideDialogView(
    context: Context,
    private val mParent: ViewGroup,
    @LayoutRes private val mLayoutId: Int
) {
    private var mDialogLayout: ViewGroup? = null
    private var mScrollView: DefocusableScrollView? = null

    /** Accessed as fields by Java subclasses */
    @JvmField
    protected var mDialogContent: View? = null

    @JvmField
    protected val mMargin: Int = context.resources.getDimensionPixelOffset(R.dimen._20sdp)
    private var mSideDialogAnimator: ObjectAnimator? = null
    @JvmField
    protected var mDisplaying = false

    /* UI elements */
    private var mStartButton: Button? = null
    private var mEndButton: Button? = null
    private var mTitleTextview: TextView? = null
    private var mTitleDivider: View? = null

    /* Data to store when the UI element has yet to be inflated */
    @StringRes
    private var mStartButtonStringId = 0
    @StringRes
    private var mEndButtonStringId = 0
    @StringRes
    private var mTitleStringId = 0
    private var mStartButtonListener: View.OnClickListener? = null
    private var mEndButtonListener: View.OnClickListener? = null

    open fun setTitle(@StringRes textId: Int) {
        mTitleStringId = textId
        if (mDialogLayout != null) {
            mTitleTextview!!.setText(textId)
            mTitleTextview!!.visibility = View.VISIBLE
            mTitleDivider!!.visibility = View.VISIBLE
        }
    }

    fun setStartButtonListener(@StringRes textId: Int, listener: View.OnClickListener?) {
        mStartButtonStringId = textId
        mStartButtonListener = listener
        if (mDialogLayout != null) setButton(mStartButton!!, textId, listener)
    }

    fun setEndButtonListener(@StringRes textId: Int, listener: View.OnClickListener?) {
        mEndButtonStringId = textId
        mEndButtonListener = listener
        if (mDialogLayout != null) setButton(mEndButton!!, textId, listener)
    }

    private fun setButton(button: Button, @StringRes textId: Int, listener: View.OnClickListener?) {
        button.setText(textId)
        button.setOnClickListener(listener)
        button.visibility = View.VISIBLE
    }

    private fun inflateLayout() {
        if (mDialogLayout != null) {
            Log.w(TAG, "Layout already inflated")
            return
        }

        // Inflate layouts
        val layout = LayoutInflater.from(mParent.context)
            .inflate(R.layout.dialog_side_dialog, mParent, false) as ViewGroup
        mDialogLayout = layout
        val scrollView: DefocusableScrollView = layout.findViewById(R.id.side_dialog_scrollview)
        mScrollView = scrollView
        mStartButton = layout.findViewById(R.id.side_dialog_start_button)
        mEndButton = layout.findViewById(R.id.side_dialog_end_button)
        mTitleTextview = layout.findViewById(R.id.side_dialog_title_textview)
        mTitleDivider = layout.findViewById(R.id.side_dialog_title_divider)

        LayoutInflater.from(mParent.context).inflate(mLayoutId, scrollView, true)
        mDialogContent = scrollView.getChildAt(0)

        // Attach layouts
        mParent.addView(layout)

        val animator = ObjectAnimator.ofFloat(layout, "x", 0f).setDuration(600)
        animator.interpolator = AccelerateDecelerateInterpolator()
        mSideDialogAnimator = animator

        layout.elevation = 10f
        layout.translationZ = 10f

        layout.visibility = View.VISIBLE
        layout.background = ResourcesCompat.getDrawable(
            layout.resources, R.drawable.background_control_editor, null
        )

        // TODO offset better according to view width
        layout.x = -layout.resources.getDimensionPixelOffset(R.dimen._280sdp).toFloat()

        // Set up UI elements
        if (mTitleStringId != 0) setTitle(mTitleStringId)
        if (mStartButtonStringId != 0) setStartButtonListener(mStartButtonStringId, mStartButtonListener)
        if (mEndButtonStringId != 0) setEndButtonListener(mEndButtonStringId, mEndButtonListener)
    }

    /** Destroy the layout, cleanup variables */
    private fun deflateLayout() {
        val layout = mDialogLayout
        if (layout == null) {
            Log.w(TAG, "Layout not inflated")
            return
        }

        val animator = mSideDialogAnimator!!
        animator.removeAllUpdateListeners()
        animator.removeAllListeners()

        mParent.removeView(layout)

        mDialogLayout = null
        mScrollView = null
        mSideDialogAnimator = null
        mDialogContent = null
        mTitleTextview = null
        mTitleDivider = null
        mStartButton = null
        mEndButton = null
    }

    /**
     * Slide the layout into the visible screen area
     */
    fun appear(fromRight: Boolean) {
        if (mDialogLayout == null) {
            inflateLayout()
            onInflate()
        }

        // To avoid UI sizing issue when the dialog is not fully inflated
        onAppear()
        val parent = getParent()
        mScrollView!!.post {
            val layout = mDialogLayout ?: return@post
            val animator = mSideDialogAnimator
                ?: throw RuntimeException("Unexpected side animator state when dialog is inflated")
            if (fromRight) {
                if (!mDisplaying || !isAtRight()) {
                    animator.setFloatValues(
                        parent.width.toFloat(),
                        (parent.width - mScrollView!!.width - mMargin).toFloat()
                    )
                    animator.start()
                    mDisplaying = true
                }
            } else {
                if (!mDisplaying || isAtRight()) {
                    animator.setFloatValues((-layout.width).toFloat(), mMargin.toFloat())
                    animator.start()
                    mDisplaying = true
                }
            }
        }
    }

    protected fun isAtRight(): Boolean {
        val layout = mDialogLayout
            ?: throw RuntimeException("attempted to check dialog position when deflated")
        return layout.x > getParent().width / 2f
    }

    /**
     * Slide out the layout
     * @param destroy Whether the layout should be destroyed after disappearing.
     * Recommended to be true if the layout is not going to be used anymore
     */
    fun disappear(destroy: Boolean) {
        val layout = mDialogLayout
        if (layout == null) {
            Log.w(TAG, "Layout not inflated")
            return
        }

        if (!mDisplaying) {
            if (destroy) {
                onDisappear()
                onDestroy()
                deflateLayout()
            }
            return
        }

        mDisplaying = false
        val animator = mSideDialogAnimator!!
        if (isAtRight()) {
            animator.setFloatValues(
                (getParent().width - layout.width - mMargin).toFloat(),
                getParent().width.toFloat()
            )
        } else {
            animator.setFloatValues(mMargin.toFloat(), (-layout.width).toFloat())
        }

        if (destroy) {
            onDisappear()
            onDestroy()
            animator.addListener(object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator) {
                    deflateLayout()
                }
            })
        }

        animator.start()
    }

    private fun getParent(): ViewGroup = mDialogLayout!!.parent as ViewGroup

    /** @return Whether the dialog is currently displaying */
    fun isDisplaying(): Boolean = mDisplaying

    /**
     * Called when the dialog is inflated, ideal for setting up UI elements bindings
     */
    protected open fun onInflate() {}

    /**
     * Called after the dialog has appeared
     */
    protected open fun onAppear() {}

    /**
     * Called after the dialog has disappeared
     */
    protected open fun onDisappear() {}

    /**
     * Called before the dialog gets destroyed (removing views from parent)
     * Ideal for cleaning up resources
     */
    protected open fun onDestroy() {}

    private companion object {
        const val TAG = "SideDialogView"
    }
}
