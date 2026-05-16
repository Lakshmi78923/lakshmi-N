package com.shilpakala.admin

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import android.view.animation.DecelerateInterpolator
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.shilpakala.data.Sculpture
import com.shilpakala.data.SculptureRepository
import com.shilpakala.databinding.ActivityAdminDashboardBinding
import com.shilpakala.databinding.ItemAdminSculptureBinding

class AdminDashboardActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminDashboardBinding
    private lateinit var adapter: AdminAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Animate in
        binding.root.alpha = 0f
        binding.root.animate().alpha(1f).setDuration(350)
            .setInterpolator(DecelerateInterpolator()).start()

        setupRecyclerView()
        refreshList()

        binding.fabAdd.setOnClickListener {
            openEditScreen(null)
        }

        binding.btnLogout.setOnClickListener {
            finish()
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        }
    }

    override fun onResume() {
        super.onResume()
        refreshList()
    }

    private fun setupRecyclerView() {
        adapter = AdminAdapter(
            onEdit   = { sculpture -> openEditScreen(sculpture) },
            onDelete = { sculpture -> confirmDelete(sculpture) }
        )
        binding.rvAdmin.layoutManager = LinearLayoutManager(this)
        binding.rvAdmin.adapter = adapter
    }

    private fun refreshList() {
        val list = SculptureRepository.sculptures
        adapter.submitList(list.toMutableList())
        binding.tvTotalCount.text = "${list.size} items"
    }

    private fun openEditScreen(sculpture: Sculpture?) {
        val intent = Intent(this, AdminEditActivity::class.java)
        if (sculpture != null) {
            intent.putExtra(AdminEditActivity.EXTRA_SCULPTURE_ID, sculpture.id)
        }
        startActivity(intent)
        overridePendingTransition(android.R.anim.slide_in_left, android.R.anim.slide_out_right)
    }

    private fun confirmDelete(sculpture: Sculpture) {
        AlertDialog.Builder(this, com.google.android.material.R.style.ThemeOverlay_MaterialComponents_Dialog_Alert)
            .setTitle("Delete Sculpture?")
            .setMessage("\"${sculpture.title}\" will be permanently removed from the catalogue.")
            .setPositiveButton("Delete") { _, _ ->
                SculptureRepository.delete(this, sculpture.id)
                refreshList()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    // ── Inner Adapter ──────────────────────────────────────────────────────
    inner class AdminAdapter(
        private val onEdit:   (Sculpture) -> Unit,
        private val onDelete: (Sculpture) -> Unit
    ) : RecyclerView.Adapter<AdminAdapter.VH>() {

        private val items = mutableListOf<Sculpture>()

        fun submitList(list: MutableList<Sculpture>) {
            items.clear()
            items.addAll(list)
            notifyDataSetChanged()
        }

        inner class VH(val b: ItemAdminSculptureBinding) : RecyclerView.ViewHolder(b.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
            val b = ItemAdminSculptureBinding.inflate(
                LayoutInflater.from(parent.context), parent, false
            )
            return VH(b)
        }

        override fun onBindViewHolder(holder: VH, position: Int) {
            val s = items[position]
            val b = holder.b

            b.tvTitle.text    = s.title
            b.tvCategory.text = s.category
            b.tvOrigin.text   = s.origin
            b.tvPrice.text    = s.price

            Glide.with(this@AdminDashboardActivity)
                .load(s.imageUrl)
                .centerCrop()
                .into(b.ivThumb)

            b.btnEdit.setOnClickListener   { onEdit(s) }
            b.btnDelete.setOnClickListener { onDelete(s) }

            // Staggered animation
            b.root.alpha = 0f
            b.root.translationX = 40f
            b.root.animate()
                .alpha(1f).translationX(0f)
                .setDuration(350)
                .setStartDelay((position * 50L).coerceAtMost(500L))
                .setInterpolator(DecelerateInterpolator())
                .start()
        }

        override fun getItemCount() = items.size
    }
}
