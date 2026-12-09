package dev.mimo.pet.render

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.view.View
import dev.mimo.pet.model.*
import kotlin.math.sin

class DefaultSquareView(context: Context, private val onTap: () -> Unit) : View(context) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private var petState = PetState.IDLE
    private var alphaValue = 1f
    private var phase = 0f
    fun render(state: PetState, opacity: Float) { petState = state; alphaValue = opacity; invalidate() }
    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val scale = if (petState == PetState.HAPPY) 1.03f else 1f
        val side = minOf(width, height) * scale
        val left = (width - side) / 2f
        val top = (height - side) / 2f + if (petState == PetState.IDLE) sin(phase.toDouble()).toFloat() * 2 else 0f
        paint.alpha = (255 * alphaValue).toInt()
        paint.color = DefaultSquareTheme.palette().body.toInt()
        canvas.drawRoundRect(RectF(left, top, left + side, top + side), side * .24f, side * .24f, paint)
        paint.color = DefaultSquareTheme.palette().ink.toInt()
        val eyeY = top + side * .40f
        val eyeR = side * .045f
        if (petState != PetState.SLEEPY) {
            canvas.drawCircle(left + side * .34f, eyeY, eyeR, paint)
            canvas.drawCircle(left + side * .66f, eyeY, eyeR, paint)
        } else {
            paint.strokeWidth = side * .025f
            canvas.drawLine(left + side * .29f, eyeY, left + side * .39f, eyeY, paint)
            canvas.drawLine(left + side * .61f, eyeY, left + side * .71f, eyeY, paint)
        }
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = side * .025f
        val mouthTop = top + side * .52f
        if (petState == PetState.HAPPY) canvas.drawArc(left + side * .34f, mouthTop, left + side * .66f, mouthTop + side * .20f, 15f, 150f, false, paint)
        else canvas.drawLine(left + side * .40f, mouthTop + side * .07f, left + side * .60f, mouthTop + side * .07f, paint)
        paint.style = Paint.Style.FILL
        phase += .08f
    }
    fun tap() = onTap()
}
