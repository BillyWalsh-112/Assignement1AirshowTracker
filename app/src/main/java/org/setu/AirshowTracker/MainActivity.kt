package org.setu.AirshowTracker

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import timber.log.Timber
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.widget.Toolbar
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import com.google.android.material.navigation.NavigationView


// Home screen — entry point with two buttons: View Airshows and Add Airshow
class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()                                           // Show the splash screen while the app starts
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()                                              // Draw behind system bars for full-screen look
        setContentView(R.layout.activity_main)
        Timber.plant(Timber.DebugTree())
        Timber.i("App started")
        AppData.initialize(this)

        // Push content below the status bar and above the nav bar
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Bind the two buttons on the home screen
        val viewAirshowsButton = findViewById<Button>(R.id.viewAirshowsButton)
        val addAirshowButton = findViewById<Button>(R.id.addAirshowButton)


        // Navigate to the list screen
        viewAirshowsButton.setOnClickListener {
            startActivity(Intent(this, AirshowListActivity::class.java))
        }


        // Navigate to the Add Airshow screen
        addAirshowButton.setOnClickListener {
            startActivity(Intent(this, AddEditAirshowActivity::class.java))
        }

        // Toolbar with a ☰ button that opens the nav drawer
        val toolbar = findViewById<Toolbar>(R.id.toolbarMain)
        setSupportActionBar(toolbar)
        supportActionBar?.title = ""                    // title is already on the screen

        val drawerLayout = findViewById<DrawerLayout>(R.id.drawerLayout)
        val toggle = ActionBarDrawerToggle(
            this, drawerLayout, toolbar,
            R.string.drawer_open, R.string.drawer_close
        )
        drawerLayout.addDrawerListener(toggle)
        toggle.syncState()                              // draws the ☰ icon

        // Handle taps on drawer items
        findViewById<NavigationView>(R.id.navView).setNavigationItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_add -> startActivity(Intent(this, AddEditAirshowActivity::class.java))
                R.id.nav_list -> startActivity(Intent(this, AirshowListActivity::class.java))
                R.id.nav_map -> startActivity(
                    Intent(this, MapPickerActivity::class.java).putExtra("viewOnly", true)  // just view airshows, no picking
                )
            }
            drawerLayout.closeDrawer(GravityCompat.START)   // slide it shut after a tap
            true
        }
    }
}
