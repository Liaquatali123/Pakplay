package com.veyraplay.videoplayer.ui.components

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntSize

@Composable
fun GestureOverlay(
    isLocked: Boolean,
    gesturesEnabled: Boolean,
    seekSeconds: Int,
    onSingleTap: () -> Unit,
    onDoubleTapLeft: () -> Unit,
    onDoubleTapRight: () -> Unit,
    onDoubleTapCenter: () -> Unit,
    onBrightnessDelta: (Float) -> Unit, // Brightness
    onVolumeDelta: (Int) -> Unit, // Volume
    onHorizontalSwipeSeek: (Long) -> Unit, // Committed seek delta in Ms on release
    onHorizontalSwipeSeekPreview: (Long?) -> Unit = {}, // Live preview delta in Ms while dragging
    onZoomChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val currentOnSingleTap by rememberUpdatedState(onSingleTap)
    val currentOnDoubleTapLeft by rememberUpdatedState(onDoubleTapLeft)
    val currentOnDoubleTapRight by rememberUpdatedState(onDoubleTapRight)
    val currentOnDoubleTapCenter by rememberUpdatedState(onDoubleTapCenter)
    val currentOnBrightnessDelta by rememberUpdatedState(onBrightnessDelta)
    val currentOnVolumeDelta by rememberUpdatedState(onVolumeDelta)
    val currentOnHorizontalSwipeSeek by rememberUpdatedState(onHorizontalSwipeSeek)
    val currentOnHorizontalSwipeSeekPreview by rememberUpdatedState(onHorizontalSwipeSeekPreview)
    val currentOnZoomChange by rememberUpdatedState(onZoomChange)

    if (isLocked) {
        // When locked, only single tap to show/hide unlock button
        Box(
            modifier = modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTapGestures(onTap = { currentOnSingleTap() })
                }
        )
        return
    }

    var size by remember { mutableStateOf(IntSize.Zero) }
    var currentScale by remember { mutableFloatStateOf(1.0f) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .onSizeChanged { size = it }
            .pointerInput(gesturesEnabled, seekSeconds) {
                detectTapGestures(
                    onTap = { currentOnSingleTap() },
                    onDoubleTap = { offset ->
                        val width = size.width.toFloat()
                        if (width > 0f) {
                            when {
                                offset.x < width * 0.35f -> currentOnDoubleTapLeft()
                                offset.x > width * 0.65f -> currentOnDoubleTapRight()
                                else -> currentOnDoubleTapCenter()
                            }
                        } else {
                            currentOnDoubleTapCenter()
                        }
                    }
                )
            }
            .pointerInput(gesturesEnabled) {
                if (!gesturesEnabled) return@pointerInput
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    var isZooming = false
                    var isDragStarted = false
                    var isHorizontalSeek = false
                    var isVerticalDrag = false
                    var accumulatedY = 0f
                    var accumulatedX = 0f
                    var pendingSeekMs = 0L
                    val touchSlop = viewConfiguration.touchSlop
                    val isLeft = down.position.x < (size.width * 0.5f)

                    try {
                        do {
                            val event = awaitPointerEvent()
                            val changes = event.changes
                            var pressedCount = 0
                            var firstPressedChange = down
                            var foundPressed = false
                            for (i in changes.indices) {
                                val c = changes[i]
                                if (c.pressed) {
                                    if (!foundPressed) {
                                        firstPressedChange = c
                                        foundPressed = true
                                    }
                                    pressedCount++
                                }
                            }

                            if (pressedCount >= 2) {
                                // Two-finger pinch to zoom
                                if (isHorizontalSeek) {
                                    isHorizontalSeek = false
                                    pendingSeekMs = 0L
                                    currentOnHorizontalSwipeSeekPreview(null)
                                }
                                isZooming = true
                                val zoom = event.calculateZoom()
                                if (zoom != 1.0f) {
                                    currentScale = (currentScale * zoom).coerceIn(0.5f, 4.0f)
                                    currentOnZoomChange(currentScale)
                                }
                                for (i in changes.indices) {
                                    changes[i].consume()
                                }
                            } else if (pressedCount == 1 && !isZooming) {
                                val dragDelta = firstPressedChange.positionChange()

                                if (!isDragStarted) {
                                    accumulatedX += dragDelta.x
                                    accumulatedY += dragDelta.y
                                    if (kotlin.math.hypot(accumulatedX, accumulatedY) > touchSlop) {
                                        isDragStarted = true
                                        if (kotlin.math.abs(accumulatedX) > kotlin.math.abs(accumulatedY)) {
                                            isHorizontalSeek = true
                                            pendingSeekMs = 0L
                                        } else {
                                            isVerticalDrag = true
                                            accumulatedY = 0f
                                        }
                                    }
                                } else {
                                    if (isHorizontalSeek && size.width > 0) {
                                        firstPressedChange.consume()
                                        val deltaSec = (dragDelta.x / size.width.toFloat()) * 90f
                                        pendingSeekMs += (deltaSec * 1000f).toLong()
                                        currentOnHorizontalSwipeSeekPreview(pendingSeekMs)
                                    } else if (isVerticalDrag) {
                                        firstPressedChange.consume()
                                        accumulatedY += dragDelta.y
                                        val threshold = 25f
                                        if (kotlin.math.abs(accumulatedY) >= threshold) {
                                            val steps = (accumulatedY / threshold).toInt()
                                            accumulatedY %= threshold
                                            if (isLeft) {
                                                currentOnBrightnessDelta(-steps * 0.05f)
                                            } else {
                                                currentOnVolumeDelta(-steps)
                                            }
                                        }
                                    }
                                }
                            }
                        } while (pressedCount > 0)
                    } finally {
                        if (isHorizontalSeek) {
                            currentOnHorizontalSwipeSeekPreview(null)
                            if (pendingSeekMs != 0L) {
                                currentOnHorizontalSwipeSeek(pendingSeekMs)
                            }
                        }
                    }
                }
            }
    )
}
