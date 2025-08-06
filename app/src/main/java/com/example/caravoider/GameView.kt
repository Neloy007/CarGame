package com.example.caravoider

import android.content.Context
import android.graphics.*
import android.os.Handler
import android.util.AttributeSet
import android.util.TypedValue
import android.view.View
import android.widget.Button

class GameView(context: Context, attrs: AttributeSet? = null) : View(context, attrs) {

    private val carSizePx = dpToPx(60f)

    private var playerBitmap = Bitmap.createScaledBitmap(
        BitmapFactory.decodeResource(resources, R.drawable.player_car),
        carSizePx, carSizePx, false
    )

    private var enemyBitmap = Bitmap.createScaledBitmap(
        BitmapFactory.decodeResource(resources, R.drawable.enemy_car),
        carSizePx, carSizePx, false
    )

    private val backgroundBitmap = BitmapFactory.decodeResource(resources, R.drawable.highway_bg)
    private lateinit var scaledBg: Bitmap

    private var playerX = 400f
    private var playerY = 1400f
    private var enemyX = 400f
    private var enemyY = 0f

    private var enemySpeed = 15
    private var score = 0

    private var gameOver = false
    private val handler = Handler()
    private val updateDelay = 30L
    private lateinit var restartButton: Button

    private val scorePaint = Paint().apply {
        color = Color.GREEN

        textSize = 80f
        typeface = Typeface.DEFAULT_BOLD
    }

    private val runnable = object : Runnable {
        override fun run() {
            invalidate()
        }
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        scaledBg = Bitmap.createScaledBitmap(backgroundBitmap, w, h, false)

        // Position player car near bottom-center
        playerX = (w / 2f) - (carSizePx / 2)
        playerY = (h * 0.8f).toFloat()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        // Draw background
        canvas.drawBitmap(scaledBg, 0f, 0f, null)

        // Draw player and enemy cars
        canvas.drawBitmap(playerBitmap, playerX, playerY, null)
        canvas.drawBitmap(enemyBitmap, enemyX, enemyY, null)

        // Move enemy down
        enemyY += enemySpeed

        // If enemy car passes bottom
        if (enemyY > height) {
            enemyY = -carSizePx.toFloat()
            enemyX = listOf(100f, 300f, 500f, 700f).random()


            score++

            // Gradually increase speed every 5 points
            if (score % 5 == 0 && enemySpeed < 40) {
                enemySpeed++
            }
        }

        // Draw score
        canvas.drawText("Score: $score", 50f, 200f, scorePaint)

        // Collision detection
        if (RectF(playerX, playerY, playerX + carSizePx, playerY + carSizePx)
                .intersect(RectF(enemyX, enemyY, enemyX + carSizePx, enemyY + carSizePx))) {
            gameOver = true
        }

        if (!gameOver) {
            handler.postDelayed(runnable, updateDelay)
        } else {
            showRestart()

            val paint = Paint().apply {
                color = Color.WHITE
                textSize = 100f
                textAlign = Paint.Align.CENTER
                typeface = Typeface.DEFAULT_BOLD
            }
            canvas.drawText("GAME OVER", width / 2f, height / 2f, paint)
        }
    }

    fun moveLeft() {
        if (!gameOver) {
            playerX -= 100f
            if (playerX < 0) playerX = 0f
            invalidate()
        }
    }

    fun moveRight() {
        if (!gameOver) {
            playerX += 100f
            if (playerX + carSizePx > width) {
                playerX = (width - carSizePx).toFloat()
            }
            invalidate()
        }
    }

    fun restartGame() {
        playerX = width / 2f - carSizePx / 2
        enemyX = 400f
        enemyY = 0f
        enemySpeed = 15
        score = 0
        gameOver = false
        invalidate()
    }

    private fun showRestart() {
        restartButton.post {
            restartButton.visibility = View.VISIBLE
        }
    }

    fun setRestartButton(button: Button) {
        restartButton = button
    }

    private fun dpToPx(dp: Float): Int {
        return TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP, dp, resources.displayMetrics
        ).toInt()
    }
}
