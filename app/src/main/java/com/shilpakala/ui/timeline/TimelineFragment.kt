package com.shilpakala.ui.timeline

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.shilpakala.databinding.FragmentTimelineBinding

class TimelineFragment : Fragment() {

    private var _binding: FragmentTimelineBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTimelineBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val steps = listOf(
            TimelineStep(
                1, "Raw Stone Selection",
                "Master artisans travel to quarries in Mahabalipuram, Rajasthan, and Karnataka to hand-select blocks with the right grain, density, and freedom from internal fractures.",
                "https://images.unsplash.com/photo-1590487988256-9ed24133863e?auto=format&fit=crop&w=600&q=80"
            ),
            TimelineStep(
                2, "Quarrying & Transport",
                "Selected blocks are carefully extracted using traditional chisels and wedges — not explosives — to prevent micro-fractures. Each stone is then transported to the workshop.",
                "https://images.unsplash.com/photo-1517373116369-9bdb8cdc9f62?auto=format&fit=crop&w=600&q=80"
            ),
            TimelineStep(
                3, "Rough Shaping",
                "The sculptor marks the iconographic proportions using tālamāna (canonical measurement system). Heavy chisels remove large excess volumes, revealing the rough form within.",
                "https://images.unsplash.com/photo-1582555172866-f73bb12a2ab3?auto=format&fit=crop&w=600&q=80"
            ),
            TimelineStep(
                4, "Primary Carving",
                "Medium-weight tools define the major forms — limbs, torso, face, drapery. This stage can take weeks for complex multi-armed deity sculptures.",
                "https://images.unsplash.com/photo-1599394022918-6c276a5b0b1c?auto=format&fit=crop&w=600&q=80"
            ),
            TimelineStep(
                5, "Fine Detailing",
                "The most skilled phase. Fine steel chisels and rifflers carve jewellery, facial features, flower petals, and inscriptions at millimetre precision.",
                "https://images.unsplash.com/photo-1621319330107-5509e5309489?auto=format&fit=crop&w=600&q=80"
            ),
            TimelineStep(
                6, "Surface Finishing",
                "The surface is refined using progressively finer abrasive stones — from coarse sandstone to fine emery — until the surface is silky smooth.",
                "https://images.unsplash.com/photo-1576013551627-0cc20b96c2a7?auto=format&fit=crop&w=600&q=80"
            ),
            TimelineStep(
                7, "Final Product",
                "The completed sculpture undergoes a ritual consecration (prana pratishtha) blessing by the lead sculptor, then is photographed, documented, and prepared for the collector.",
                "https://images.unsplash.com/photo-1616038242814-a6eac7845d88?auto=format&fit=crop&w=600&q=80"
            )
        )

        binding.recyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerView.adapter = TimelineAdapter(steps)
        binding.recyclerView.setHasFixedSize(true)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
