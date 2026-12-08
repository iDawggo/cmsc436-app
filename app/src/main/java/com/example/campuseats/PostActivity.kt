package com.example.campuseats

import android.os.Bundle
import android.widget.Button
import android.widget.CalendarView
import android.widget.EditText
import android.widget.RatingBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import java.util.Calendar

class PostActivity : AppCompatActivity(), OnMapReadyCallback, GoogleMap.OnMapClickListener {

    private lateinit var repository: PostRepository

    private lateinit var etPlaceName: EditText
    private lateinit var ratingBar: RatingBar
    private lateinit var etPersonalNotes: EditText
    private lateinit var calendarView: CalendarView
    private lateinit var btnSavePost: Button

    private var googleMap: GoogleMap? = null
    private var selectedLatitude: Double = 38.9897 // Default: UMD College Park
    private var selectedLongitude: Double = -76.9378
    private var selectedDateInMillis: Long = System.currentTimeMillis()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_post)

        repository = PostRepository()

        etPlaceName = findViewById(R.id.etPlaceName)
        ratingBar = findViewById(R.id.ratingBar)
        etPersonalNotes = findViewById(R.id.etPersonalNotes)
        calendarView = findViewById(R.id.calendarView)
        btnSavePost = findViewById(R.id.btnSavePost)

        // Setup Map
        val mapFragment = supportFragmentManager.findFragmentById(R.id.mapFragment) as? SupportMapFragment
        mapFragment?.getMapAsync(this)

        // Setup CalendarView date change listener
        val calendar = Calendar.getInstance()
        calendarView.date = selectedDateInMillis
        calendarView.setOnDateChangeListener { _, year, month, dayOfMonth ->
            calendar.set(year, month, dayOfMonth, 0, 0, 0)
            selectedDateInMillis = calendar.timeInMillis
        }

        // Setup Post Button
        btnSavePost.setOnClickListener {
            val name = etPlaceName.text.toString().trim()
            val rating = ratingBar.rating
            val notes = etPersonalNotes.text.toString().trim()

            if (name.isEmpty()) {
                Toast.makeText(this, "Please enter a food spot name", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Timestamp is the exact time they click the post button
            val postTimestamp = System.currentTimeMillis()

            btnSavePost.isEnabled = false
            repository.savePost(
                name = name,
                latitude = selectedLatitude,
                longitude = selectedLongitude,
                rating = rating,
                personalNotes = notes,
                dateInMillis = postTimestamp,
                onSuccess = {
                    btnSavePost.isEnabled = true
                    Toast.makeText(this, "Spot posted to Firebase successfully!", Toast.LENGTH_SHORT).show()
                    etPlaceName.text.clear()
                    etPersonalNotes.text.clear()
                    ratingBar.rating = 5.0f
                },
                onFailure = { e ->
                    btnSavePost.isEnabled = true
                    Toast.makeText(this, "Failed to post to Firebase: ${e.message}", Toast.LENGTH_LONG).show()
                }
            )
        }
    }

    override fun onMapReady(map: GoogleMap) {
        googleMap = map
        googleMap?.setOnMapClickListener(this)

        val defaultLocation = LatLng(selectedLatitude, selectedLongitude)
        googleMap?.moveCamera(CameraUpdateFactory.newLatLngZoom(defaultLocation, 14f))
        googleMap?.addMarker(MarkerOptions().position(defaultLocation).title("Selected Spot Pin"))
    }

    override fun onMapClick(latLng: LatLng) {
        selectedLatitude = latLng.latitude
        selectedLongitude = latLng.longitude
        googleMap?.clear()
        googleMap?.addMarker(MarkerOptions().position(latLng).title("Selected Spot Pin"))
    }
}
