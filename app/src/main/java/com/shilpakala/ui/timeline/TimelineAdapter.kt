package com.shilpakala.ui.timeline

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.DecelerateInterpolator
import android.view.animation.OvershootInterpolator
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions
import com.shilpakala.R
import com.shilpakala.databinding.ItemTimelineBinding

class TimelineAdapter(private val steps: List<TimelineStep>) :
    RecyclerView.Adapter<TimelineAdapter.ViewHolder>() {

    private val animatedPositions = mutableSetOf<Int>()

    inner class ViewHolder(val binding: ItemTimelineBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemTimelineBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val step = steps[position]
        val b = holder.binding

        b.stepNumber.text = step.stepNumber.toString()
        b.stepTitle.text = step.title
        b.stepDescription.text = step.description

        b.connectorLine.visibility =
            if (position == steps.size - 1) View.INVISIBLE else View.VISIBLE

        Glide.with(holder.itemView.context)
            .load(step.imageUrl)
            .placeholder(R.drawable.shimmer_placeholder)
            .centerCrop()
            .transition(DrawableTransitionOptions.withCrossFade(400))
            .into(b.stepImage)

        // Alternating slide-in with overshoot — once per position
        if (position !in animatedPositions) {
            animatedPositions.add(position)
            val startX = if (position % 2 == 0) -160f else 160f
            val delay = (position * 90L).coerceAtMost(600)

            b.contentCard.translationX = startX
            b.contentCard.alpha = 0f
            b.contentCard.scaleY = 0.94f

            b.contentCard.animate()
                .translationX(0f)
                .alpha(1f)
                .scaleY(1f)
                .setDuration(550)
                .setStartDelay(delay)
                .setInterpolator(DecelerateInterpolator(1.8f))
                .start()

            // Step circle pop animation
            b.stepNumber.scaleX = 0f
            b.stepNumber.scaleY = 0f
            b.stepNumber.animate()
                .scaleX(1f).scaleY(1f)
                .setDuration(400)
                .setStartDelay(delay + 100)
                .setInterpolator(OvershootInterpolator(2.5f))
                .start()
        }
    }

    override fun getItemCount() = steps.size
}
