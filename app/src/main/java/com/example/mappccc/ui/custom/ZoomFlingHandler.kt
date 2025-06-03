package com.example.mappccc.ui.custom

import android.animation.ValueAnimator
import android.content.Context
import android.util.Log
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import android.view.View
import android.view.animation.DecelerateInterpolator
import androidx.core.view.GestureDetectorCompat
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import kotlin.math.abs

class ZoomFlingHandler(
    private val context: Context,
    private val googleMap: GoogleMap,
    private val minZoom: Float = 6.0f,
    private val maxZoom: Float = 20.0f
) {

    private val TAG = "ZoomFlingHandler"

    // Fling parameters
    private val FLING_DURATION = 800L // Duration of fling animation in milliseconds
    private val MIN_FLING_VELOCITY = 0.5f // Minimum velocity to trigger fling
    private val VELOCITY_DECAY_FACTOR = 0.85f // How much velocity decays each frame
    private val ZOOM_SENSITIVITY = 0.3f // Sensitivity multiplier for zoom changes

    private var lastZoomVelocity = 0f
    private var lastZoomTime = 0L
    private var currentZoomAnimator: ValueAnimator? = null
    private var isZoomFlingActive = false

    // Scale gesture detector for zoom gestures
    private val scaleGestureDetector = ScaleGestureDetector(context, ScaleGestureListener())

    // Simple gesture detector for additional gesture handling
    private val gestureDetector = GestureDetectorCompat(context, GestureListener())

    /**
     * Call this method from your map fragment's onTouch event
     */
    fun handleTouch(event: MotionEvent): Boolean {
        val scaleHandled = scaleGestureDetector.onTouchEvent(event)
        val gestureHandled = gestureDetector.onTouchEvent(event)

        // Handle touch up event to potentially start fling
        if (event.action == MotionEvent.ACTION_UP || event.action == MotionEvent.ACTION_CANCEL) {
            handleTouchUp()
        }

        return scaleHandled || gestureHandled
    }

    private fun handleTouchUp() {
        val currentTime = System.currentTimeMillis()
        val timeDelta = currentTime - lastZoomTime

        // Only start fling if we have recent velocity data and it's significant enough
        if (timeDelta < 100 && abs(lastZoomVelocity) > MIN_FLING_VELOCITY && !isZoomFlingActive) {
            startZoomFling(lastZoomVelocity)
        }
    }

    private fun startZoomFling(initialVelocity: Float) {
        // Cancel any existing animation
        currentZoomAnimator?.cancel()

        isZoomFlingActive = true
        val startZoom = googleMap.cameraPosition.zoom
        val targetZoomChange = initialVelocity * ZOOM_SENSITIVITY
        val targetZoom = (startZoom + targetZoomChange).coerceIn(minZoom, maxZoom)

        Log.d(
            TAG,
            "Starting zoom fling: from $startZoom to $targetZoom (velocity: $initialVelocity)"
        )

        currentZoomAnimator = ValueAnimator.ofFloat(startZoom, targetZoom).apply {
            duration = FLING_DURATION
            interpolator = DecelerateInterpolator()

            addUpdateListener { animator ->
                val currentZoom = animator.animatedValue as Float
                val clampedZoom = currentZoom.coerceIn(minZoom, maxZoom)

                try {
                    googleMap.animateCamera(
                        CameraUpdateFactory.zoomTo(clampedZoom),
                        0, // No duration since we're controlling it with ValueAnimator
                        null
                    )
                } catch (e: Exception) {
                    Log.e(TAG, "Error updating camera during fling", e)
                    cancel()
                }
            }

            addListener(object : android.animation.Animator.AnimatorListener {
                override fun onAnimationStart(animation: android.animation.Animator) {
                    Log.d(TAG, "Zoom fling animation started")
                }

                override fun onAnimationEnd(animation: android.animation.Animator) {
                    isZoomFlingActive = false
                    Log.d(TAG, "Zoom fling animation ended")
                }

                override fun onAnimationCancel(animation: android.animation.Animator) {
                    isZoomFlingActive = false
                    Log.d(TAG, "Zoom fling animation cancelled")
                }

                override fun onAnimationRepeat(animation: android.animation.Animator) {}
            })

            start()
        }
    }

    private inner class ScaleGestureListener : ScaleGestureDetector.SimpleOnScaleGestureListener() {
        private var lastScaleFactor = 1.0f
        private var lastScaleTime = 0L

        override fun onScaleBegin(detector: ScaleGestureDetector): Boolean {
            // Cancel any ongoing fling when user starts new gesture
            currentZoomAnimator?.cancel()
            isZoomFlingActive = false
            lastScaleFactor = detector.scaleFactor
            lastScaleTime = System.currentTimeMillis()
            Log.d(TAG, "Scale gesture began")
            return true
        }

        override fun onScale(detector: ScaleGestureDetector): Boolean {
            val currentTime = System.currentTimeMillis()
            val scaleFactor = detector.scaleFactor
            val timeDelta = currentTime - lastScaleTime

            if (timeDelta > 0) {
                // Calculate zoom velocity based on scale factor change
                val scaleChange = scaleFactor - lastScaleFactor
                val zoomChange =
                    Math.log(scaleFactor.toDouble()).toFloat() * 1.4427f // Convert to zoom levels
                lastZoomVelocity = if (timeDelta > 0) zoomChange / (timeDelta / 1000f) else 0f

                lastScaleFactor = scaleFactor
                lastScaleTime = currentTime

                // Apply immediate zoom
                val currentZoom = googleMap.cameraPosition.zoom
                val newZoom = (currentZoom + zoomChange).coerceIn(minZoom, maxZoom)

                googleMap.animateCamera(CameraUpdateFactory.zoomTo(newZoom), 0, null)
            }

            return true
        }

        override fun onScaleEnd(detector: ScaleGestureDetector) {
            Log.d(TAG, "Scale gesture ended with velocity: $lastZoomVelocity")
            // The fling will be handled in handleTouchUp()
        }
    }

    private inner class GestureListener : GestureDetector.SimpleOnGestureListener() {
        override fun onDown(e: MotionEvent): Boolean {
            // Cancel any ongoing fling when user touches down
            currentZoomAnimator?.cancel()
            isZoomFlingActive = false
            return true
        }

        override fun onFling(
            e1: MotionEvent?,
            e2: MotionEvent,
            velocityX: Float,
            velocityY: Float
        ): Boolean {
            // This handles general fling gestures, but zoom fling is handled separately
            return false
        }
    }

    /**
     * Call this when the fragment/activity is destroyed
     */
    fun cleanup() {
        currentZoomAnimator?.cancel()
        currentZoomAnimator = null
        isZoomFlingActive = false
    }

    /**
     * Check if zoom fling is currently active
     */
    fun isZoomFlingActive(): Boolean = isZoomFlingActive

    /**
     * Manually trigger zoom fling with specified velocity
     */
    fun triggerZoomFling(velocity: Float) {
        if (!isZoomFlingActive) {
            startZoomFling(velocity)
        }
    }

    fun setupWithMap() {
        googleMap.setOnCameraMoveStartedListener { reason ->
            if (reason == GoogleMap.OnCameraMoveStartedListener.REASON_GESTURE) {
                // Cancel any ongoing fling when user starts new gesture
                currentZoomAnimator?.cancel()
                isZoomFlingActive = false
            }
        }

        googleMap.setOnCameraIdleListener {
            // Kiểm tra nếu cần trigger fling ở đây
            handlePotentialFling()
        }
    }

    private fun handlePotentialFling() {
        val currentTime = System.currentTimeMillis()
        val timeDelta = currentTime - lastZoomTime

        if (timeDelta < 150 && abs(lastZoomVelocity) > MIN_FLING_VELOCITY && !isZoomFlingActive) {
            startZoomFling(lastZoomVelocity)
        }
    }
}

// Extension function to easily add zoom fling to any View
fun View.setupZoomFling(
    googleMap: GoogleMap,
    minZoom: Float = 6.0f,
    maxZoom: Float = 20.0f
): ZoomFlingHandler {
    val flingHandler = ZoomFlingHandler(context, googleMap, minZoom, maxZoom)

    setOnTouchListener { _, event ->
        flingHandler.handleTouch(event)
    }

    return flingHandler
}