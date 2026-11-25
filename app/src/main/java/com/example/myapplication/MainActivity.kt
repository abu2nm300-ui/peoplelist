package com.example.myapplication

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider

class MainActivity : AppCompatActivity() {
    lateinit var viewModel: MainViewModel
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val provider = ViewModelProvider(this)
        viewModel = provider.get(MainViewModel::class.java)

        observeViewModel()

        initView()
    }

    private fun observeViewModel() {
        viewModel.counter.observe(this, Observer {
            val textCounter = findViewById<TextView>(R.id.text_counter)
            textCounter.text = it.toString()
        })
    }

    private fun initView() {
        val btnIncrement = findViewById<Button>(R.id.btn_increment)
        btnIncrement.setOnClickListener {
            viewModel.onIncrementClicked()
        }
    }
}