package com.example.prog7313_poe_part2

import android.Manifest
import android.app.AlertDialog
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
class AddExpense : AppCompatActivity() {

    //Views
    private lateinit var dateInput: EditText
    private lateinit var startTimeInput: EditText
    private lateinit var endTimeInput: EditText
    private lateinit var descriptionInput: EditText
    private lateinit var categorySpinner: Spinner
    private lateinit var amountInput: EditText
    private lateinit var photoPreview: ImageView
    private lateinit var attachPhotoBtn: Button
    private lateinit var saveBtn: Button

    //Photo state
    private var selectedPhotoUri: Uri? = null
    private var cameraImageUri: Uri? = null

    //Category list
    private val categoryNames = mutableListOf<String>()

    //Activity-result launchers
    private val galleryLauncher =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
            uri?.let {
                selectedPhotoUri = it
                photoPreview.setImageURI(it)
                photoPreview.visibility = View.VISIBLE
            }
        }

    private val cameraLauncher =
        registerForActivityResult(ActivityResultContracts.TakePicture()) { success: Boolean ->
            if (success) {
                selectedPhotoUri = cameraImageUri
                photoPreview.setImageURI(cameraImageUri)
                photoPreview.visibility = View.VISIBLE
            }
        }

    private val cameraPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted: Boolean ->
            if (granted) {
                launchCamera()
            } else {
                Toast.makeText(this, "Camera permission denied", Toast.LENGTH_SHORT).show()
            }
        }

    //Lifecycle
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_expense)

        bindViews()
        loadCategories()
        setupDatePicker()
        setupTimePickers()
        setupPhotoButton()

        saveBtn.setOnClickListener { validateAndSave() }
    }

    //View binding
    private fun bindViews() {
        dateInput        = findViewById(R.id.expense_date_input)
        startTimeInput   = findViewById(R.id.expense_start_time_input)
        endTimeInput     = findViewById(R.id.expense_end_time_input)
        descriptionInput = findViewById(R.id.expense_description_input)
        categorySpinner  = findViewById(R.id.expense_category_spinner)
        amountInput      = findViewById(R.id.expense_amount_input)
        photoPreview     = findViewById(R.id.expense_photo_preview)
        attachPhotoBtn   = findViewById(R.id.expense_attach_photo_btn)
        saveBtn          = findViewById(R.id.expense_save_btn)
    }

    //Load categories from Room into Spinner
    private fun loadCategories() {
        lifecycleScope.launch {
            val db = AppDatabase.getDatabase(this@AddExpense)
            val cats = db.categoryDao().getAllCategories()
            categoryNames.clear()
            categoryNames.addAll(cats.map { it.name })
            if (categoryNames.isEmpty()) categoryNames.add("No categories yet")

            runOnUiThread {
                val adapter = ArrayAdapter(
                    this@AddExpense,
                    android.R.layout.simple_spinner_item,
                    categoryNames
                )
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                categorySpinner.adapter = adapter
            }
        }
    }

    //Date picker
    private fun setupDatePicker() {
        dateInput.isFocusable = false
        dateInput.setOnClickListener {
            val cal = Calendar.getInstance()
            DatePickerDialog(
                this,
                { _, y: Int, m: Int, d: Int ->
                    dateInput.setText(String.format(Locale.getDefault(), "%04d-%02d-%02d", y, m + 1, d))
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)
            ).show()
        }
    }

    //Time pickers
    private fun setupTimePickers() {
        startTimeInput.isFocusable = false
        endTimeInput.isFocusable   = false
        startTimeInput.setOnClickListener { showTimePicker(startTimeInput) }
        endTimeInput.setOnClickListener   { showTimePicker(endTimeInput)   }
    }

    private fun showTimePicker(target: EditText) {
        val cal = Calendar.getInstance()
        TimePickerDialog(
            this,
            { _, hour: Int, minute: Int ->
                target.setText(String.format(Locale.getDefault(), "%02d:%02d", hour, minute))
            },
            cal.get(Calendar.HOUR_OF_DAY),
            cal.get(Calendar.MINUTE),
            true
        ).show()
    }

    //Photo chooser
    private fun setupPhotoButton() {
        attachPhotoBtn.setOnClickListener {
            val options = arrayOf("Take Photo", "Choose from Gallery")
            AlertDialog.Builder(this)
                .setTitle("Add Photo")
                .setItems(options) { _, which ->
                    when (which) {
                        0 -> checkCameraPermissionAndLaunch()
                        1 -> galleryLauncher.launch("image/*")
                    }
                }
                .show()
        }
    }

    private fun checkCameraPermissionAndLaunch() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
            == PackageManager.PERMISSION_GRANTED
        ) {
            launchCamera()
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    private fun launchCamera() {
        val photoFile = File.createTempFile("expense_photo_", ".jpg", cacheDir)
        cameraImageUri = FileProvider.getUriForFile(
            this,
            "$packageName.fileprovider",
            photoFile
        )
        cameraLauncher.launch(cameraImageUri!!)
    }

    //Validation & save
    private fun validateAndSave() {
        val date        = dateInput.text.toString().trim()
        val startTime   = startTimeInput.text.toString().trim()
        val endTime     = endTimeInput.text.toString().trim()
        val description = descriptionInput.text.toString().trim()
        val amountStr   = amountInput.text.toString().trim()
        val category    = categorySpinner.selectedItem?.toString() ?: ""

        if (date.isEmpty()) {
            dateInput.error = "Date is required"; return
        }
        if (startTime.isEmpty()) {
            startTimeInput.error = "Start time is required"; return
        }
        if (endTime.isEmpty()) {
            endTimeInput.error = "End time is required"; return
        }
        if (description.isEmpty()) {
            descriptionInput.error = "Description is required"; return
        }
        if (amountStr.isEmpty()) {
            amountInput.error = "Amount is required"; return
        }

        val amount = amountStr.toDoubleOrNull()
        if (amount == null || amount <= 0) {
            amountInput.error = "Enter a valid amount greater than 0"; return
        }

        val fmt   = SimpleDateFormat("HH:mm", Locale.getDefault())
        val start = fmt.parse(startTime)
        val end   = fmt.parse(endTime)
        if (start != null && end != null && !end.after(start)) {
            endTimeInput.error = "End time must be after start time"; return
        }

        if (category == "No categories yet") {
            Toast.makeText(this, "Please create a category first", Toast.LENGTH_SHORT).show()
            return
        }

        val expense = Expense(
            date        = date,
            startTime   = startTime,
            endTime     = endTime,
            description = description,
            category    = category,
            amount      = amount,
            photoPath   = selectedPhotoUri?.toString()
        )

        lifecycleScope.launch {
            val db = AppDatabase.getDatabase(this@AddExpense)
            db.expenseDao().insert(expense)
            runOnUiThread {
                Toast.makeText(this@AddExpense, "Expense saved!", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }
}