package com.example.timezoneconverter

import android.graphics.Canvas
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import java.util.*

class MainActivity : AppCompatActivity() {
    companion object {
        private const val PREFS_NAME = "timezone_prefs"
        private const val KEY_TIME_ZONES = "selected_time_zones"
    }
    private lateinit var recyclerView: RecyclerView
    private lateinit var timeZoneAdapter: TimeZoneAdapter
    private val timeZoneList: MutableList<TimeZone> = mutableListOf()
    private val handler = Handler(Looper.getMainLooper())
    private lateinit var updateTimeRunnable: Runnable

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        recyclerView = findViewById(R.id.recyclerViewTimeZones)
        val fab = findViewById<FloatingActionButton>(R.id.fabAddTimeZone)
        setupRecyclerView()
        loadTimeZones()
        fab.setOnClickListener {
            showAddTimeZoneDialog()
        }
        updateTimeRunnable = object : Runnable {
            override fun run() {
                timeZoneAdapter.notifyDataSetChanged()
                handler.postDelayed(this, 1000)
            }
        }
        setupItemTouchHelper()
    }

    private fun setupRecyclerView() {
        timeZoneAdapter = TimeZoneAdapter(timeZoneList)
        recyclerView.adapter = timeZoneAdapter
        recyclerView.layoutManager = LinearLayoutManager(this)
    }

    private fun loadDefaultTimeZones() {
        timeZoneList.add(TimeZone.getDefault())
        timeZoneList.add(TimeZone.getTimeZone("America/New_York"))
        timeZoneList.add(TimeZone.getTimeZone("Europe/London"))
        timeZoneList.add(TimeZone.getTimeZone("Asia/Tokyo"))

        timeZoneAdapter.notifyDataSetChanged()
    }
    private fun showAddTimeZoneDialog() {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_timezone, null)
        val spinner: Spinner = dialogView.findViewById(R.id.spinnerTimeZones)

        val timeZoneIds = TimeZone.getAvailableIDs().sorted()
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, timeZoneIds)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner.adapter = adapter

        val builder = AlertDialog.Builder(this)
        builder.setTitle("Add Time Zone")
        builder.setView(dialogView)
            .setPositiveButton("Add") { dialog, id ->
                val selectedId = spinner.selectedItem as String
                val newTimeZone = TimeZone.getTimeZone(selectedId)

                if (!timeZoneList.contains(newTimeZone)) {
                    timeZoneList.add(newTimeZone)
                    timeZoneAdapter.notifyItemInserted(timeZoneList.size - 1)
                    saveTimeZones()
                }
            }
            .setNegativeButton("Cancel") { dialog, id ->
            }
        builder.create().show()
    }
    override fun onResume() {
        super.onResume()
        handler.post(updateTimeRunnable)
    }

    override fun onPause() {
        super.onPause()
        handler.removeCallbacks(updateTimeRunnable)
    }
    private fun setupItemTouchHelper() {
        val simpleItemTouchCallback = object : ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT) {
            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean {
                return false
            }

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val position = viewHolder.adapterPosition
                timeZoneList.removeAt(position)
                timeZoneAdapter.notifyItemRemoved(position)
                Toast.makeText(this@MainActivity, "Time Zone Removed", Toast.LENGTH_SHORT).show()
                saveTimeZones()
            }
            override fun onChildDraw(
                c: Canvas,
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                dX: Float,
                dY: Float,
                actionState: Int,
                isCurrentlyActive: Boolean
            ) {
                val itemView = viewHolder.itemView.findViewById<androidx.cardview.widget.CardView>(R.id.card_view)

                if (actionState == ItemTouchHelper.ACTION_STATE_SWIPE) {
                    itemView.translationX = dX
                } else {
                    super.onChildDraw(c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive)
                }
            }
        }

        val itemTouchHelper = ItemTouchHelper(simpleItemTouchCallback)
        itemTouchHelper.attachToRecyclerView(recyclerView)
    }
    private fun saveTimeZones() {
        val prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
        val editor = prefs.edit()
        val timeZoneIds = timeZoneList.map { it.id }.toSet()
        editor.putStringSet(KEY_TIME_ZONES, timeZoneIds)
        editor.apply()
    }

    private fun loadTimeZones() {
        val prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
        val savedTimeZones = prefs.getStringSet(KEY_TIME_ZONES, null)

        if (savedTimeZones != null && savedTimeZones.isNotEmpty()) {
            timeZoneList.clear()
            savedTimeZones.forEach { id ->
                timeZoneList.add(TimeZone.getTimeZone(id))
            }
        } else {
            loadDefaultTimeZones()
        }

        timeZoneAdapter.notifyDataSetChanged()
    }
}