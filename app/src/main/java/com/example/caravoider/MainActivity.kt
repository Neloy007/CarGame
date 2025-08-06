package com.example.caravoider

import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var gameView: GameView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Get references
        gameView = findViewById(R.id.gameView)
        val leftButton: Button = findViewById(R.id.leftButton)
        val rightButton: Button = findViewById(R.id.rightButton)
        val restartButton: Button = findViewById(R.id.restartButton)

        // Assign restart button to GameView
        gameView.setRestartButton(restartButton)

        // Button actions
        leftButton.setOnClickListener {
            gameView.moveLeft()
        }

        rightButton.setOnClickListener {
            gameView.moveRight()
        }

        restartButton.setOnClickListener {
            gameView.restartGame()
            restartButton.visibility = Button.GONE
        }
    }
}
