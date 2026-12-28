package com.kdt

import android.content.Context
import android.graphics.Typeface
import android.util.AttributeSet
import android.view.View
import android.widget.ImageButton
import android.widget.TextView
import android.widget.ToggleButton
import androidx.constraintlayout.widget.ConstraintLayout
import git.artdeell.mojo.Logger
import git.artdeell.mojo.R

/**
 * A class able to display logs to the user.
 * It has support for the Logger class
 */
class LoggerView : ConstraintLayout {
    private var mLogListener: Logger.eventLogListener? = null
    private lateinit var mLogToggle: ToggleButton
    private lateinit var mScrollView: DefocusableScrollView
    private lateinit var mLogTextView: TextView

    constructor(context: Context) : this(context, null)

    constructor(context: Context, attrs: AttributeSet?) : super(context, attrs) {
        initView()
    }

    override fun setVisibility(visibility: Int) {
        super.setVisibility(visibility)
        // Triggers the log view shown state by default when viewing it
        mLogToggle.isChecked = visibility == VISIBLE
    }

    /**
     * Inflate the layout, and add component behaviors
     */
    private fun initView() {
        inflate(context, R.layout.view_logger, this)
        mLogTextView = findViewById(R.id.content_log_view)
        mLogTextView.typeface = Typeface.MONOSPACE
        // TODO clamp the max text so it doesn't go oob
        mLogTextView.maxLines = Int.MAX_VALUE
        mLogTextView.ellipsize = null
        mLogTextView.visibility = GONE

        // Toggle log visibility
        mLogToggle = findViewById(R.id.content_log_toggle_log)
        mLogToggle.setOnCheckedChangeListener { _, isChecked ->
            mLogTextView.visibility = if (isChecked) VISIBLE else GONE
            if (isChecked) {
                Logger.setLogListener(mLogListener)
            } else {
                mLogTextView.text = ""
                Logger.setLogListener(null) // Makes the JNI code be able to skip expensive logger callbacks
                // NOTE: was tested by rapidly smashing the log on/off button, no sync issues found :)
            }
        }
        mLogToggle.isChecked = false

        // Remove the loggerView from the user View
        val cancelButton: ImageButton = findViewById(R.id.log_view_cancel)
        cancelButton.setOnClickListener { this@LoggerView.visibility = GONE }

        // Set the scroll view
        mScrollView = findViewById(R.id.content_log_scroll)
        mScrollView.setKeepFocusing(true)

        // Set up the autoscroll switch
        val autoscrollToggle: ToggleButton = findViewById(R.id.content_log_toggle_autoscroll)
        autoscrollToggle.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) mScrollView.fullScroll(View.FOCUS_DOWN)
            mScrollView.setKeepFocusing(isChecked)
        }
        autoscrollToggle.isChecked = true

        // Listen to logs
        mLogListener = Logger.eventLogListener { text ->
            if (mLogTextView.visibility != VISIBLE) return@eventLogListener
            post {
                mLogTextView.append("$text\n")
                if (mScrollView.isKeepFocusing()) mScrollView.fullScroll(View.FOCUS_DOWN)
            }
        }
    }
}
