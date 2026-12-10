package com.example.campuseats

import android.content.Intent
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.view.LayoutInflater
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdView
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton
import com.google.android.material.materialswitch.MaterialSwitch


class MainActivity : AppCompatActivity() {
    private lateinit var adapter: PostAdapter
    private lateinit var countText: TextView
    private lateinit var emptyText: TextView
    private lateinit var adView: AdView
    private var lastPostCount = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if(Model.getUserID().isEmpty()) {
            openLogin()
            return
        }

        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        toolbar.subtitle = Model.getUserEmail()
        toolbar.menu.add("Settings").setOnMenuItemClickListener {
            showSettings()
            true
        }
        toolbar.menu.add("Log out").setOnMenuItemClickListener {
            confirmLogout()
            true
        }
        countText = findViewById(R.id.tvPostCount)
        emptyText = findViewById(R.id.tvEmpty)
        adapter = PostAdapter(emptyList())
        val recycler = findViewById<RecyclerView>(R.id.rvPosts)
        recycler.layoutManager = LinearLayoutManager(this)
        recycler.adapter = adapter

        findViewById<ExtendedFloatingActionButton>(R.id.fabNewPost).setOnClickListener {
            startActivity(Intent(this, PostActivity::class.java))
        }

        adView = findViewById(R.id.adView)
        adView.loadAd(AdRequest.Builder().build())
    }

    override fun onStart() {
        super.onStart()
        if(Model.getUserID().isEmpty()) return
        Model.listenToPosts(
            onChange = {posts -> showPosts(posts)},
            onError = {message ->
                Toast.makeText(this,"Failed to load spots: $message", Toast.LENGTH_LONG).show()
            }
        )
    }

    override fun onStop() {
        super.onStop()
        Model.stopListeningToPosts()
    }

    override fun onResume() {
        super.onResume()
        if(::adView.isInitialized) adView.resume()
    }

    override fun onPause() {
        if (::adView.isInitialized) adView.pause()
        super.onPause()
    }

    override fun onDestroy() {
        if (::adView.isInitialized) adView.destroy()
        super.onDestroy()
    }

    private fun showPosts(posts: List<PlacePost>) {
        adapter.updatePosts(posts)
        emptyText.visibility = if(posts.isEmpty()) View.VISIBLE else View.GONE
        countText.text = when(posts.size) {
            0 -> "No places rated yet!"
            1 -> "1 spot rated"
            else -> "${posts.size} spots rated"
        }
        if (lastPostCount >= 0 && posts.size > lastPostCount && Model.isSoundOn()) {
            playNewPostSound()
        }
        lastPostCount = posts.size
    }

    private fun playNewPostSound() {
        val tone = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 75)
        tone.startTone(ToneGenerator.TONE_PROP_ACK, 150)
        Handler(Looper.getMainLooper()).postDelayed({tone.release()}, 300)
    }

    private fun showSettings() {
        val view = LayoutInflater.from(this).inflate(R.layout.dialog_settings, null)
        val darkSetting = view.findViewById<MaterialSwitch>(R.id.switchDarkMode)
        val soundSetting = view.findViewById<MaterialSwitch>(R.id.switchSound)
        darkSetting.isChecked = Model.isDarkMode()
        soundSetting.isChecked = Model.isSoundOn()

        val dialog: AlertDialog = MaterialAlertDialogBuilder(this)
            .setTitle("Settings")
            .setView(view)
            .setPositiveButton("Done", null)
            .create()

        darkSetting.setOnCheckedChangeListener { _, checked ->
            dialog.dismiss()
            Model.setDarkMode(checked)
        }

        soundSetting.setOnCheckedChangeListener { _, checked ->
            Model.setSoundOn(checked)
        }
        dialog.show()
    }

    private fun confirmLogout() {
        MaterialAlertDialogBuilder(this)
            .setTitle("Log out")
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Log out") {_, _ ->
                Model.stopListeningToPosts()
                Model.logout()
                openLogin()
            }
            .show()
    }

    private fun openLogin() {
        startActivity(Intent(this, LoginActivity::class.java))
        finish()
    }
}
