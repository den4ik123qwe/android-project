package com.example.calculator.presentation

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.calculator.R
import com.example.calculator.data.HistoryDatabase
import com.example.calculator.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var drawerLayout: DrawerLayout
    private lateinit var historyAdapter: HistoryAdapter
    private lateinit var viewModel: MainViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val database = HistoryDatabase.getDatabase(this)
        viewModel = MainViewModel(database)

        drawerLayout = binding.drawerLayout
        setupHistoryDrawer()
        setupButtonListeners()
        setupObservers()

        viewModel.loadHistory()
    }

    private fun setupHistoryDrawer() {
        historyAdapter = HistoryAdapter { history ->
            viewModel.loadFromHistory(history.expression, history.result)
            drawerLayout.closeDrawer(GravityCompat.END)
        }

        binding.recyclerViewHistory.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = historyAdapter
        }

        binding.buttonHistory.setOnClickListener {
            drawerLayout.openDrawer(GravityCompat.END)
        }

        binding.buttonClearHistory.setOnClickListener {
            viewModel.clearHistory()
        }
    }

    private fun setupButtonListeners() {
        val buttons = mapOf(
            binding.button0 to "0", binding.button1 to "1", binding.button2 to "2",
            binding.button3 to "3", binding.button4 to "4", binding.button5 to "5",
            binding.button6 to "6", binding.button7 to "7", binding.button8 to "8",
            binding.button9 to "9",
            binding.buttonDot to ".",
            binding.buttonAdd to "+", binding.buttonSubtract to "-",
            binding.buttonMultiply to "*", binding.buttonDivide to "/",
            binding.buttonEquals to "=", binding.buttonClear to "C",
            binding.buttonClearAll to "AC", binding.buttonSign to "+/-",
            binding.buttonPercent to "%"
        )

        buttons.forEach { (button, value) ->
            button.setOnClickListener {
                viewModel.onButtonClick(value)
            }
        }
    }

    private fun setupObservers() {
        viewModel.inputText.observe(this) { input ->
            binding.textInput.text = if (input.isEmpty()) "0" else input
        }

        viewModel.resultText.observe(this) { result ->
            binding.textResult.text = result
        }

        viewModel.historyList.observe(this) { history ->
            historyAdapter.submitList(history)
        }
    }
}