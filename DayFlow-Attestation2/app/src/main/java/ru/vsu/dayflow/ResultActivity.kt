package ru.vsu.dayflow

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class ResultActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_result)
        applyWindowInsets(findViewById(R.id.resultScroll))

        // Оба способа запуска используют одинаковый ключ extras.
        val message = intent.getStringExtra(EXTRA_MESSAGE)
        findViewById<TextView>(R.id.receivedMessage).text =
            message ?: getString(R.string.no_message)
        findViewById<TextView>(R.id.intentType).setText(
            if (intent.action == ACTION_SHOW_MESSAGE) {
                R.string.implicit_intent
            } else {
                R.string.explicit_intent
            }
        )

        // Закрываем результат: главный экран остаётся в стеке с введённым текстом.
        findViewById<Button>(R.id.backButton).setOnClickListener { finish() }
        // Системная кнопка/жест «Назад» работают стандартным способом.
    }

    companion object {
        const val EXTRA_MESSAGE = "ru.vsu.dayflow.extra.MESSAGE"
        const val ACTION_SHOW_MESSAGE = "ru.vsu.dayflow.action.SHOW_MESSAGE"
    }
}
