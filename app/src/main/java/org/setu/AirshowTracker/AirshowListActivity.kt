package org.setu.AirshowTracker

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import org.setu.AirshowTracker.models.Airshow
import androidx.appcompat.widget.SearchView
import androidx.appcompat.app.AlertDialog
import timber.log.Timber

// Shows all airshows in a list (tap to edit, long-press to delete), plus search/filter
class AirshowListActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: AirshowAdapter

    private lateinit var emptyState: View
    private lateinit var emptyAddButton: Button

    private lateinit var searchView: androidx.appcompat.widget.SearchView


    // pops up the toolbar menu (contains Delete All)
    override fun onCreateOptionsMenu(menu: android.view.Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_airshow_list, menu)
        return super.onCreateOptionsMenu(menu)
    }

    // Handles the Up/Back arrow in the toolbar
    override fun onOptionsItemSelected(item: android.view.MenuItem): Boolean {
        when (item.itemId) {
            android.R.id.home -> {
                finish()
                return true
            }
            R.id.item_delete_all -> {
                deleteAllAirshows()
                return true
            }
        }
        return super.onOptionsItemSelected(item)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_airshow_list)
        // Set up the toolbar with an Up/Back arrow
        val toolbar = findViewById<androidx.appcompat.widget.Toolbar>(R.id.toolbarList)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        // Bind views
        recyclerView = findViewById(R.id.airshowsRecyclerView)
        searchView = findViewById(R.id.searchView)
        // Set up the adapter with a listener for tap and long-press
        adapter = AirshowAdapter(
            airshows = AppData.airshows.findAll(),
            listener = object : AirshowListener {
                override fun onAirshowClick(airshow: Airshow) {
                    editAirshow(airshow)
                }

                override fun onAirshowLongClick(airshow: Airshow): Boolean {
                    deleteAirshow(airshow)
                    return true
                }
            }
        )
        // Connect the RecyclerView to the adapter
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter
        // Empty state shown when there are no airshows
        emptyState = findViewById(R.id.emptyState)
        emptyAddButton = findViewById(R.id.emptyAddButton)
        // Add button in empty state opens the Add screen
        emptyAddButton.setOnClickListener {
            startActivity(Intent(this, AddEditAirshowActivity::class.java))
        }
        // Search/Filter — filters the list by title or location as the user types
        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean = false

            override fun onQueryTextChange(newText: String?): Boolean {
                val query = newText?.lowercase()?.trim() ?: ""
                val all = AppData.airshows.findAll()
                // If query is empty, show all; otherwise filter
                val filtered = if (query.isEmpty()) {
                    all
                } else {
                    all.filter {
                        it.title.lowercase().contains(query) ||
                                it.location.lowercase().contains(query)
                    }
                }

                adapter.updateAirshows(filtered)
                emptyState.visibility = if (filtered.isEmpty()) View.VISIBLE else View.GONE
                return true
            }
        })
    }

    // Refresh the list every time we return to this screen
    override fun onResume() {
        super.onResume()
        if (::adapter.isInitialized) {
            refreshList()
        }
    }


    // Opens the Add/Edit screen in "edit mode" by passing the airshow ID
    private fun editAirshow(airshow: Airshow) {
        val intent = Intent(this, AddEditAirshowActivity::class.java)
        Timber.d("Editing airshow id=${airshow.id}, title=${airshow.title}")
        intent.putExtra("id", airshow.id)
        startActivity(intent)
    }
    // Asks for confirmation, then deletes the airshow and refreshes the list
    private fun deleteAirshow(airshow: Airshow) {
        AlertDialog.Builder(this)
            .setTitle("Delete Airshow")
            .setMessage("Delete \"${airshow.title}\"?")
            .setPositiveButton("Delete") { _, _ ->
                AppData.airshows.delete(airshow.id)
                Timber.i("Deleted airshow id=${airshow.id}")
                refreshList()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    // Asks for confirmation, then deletes every airshow and refreshes the list
    private fun deleteAllAirshows() {
        if (AppData.airshows.findAll().isEmpty()) {
            android.widget.Toast.makeText(this, "No airshows to delete", android.widget.Toast.LENGTH_SHORT).show()
            return
        }

        AlertDialog.Builder(this)
            .setTitle("Delete All Airshows")
            .setMessage("Delete all ${AppData.airshows.findAll().size} airshows? This cannot be undone.")
            .setPositiveButton("Delete All") { _, _ ->
                AppData.airshows.deleteAll()
                Timber.i("Deleted all airshows")
                refreshList()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    // Reloads the list, keeping whatever is typed in the search box
    private fun refreshList() {
        val query = searchView.query?.toString()?.lowercase()?.trim() ?: ""
        val all = AppData.airshows.findAll()
        val list = if (query.isEmpty()) all else all.filter {
            it.title.lowercase().contains(query) || it.location.lowercase().contains(query)
        }
        adapter.updateAirshows(list)
        emptyState.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
    }

}