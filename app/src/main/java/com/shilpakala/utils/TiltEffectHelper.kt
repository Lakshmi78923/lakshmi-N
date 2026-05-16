package com.shilpakala.utils

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.view.MotionEvent
import android.view.View
import android.view.animation.DecelerateInterpolator
import android.view.animation.OvershootInterpolator

object TiltEffectHelper {

    private const val SCALE_PRESSED = 0.95f
    private const val SCALE_NORMAL = 1.0f
    private const val ELEVATION_PRESSED = 22f
    private const val ELEVATION_NORMAL = 14f
    private const val TILT_MAX_X = 10f    // degrees up/down
    private const val TILT_MAX_Y = 16f    // degrees left/right
    private const val CAMERA_DISTANCE = 15000f

    /**
     * Attaches a premium 3D touch effect to any View.
     *
     * Behaviour:
     *  - ACTION_DOWN  → scale to 0.95, apply initial tilt, elevate
     *  - ACTION_MOVE  → real-time rotationX/Y tracking under finger
     *  - ACTION_UP    → spring-bounce back (OvershootInterpolator)
     *  - ACTION_CANCEL→ reset without overshoot
     *
     * @param view     The view to apply the effect to.
     * @param onClick  Optional click callback fired after the bounce starts.
     */
    fun attach(view: View, onClick: (() -> Unit)? = null) {
        var touchStartX = 0f
        var touchStartY = 0f
        var isClick = false

        view.cameraDistance = CAMERA_DISTANCE

        view.setOnTouchListener { v, event ->
            when (event.action) {

                MotionEvent.ACTION_DOWN -> {
                    touchStartX = event.x
                    touchStartY = event.y
                    isClick = true

                    // Press: scale down + gentle initial tilt
                    v.animate()
                        .scaleX(SCALE_PRESSED)
                        .scaleY(SCALE_PRESSED)
                        .rotationX(3f)
                        .rotationY(-3f)
                        .setDuration(120)
                        .setInterpolator(DecelerateInterpolator())
                        .withStartAction { v.elevation = ELEVATION_PRESSED }
                        .start()
                }

                MotionEvent.ACTION_MOVE -> {
                    val dx = Math.abs(event.x - touchStartX)
                    val dy = Math.abs(event.y - touchStartY)
                    if (dx > 10f || dy > 10f) isClick = false

                    // Real-time tilt following the finger
                    val width = v.width.toFloat()
                    val height = v.height.toFloat()
                    val rotY = ((event.x - width / 2f) / (width / 2f)) * TILT_MAX_Y
                    val rotX = ((height / 2f - event.y) / (height / 2f)) * TILT_MAX_X

                    v.rotationX = rotX
                    v.rotationY = rotY
                    v.scaleX = SCALE_PRESSED
                    v.scaleY = SCALE_PRESSED
                    v.elevation = ELEVATION_PRESSED
                }

                MotionEvent.ACTION_UP -> {
                    bounceBack(v, released = true)
                    if (isClick) {
                        // Fire click slightly after bounce starts for a tactile feel
                        v.postDelayed({ onClick?.invoke() }, 130)
                    }
                }

                MotionEvent.ACTION_CANCEL -> {
                    bounceBack(v, released = false)
                }
            }
            // Return true so we consume the event (prevents double-tap issues)
            true
        }
    }

    private fun bounceBack(view: View, released: Boolean) {
        val rotX = ObjectAnimator.ofFloat(view, "rotationX", 0f)
        val rotY = ObjectAnimator.ofFloat(view, "rotationY", 0f)
        val scaleX = ObjectAnimator.ofFloat(view, "scaleX", SCALE_NORMAL)
        val scaleY = ObjectAnimator.ofFloat(view, "scaleY", SCALE_NORMAL)
        val elev = ObjectAnimator.ofFloat(view, "elevation", ELEVATION_NORMAL)

        AnimatorSet().apply {
            playTogether(rotX, rotY, scaleX, scaleY, elev)
            duration = if (released) 450 else 300
            // Overshoot gives a satisfying "snap" back on release
            interpolator = if (released) OvershootInterpolator(2.2f)
                           else DecelerateInterpolator()
            start()
        }
    }
}
