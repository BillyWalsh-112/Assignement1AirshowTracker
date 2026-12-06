package org.setu.AirshowTracker

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import com.google.android.material.textfield.TextInputEditText
import org.setu.AirshowTracker.models.Airshow
import java.util.Calendar
import java.util.Locale
import timber.log.Timber
import android.content.Intent
import android.net.Uri
import android.widget.ImageView
import androidx.activity.result.contract.ActivityResultContracts

// Handles both adding a new airshow and editing an existing one
class AddEditAirshowActivity : AppCompatActivity() {


    // Input field references
    private lateinit var titleInput: TextInputEditText
    private lateinit var descriptionInput: TextInputEditText
    private lateinit var locationInput: TextInputEditText
    private lateinit var dateInput: TextInputEditText
    private lateinit var themeInput: TextInputEditText
    private lateinit var aircraftInput: TextInputEditText

    // Holds the ID if editing an existing airshow, null if creating a new one
    private var editingId: Long? = null

    private lateinit var imagePreview: ImageView
    private var selectedImageUri: Uri? = null

    private lateinit var latInput: TextInputEditText
    private lateinit var lngInput: TextInputEditText

    private var selectedLatitude: Double? = null
    private var selectedLongitude: Double? = null


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_edit_airshow)

        // Set up the toolbar as the app bar
        val toolbar = findViewById<Toolbar>(R.id.toolbarAdd)
        setSupportActionBar(toolbar)

        // Bind all  fields to their XML views
        titleInput = findViewById(R.id.titleInput)
        descriptionInput = findViewById(R.id.descriptionInput)
        locationInput = findViewById(R.id.locationInput)
        dateInput = findViewById(R.id.dateInput)
        themeInput = findViewById(R.id.themeInput)
        aircraftInput = findViewById(R.id.aircraftInput)
        latInput = findViewById(R.id.latInput)
        lngInput = findViewById(R.id.lngInput)

        imagePreview = findViewById(R.id.imageViewAdd)

        // Opens the phone's file picker so the user can choose an image
        val imagePicker =
            registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
                if (uri != null) {
                    try {
                        // Keep permission to read this image after the app restarts
                        contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    } catch (_: SecurityException) { }
                    selectedImageUri = uri
                    imagePreview.setImageURI(uri)
                    Timber.d("Image selected: $uri")
                }
            }

        // Opens the map and receives the chosen location back
        val mapPicker =
            registerForActivityResult(
                ActivityResultContracts.StartActivityForResult()
            ) { result ->
                if (result.resultCode == RESULT_OK) {
                    val data = result.data ?: return@registerForActivityResult
                    selectedLatitude = data.getDoubleExtra("latitude", 0.0)
                    selectedLongitude = data.getDoubleExtra("longitude", 0.0)

                    selectedLatitude?.let {
                        latInput.setText(it.toString())
                    }

                    selectedLongitude?.let {
                        lngInput.setText(it.toString())
                    }
                }
            }

        findViewById<Button>(R.id.buttonLoc).setOnClickListener {
            val intent = Intent(this, MapPickerActivity::class.java)
            // If a location is already entered, open the map there instead of SETU
            val lat = latInput.text.toString().toDoubleOrNull()
            val lng = lngInput.text.toString().toDoubleOrNull()
            if (lat != null && lng != null && (lat != 0.0 || lng != 0.0)) {
                intent.putExtra("latitude", lat).putExtra("longitude", lng)
            }
            mapPicker.launch(intent)
        }

        findViewById<Button>(R.id.imagePickButton).setOnClickListener {
            imagePicker.launch(arrayOf("image/*"))
        }

        val saveButton = findViewById<Button>(R.id.saveButton)

        // Open the date picker when the date field is tapped
        dateInput.setOnClickListener {
            showDatePicker()
        }

        // Check if we're editing (an ID was passed in) or adding (no ID)
        editingId = intent.getLongExtra("id", -1L).takeIf { it != -1L }
        supportActionBar?.title = if (editingId == null) "Add Airshow" else "Edit Airshow"

        // If editing, load the existing airshow's data into the fields
        if (editingId != null) {
            loadExistingAirshow(editingId!!)
        }

        // Save button triggers the create/update logic
        saveButton.setOnClickListener {
            saveAirshow()
        }
    }


    // Shows a calendar dialog and writes the chosen date into the date field
    private fun showDatePicker() {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val datePickerDialog = DatePickerDialog(
            this,
            { _, selectedYear, selectedMonth, selectedDay ->
                val formattedDate = String.format(
                    Locale.getDefault(),
                    "%02d/%02d/%04d",
                    selectedDay,
                    selectedMonth + 1,
                    selectedYear
                )
                dateInput.setText(formattedDate)
            },
            year,
            month,
            day
        )
        datePickerDialog.show()
    }


    // Inflates the toolbar menu (contains the Cancel action)
    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_airshow, menu)
        return super.onCreateOptionsMenu(menu)
    }


    // Handles the Cancel button tap — closes the screen without saving
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.item_cancel -> {
                finish()
            }
        }
        return super.onOptionsItemSelected(item)
    }


    // Loads an existing airshow's data into the input fields (edit mode)
    private fun loadExistingAirshow(id: Long) {
        val airshow = AppData.airshows.findOne(id)

        // If the airshow doesn't exist, close the screen
        if (airshow == null) {
            Toast.makeText(this, "Airshow not found", Toast.LENGTH_SHORT).show()
            finish()
            return
        }


        // Populate the fields with the existing data
        titleInput.setText(airshow.title)
        descriptionInput.setText(airshow.description)
        locationInput.setText(airshow.location)
        dateInput.setText(airshow.date)
        themeInput.setText(airshow.theme)
        aircraftInput.setText(airshow.aircraft)
        latInput.setText(airshow.lat.toString())
        lngInput.setText(airshow.lng.toString())

        selectedImageUri = airshow.imageUri?.let { Uri.parse(it) }
        if (selectedImageUri != null) {
            imagePreview.setImageURI(selectedImageUri)
        }
    }


    // Reads input fields and either creates a new airshow or updates the existing one
    private fun saveAirshow() {
        val title = titleInput.text.toString().trim()
        val description = descriptionInput.text.toString().trim()
        val location = locationInput.text.toString().trim()
        val date = dateInput.text.toString().trim()
        val theme = themeInput.text.toString().trim()
        val aircraft = aircraftInput.text.toString().trim()
        val lat = latInput.text.toString().toDoubleOrNull() ?: 0.0
        val lng = lngInput.text.toString().toDoubleOrNull() ?: 0.0

        // UI check: title is required
        if (title.isEmpty()) {
            titleInput.error = "Title is required"
            return
        }

        try {
            if (editingId == null) {
                // Create mode — add a new airshow to the store
                AppData.airshows.create(
                    Airshow(
                        title = title,
                        description = description,
                        location = location,
                        date = date,
                        theme = theme,
                        aircraft = aircraft,
                        imageUri = selectedImageUri?.toString(),
                        lat = lat,
                        lng = lng
                    )
                )
                Timber.i("Created airshow: $title")
                Toast.makeText(this, "Airshow created", Toast.LENGTH_SHORT).show()
            } else {
                // Edit mode — update the existing airshow in the store
                AppData.airshows.update(
                    Airshow(
                        id = editingId!!,
                        title = title,
                        description = description,
                        location = location,
                        date = date,
                        theme = theme,
                        aircraft = aircraft,
                        imageUri = selectedImageUri?.toString(),
                        lat = lat,
                        lng = lng
                    )
                )
                Timber.i("Updated airshow id=$editingId")
                Toast.makeText(this, "Airshow updated", Toast.LENGTH_SHORT).show()
            }
        } catch (e: IllegalArgumentException) {
            // Model validation failed — show the reason and stay on the screen
            Timber.w("Validation failed: ${e.message}")
            Toast.makeText(this, e.message ?: "Please check the entered values.", Toast.LENGTH_LONG).show()
            return
        }
        finish()
    }
}
