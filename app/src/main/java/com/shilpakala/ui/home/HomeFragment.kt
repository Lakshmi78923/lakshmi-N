package com.shilpakala.ui.home

import android.content.Intent
import android.graphics.Typeface
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.DecelerateInterpolator
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import com.shilpakala.R
import com.shilpakala.admin.AdminLoginActivity
import com.shilpakala.data.SculptureRepository
import com.shilpakala.databinding.FragmentHomeBinding

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private lateinit var adapter: SculptureAdapter

    private val categories = listOf("All", "Stone", "Wood", "Heritage")
    private var selectedCategory = "All"

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = SculptureAdapter(requireActivity(), SculptureRepository.sculptures)
        binding.recyclerView.layoutManager = GridLayoutManager(requireContext(), 2)
        binding.recyclerView.adapter = adapter
        binding.recyclerView.setHasFixedSize(false)
        binding.recyclerView.isNestedScrollingEnabled = false

        // ── Category chips ─────────────────────────────────────────────
        buildCategoryChips()

        // ── Header animate in ──────────────────────────────────────────
        binding.header.translationY = -30f
        binding.header.alpha = 0f
        binding.header.animate()
            .translationY(0f).alpha(1f)
            .setDuration(380).setInterpolator(DecelerateInterpolator())
            .start()

        // ── Navigation ─────────────────────────────────────────────────
        binding.aboutBtn.setOnClickListener {
            findNavController().navigate(R.id.aboutFragment)
        }

        binding.wishlistHeaderBtn.setOnClickListener {
            findNavController().navigate(R.id.wishlistFragment)
        }

        // ── Admin portal access ─────────────────────────────────────────
        binding.adminBtn.setOnClickListener {
            startActivity(Intent(requireContext(), AdminLoginActivity::class.java))
            requireActivity().overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        }

        // ── Shimmer → content reveal ───────────────────────────────────
        binding.shimmerLayout.startShimmer()
        binding.shimmerLayout.visibility = View.VISIBLE
        binding.contentScroll.visibility = View.GONE

        binding.root.postDelayed({
            if (_binding == null) return@postDelayed
            binding.shimmerLayout.stopShimmer()
            binding.shimmerLayout.animate().alpha(0f).setDuration(300).withEndAction {
                binding.shimmerLayout.visibility = View.GONE
            }.start()

            binding.contentScroll.alpha = 0f
            binding.contentScroll.visibility = View.VISIBLE
            binding.contentScroll.animate().alpha(1f).setDuration(400).start()

            updateCountLabel()
        }, 1400)
    }

    // ── Category chip builder ──────────────────────────────────────────────
    private fun buildCategoryChips() {
        binding.chipsContainer.removeAllViews()
        val ctx = requireContext()

        categories.forEach { cat ->
            val chip = TextView(ctx).apply {
                text = cat
                textSize = 13f
                setPadding(
                    dpToPx(16), dpToPx(8),
                    dpToPx(16), dpToPx(8)
                )
                val params = ViewGroup.MarginLayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
                params.marginEnd = dpToPx(8)
                layoutParams = params
                isClickable = true
                isFocusable = true
                setOnClickListener { onCategorySelected(cat, this) }
            }
            applyCategoryChipStyle(chip, cat == selectedCategory)
            binding.chipsContainer.addView(chip)
        }
    }

    private fun applyCategoryChipStyle(chip: TextView, selected: Boolean) {
        val ctx = chip.context
        if (selected) {
            chip.setBackgroundResource(R.drawable.chip_selected_bg)
            chip.setTextColor(ContextCompat.getColor(ctx, R.color.bg_surface))
            chip.setTypeface(null, Typeface.BOLD)
        } else {
            chip.setBackgroundResource(R.drawable.chip_unselected_bg)
            chip.setTextColor(ContextCompat.getColor(ctx, R.color.accent_primary))
            chip.setTypeface(null, Typeface.NORMAL)
        }
    }

    private fun onCategorySelected(category: String, selectedChip: TextView) {
        selectedCategory = category
        // Restyle all chips
        val count = binding.chipsContainer.childCount
        for (i in 0 until count) {
            val chip = binding.chipsContainer.getChildAt(i) as? TextView ?: continue
            applyCategoryChipStyle(chip, chip === selectedChip)
        }
        // Filter
        val filtered = if (category == "All") SculptureRepository.sculptures
                       else SculptureRepository.sculptures.filter { it.category == category }
        adapter.updateList(filtered)
        updateCountLabel()

        // Animate chip
        selectedChip.animate().scaleX(0.9f).scaleY(0.9f).setDuration(80).withEndAction {
            selectedChip.animate().scaleX(1f).scaleY(1f).setDuration(180).start()
        }.start()
    }

    private fun updateCountLabel() {
        val all = SculptureRepository.sculptures
        val label = if (selectedCategory == "All") "All Products" else "$selectedCategory Sculptures"
        val count = if (selectedCategory == "All") all.size
                    else all.count { it.category == selectedCategory }
        binding.productsCountLabel.text = label
        binding.countText.text = "$count items"
    }

    private fun dpToPx(dp: Int): Int =
        (dp * resources.displayMetrics.density).toInt()

    override fun onResume() {
        super.onResume()
        // Refresh list when returning from admin (items may have changed)
        if (_binding != null) {
            val current = if (selectedCategory == "All") SculptureRepository.sculptures
                          else SculptureRepository.sculptures.filter { it.category == selectedCategory }
            adapter.updateList(current)
            updateCountLabel()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
