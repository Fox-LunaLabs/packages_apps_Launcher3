/*
 * Copyright (C) 2026 Lunaris AOSP
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.android.launcher3.qsb

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.util.AttributeSet
import android.view.View
import android.widget.LinearLayout
import com.android.launcher3.folder.FolderJellyAnimator

class HotseatMusicPillLayout @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : LinearLayout(context, attrs, defStyleAttr) {

    private val pressWave = HotseatMusicPressWave(this)
    private var jellyAnimator: FolderJellyAnimator? = null
    var cornerRadiusPx: Float = 0f

    override fun dispatchDraw(canvas: Canvas) {
        pressWave.dispatchDraw(
            canvas = canvas,
            width = width,
            height = height,
            density = resources.displayMetrics.density,
            cornerRadiusPx = cornerRadiusPx,
        ) { target ->
            super.dispatchDraw(target)
        }
    }

    fun triggerPressWaveFromChild(child: View) {
        if (width <= 0 || height <= 0) return
        var x = child.width / 2f
        var y = child.height / 2f
        var current: View? = child
        while (current != null && current !== this) {
            x += current.left
            y += current.top
            current = current.parent as? View
        }
        pressWave.start(x, y) { captureChildrenSnapshot() }
    }

    fun playClickJelly() {
        val animator = jellyAnimator ?: FolderJellyAnimator(this).also { jellyAnimator = it }
        animator.playOpenJelly(0f, 0f)
    }

    fun cancelPressEffects() {
        pressWave.cancel()
        jellyAnimator?.takeIf { it.isRunning }?.reset()
    }

    // The parent draws the backdrop blur at this view's scaled bounds, so it must redraw too.
    override fun setScaleX(scaleX: Float) {
        if (scaleX == this.scaleX) return
        super.setScaleX(scaleX)
        (parent as? View)?.invalidate()
    }

    override fun setScaleY(scaleY: Float) {
        if (scaleY == this.scaleY) return
        super.setScaleY(scaleY)
        (parent as? View)?.invalidate()
    }

    private fun captureChildrenSnapshot(): Bitmap? {
        if (width <= 0 || height <= 0) return null
        return try {
            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            super.dispatchDraw(canvas)
            bitmap
        } catch (e: Throwable) {
            null
        }
    }

    override fun onDetachedFromWindow() {
        cancelPressEffects()
        super.onDetachedFromWindow()
    }
}
