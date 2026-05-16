package com.shilpakala.admin

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.shilpakala.R
import com.shilpakala.data.Sculpture
import com.shilpakala.data.SculptureRepository
import com.shilpakala.databinding.ActivityAdminEditBinding
import java.io.File
import java.io.FileOutputStream

class AdminEditActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_SCULPTURE_ID = "edit_sculpture_id"
    }

    private lateinit var binding: ActivityAdminEditBinding
    private var editingSculpture: Sculpture? = null
    private var currentImagePath: String = ""

    private val categories = listOf("Stone", "Wood", "Heritage", "Bronze", "Terracotta", "Other")

    // ── Gallery picker ────────────────────────────────────────────────────
    private val galleryLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri ?: return@registerForActivityResult
        val saved = copyImageToAppStorage(uri)
        if (saved != null) {
            currentImagePath = saved
            loadPreview(saved)
        } else {
            Toast.makeText(this, "Failed to save image", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminEditBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupCategoryDropdown()

        // Check if editing existing
        val sculptureId = intent.getStringExtra(EXTRA_SCULPTURE_ID)
        if (sculptureId != null) {
            editingSculpture = SculptureRepository.findById(sculptureId)
            binding.tvFormTitle.text = "Edit Sculpture"
            populateFields(editingSculpture!!)
        }

        // Back button
        binding.btnBack.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        // Gallery pick
        binding.btnPickGallery.setOnClickListener {
            galleryLauncher.launch("image/*")
        }

        // URL mode toggle
        binding.btnUseUrl.setOnClickListener {
            val isVisible = binding.tilImageUrl.visibility == View.VISIBLE
            binding.tilImageUrl.visibility = if (isVisible) View.GONE else View.VISIBLE
            if (!isVisible) binding.etImageUrl.requestFocus()
        }

        // Preview URL on focus change
        binding.etImageUrl.setOnFocusChangeListener { _, hasFocus ->
            if (!hasFocus) {
                val url = binding.etImageUrl.text?.toString()?.trim() ?: ""
                if (url.isNotEmpty()) {
                    currentImagePath = url
                    loadPreview(url)
                }
            }
        }

        // Save
        binding.btnSave.setOnClickListener {
            saveSculpture()
        }
    }

    private fun setupCategoryDropdown() {
        val adapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, categories)
        binding.acvCategory.setAdapter(adapter)
    }

    private fun populateFields(s: Sculpture) {
        binding.etTitle.setText(s.title)
        binding.etPrice.setText(s.price)
        binding.etOrigin.setText(s.origin)
        binding.etMaterial.setText(s.material)
        binding.etDimensions.setText(s.dimensions)
        binding.etProductId.setText(s.productId)
        binding.etDescription.setText(s.description)
        binding.acvCategory.setText(s.category, false)
        currentImagePath = s.imageUrl
        if (s.imageUrl.isNotEmpty()) loadPreview(s.imageUrl)
    }

    private fun loadPreview(path: String) {
        binding.tvPreviewHint.visibility = View.GONE
        Glide.with(this)
            .load(path)
            .centerCrop()
            .placeholder(R.drawable.shimmer_placeholder)
            .into(binding.ivPreview)
    }

    private fun saveSculpture() {
        val title       = binding.etTitle.text?.toString()?.trim() ?: ""
        val price       = binding.etPrice.text?.toString()?.trim() ?: ""
        val origin      = binding.etOrigin.text?.toString()?.trim() ?: ""
        val material    = binding.etMaterial.text?.toString()?.trim() ?: ""
        val dimensions  = binding.etDimensions.text?.toString()?.trim() ?: ""
        val productId   = binding.etProductId.text?.toString()?.trim() ?: ""
        val description = binding.etDescription.text?.toString()?.trim() ?: ""
        val category    = binding.acvCategory.text?.toString()?.trim() ?: ""

        // Validation
        if (title.isEmpty()) {
            binding.etTitle.error = "Title is required"
            binding.etTitle.requestFocus()
            return
        }
        if (price.isEmpty()) {
            binding.etPrice.error = "Price is required"
            binding.etPrice.requestFocus()
            return
        }
        if (origin.isEmpty()) {
            binding.etOrigin.error = "Origin is required"
            binding.etOrigin.requestFocus()
            return
        }
        if (category.isEmpty()) {
            Toast.makeText(this, "Please select a category", Toast.LENGTH_SHORT).show()
            return
        }

        // Also use URL field if no gallery image was chosen
        if (currentImagePath.isEmpty()) {
            val urlText = binding.etImageUrl.text?.toString()?.trim() ?: ""
            if (urlText.isNotEmpty()) currentImagePath = urlText
        }

        val sculpture = Sculpture(
            id          = editingSculpture?.id ?: SculptureRepository.nextId(),
            title       = title,
            description = description,
            productId   = productId.ifEmpty { "SK-${SculptureRepository.nextId().padStart(3,'0')}" },
            imageUrl    = currentImagePath,
            origin      = origin,
            material    = material,
            price       = price,
            dimensions  = dimensions,
            category    = category
        )

        if (editingSculpture != null) {
            SculptureRepository.update(this, sculpture)
            Toast.makeText(this, "✓ Sculpture updated!", Toast.LENGTH_SHORT).show()
        } else {
            SculptureRepository.add(this, sculpture)
            Toast.makeText(this, "✓ Sculpture added!", Toast.LENGTH_SHORT).show()
        }

        finish()
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
    }

    // ── Copy image from gallery to app's private files dir ────────────────
    private fun copyImageToAppStorage(uri: Uri): String? {
        return try {
            val dir = File(filesDir, "admin_images")
            if (!dir.exists()) dir.mkdirs()
            val fileName = "img_${System.currentTimeMillis()}.jpg"
            val dest = File(dir, fileName)
            contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(dest).use { output ->
                    input.copyTo(output)
                }
            }
            dest.absolutePath
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
