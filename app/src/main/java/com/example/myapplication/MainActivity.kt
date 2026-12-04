package com.example.myapplication

import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlin.random.Random

class MainActivity : AppCompatActivity() {

    private val persons = mutableListOf<Person>()
    private lateinit var adapter: PersonAdapter
    private lateinit var firstNames: Array<String>
    private lateinit var lastNames: Array<String>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        firstNames = resources.getStringArray(R.array.first_names)
        lastNames = resources.getStringArray(R.array.last_names)

        repeat(10) {
            persons.add(generatePerson())
        }

        val recyclerView: RecyclerView = findViewById(R.id.recyclerView)
        recyclerView.layoutManager = LinearLayoutManager(this)
        adapter = PersonAdapter(persons)
        recyclerView.adapter = adapter

        val addButton: Button = findViewById(R.id.addButton)
        addButton.setOnClickListener {
            persons.add(generatePerson())
            adapter.notifyItemInserted(persons.size - 1)
            recyclerView.scrollToPosition(persons.size - 1)
        }
    }

    private fun generatePerson(): Person {
        val firstName = firstNames[Random.nextInt(firstNames.size)]
        val lastName = lastNames[Random.nextInt(lastNames.size)]
        return Person(firstName, lastName)
    }
}