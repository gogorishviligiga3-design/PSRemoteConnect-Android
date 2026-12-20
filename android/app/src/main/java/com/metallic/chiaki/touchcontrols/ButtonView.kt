// SPDX-License-Identifier: LicenseRef-AGPL-3.0-only-OpenSSL

package com.metallic.chiaki.touchcontrols

import android.content.Context
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import android.util.AttributeSet
import android.util.Log
import android.view.MotionEvent
import android.view.View
import com.metallic.chiaki.R

class ButtonView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr)
{
    private val haptics = ButtonHaptics(context)

    var buttonPressed = false
        private set(value)
        {
            if (field != value)
            {
                field = value
                if (value) haptics.trigger()
                invalidate()
                buttonPressedCallback?.invoke(value)
            }
        }

    var buttonPressedCallback: ((Boolean) -> Unit)? = null

    private val drawableIdle: Drawable?
    private val drawablePressed: Drawable?

    init
    {
        context.theme.obtainStyledAttributes(
            attrs, R.styleable.ButtonView, 0, 0
        ).apply {
            drawableIdle = getDrawable(R.styleable.ButtonView_drawableIdle)
            drawablePressed = getDrawable(R.styleable.ButtonView_drawablePressed)
            recycle()
        }

        isClickable = true
        isFocusable = false
    }

    override fun onDraw(canvas: Canvas)
    {
        super.onDraw(canvas)
        val drawable = if (buttonPressed) drawablePressed else drawableIdle
        drawable?.setBounds(
            paddingLeft,
            paddingTop,
            width - paddingRight,
            height - paddingBottom
        )
        drawable?.draw(canvas)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean
    {
        Log.d(
            "DualStreamTouch",
            "ButtonView touch: action=${event.actionMasked}, x=${event.x}, y=${event.y}"
        )

        when (event.actionMasked)
        {
            MotionEvent.ACTION_DOWN,
            MotionEvent.ACTION_POINTER_DOWN ->
            {
                buttonPressed = true
                return true
            }

            MotionEvent.ACTION_UP,
            MotionEvent.ACTION_POINTER_UP,
            MotionEvent.ACTION_CANCEL ->
            {
                buttonPressed = false
                return true
            }
        }

        return true
    }
}
