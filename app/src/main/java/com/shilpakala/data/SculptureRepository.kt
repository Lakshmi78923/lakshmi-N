package com.shilpakala.data

import android.content.Context
import com.shilpakala.admin.AdminPrefs

object SculptureRepository {

    // ── Hardcoded base catalogue (used to seed SharedPreferences on first run) ──
    private val hardcodedSculptures = listOf(
        Sculpture(
            id = "1",
            title = "Nataraja — Dancing Shiva",
            description = "A masterpiece of Chola tradition, this Nataraja captures Lord Shiva's cosmic dance — Ananda Tandava. Carved entirely from black granite sourced from Mahabalipuram quarries, each detail from the ring of fire (prabhamandala) to the demon Apasmara beneath his foot took six months to perfect. A rare collector's piece embodying the infinite cycle of creation, preservation, and destruction.",
            productId = "SK-001",
            imageUrl = "https://images.unsplash.com/photo-1616038242814-a6eac7845d88?auto=format&fit=crop&w=800&q=80",
            origin = "Tamil Nadu",
            material = "Black Granite",
            price = "₹1,85,000",
            dimensions = "24\" × 18\" × 8\"",
            category = "Stone"
        ),
        Sculpture(
            id = "2",
            title = "Ganesha — Lord of Beginnings",
            description = "This exquisite Ganesha idol is hand-carved from a single block of white marble sourced from the Makrana mines of Rajasthan — the same stone used for the Taj Mahal. The intricate scroll-work on the throne and the delicate tusk detail make this a centrepiece worthy of any fine home or temple.",
            productId = "SK-002",
            imageUrl = "https://images.unsplash.com/photo-1562095241-8c6714fd4178?auto=format&fit=crop&w=800&q=80",
            origin = "Rajasthan",
            material = "Makrana Marble",
            price = "₹2,40,000",
            dimensions = "18\" × 12\" × 6\"",
            category = "Stone"
        ),
        Sculpture(
            id = "3",
            title = "Hoysala Bracket Figure",
            description = "Inspired by the UNESCO-recognised Hoysala temples of Belur and Halebidu, this bracket figure depicts a celestial dancer (Madanikā) mid-pose. The interlocking geometric base follows the stellate star pattern unique to Hoysala architecture. Carved in chloritic schist (soapstone) for its silky finish and ease of hyper-detailing.",
            productId = "SK-003",
            imageUrl = "https://images.unsplash.com/photo-1603517208035-7c087f98e8f8?auto=format&fit=crop&w=800&q=80",
            origin = "Karnataka",
            material = "Chloritic Schist",
            price = "₹95,000",
            dimensions = "20\" × 10\" × 6\"",
            category = "Stone"
        ),
        Sculpture(
            id = "4",
            title = "Buddha in Dhyana Mudra",
            description = "A serene depiction of the Gautama Buddha in deep meditation (Dhyana Mudra) seated on a lotus throne. Carved in the Mathura school tradition using spotted red sandstone, this piece radiates calm and contemplation. The urna, ushnisha and elongated earlobes follow strict canonical proportions (tālamāna).",
            productId = "SK-004",
            imageUrl = "https://images.unsplash.com/photo-1545127398-14699f92334b?auto=format&fit=crop&w=800&q=80",
            origin = "Uttar Pradesh",
            material = "Red Sandstone",
            price = "₹1,20,000",
            dimensions = "22\" × 14\" × 10\"",
            category = "Stone"
        ),
        Sculpture(
            id = "5",
            title = "Royal Elephant Pair",
            description = "Majestic twin elephants carved from a single slab of granite, symbolising strength, wisdom and royal prosperity. The caparisoned saddle, tassels and mahout seat are carved in ultra-fine relief. A traditional wedding or housewarming gift for discerning patrons. Available as a pair or individually.",
            productId = "SK-005",
            imageUrl = "https://images.unsplash.com/photo-1581014139041-36773950d24c?auto=format&fit=crop&w=800&q=80",
            origin = "Andhra Pradesh",
            material = "Grey Granite",
            price = "₹3,50,000",
            dimensions = "16\" × 30\" × 12\"",
            category = "Stone"
        ),
        Sculpture(
            id = "6",
            title = "Saraswati — Goddess of Arts",
            description = "Goddess Saraswati playing the veena, her iconic swan at her feet. This Orissan style sculpture, influenced by the Konark Sun Temple tradition, features intricate kīrtimukha (glory-face) motifs along the base. Carved in fine-grained Khondalite stone that reveals a warm honey-gold hue in natural light.",
            productId = "SK-006",
            imageUrl = "https://images.unsplash.com/photo-1569429547051-28257227b454?auto=format&fit=crop&w=800&q=80",
            origin = "Odisha",
            material = "Khondalite Stone",
            price = "₹1,65,000",
            dimensions = "28\" × 12\" × 8\"",
            category = "Stone"
        ),
        Sculpture(
            id = "7",
            title = "Teak Ganesh — Forest Guardian",
            description = "Hand-carved from centuries-old reclaimed teak wood, this Ganesha preserves the natural grain of the wood as part of its beauty. Finished with pure beeswax to highlight depth. No two pieces are identical — each carries the unique signature of the wood's own history. A statement piece for collectors of organic art.",
            productId = "SK-007",
            imageUrl = "https://images.unsplash.com/photo-1582555172866-f73bb12a2ab3?auto=format&fit=crop&w=800&q=80",
            origin = "Kerala",
            material = "Reclaimed Teak Wood",
            price = "₹75,000",
            dimensions = "20\" × 10\" × 8\"",
            category = "Wood"
        ),
        Sculpture(
            id = "8",
            title = "Mahishasuramardini Panel",
            description = "A dramatic relief panel depicting Durga slaying the buffalo demon Mahishasura — one of Hinduism's most powerful iconographic moments. Carved in the Pallava style with multiple arms radiating weapons, set against a flame mandorla. Sandstone aged in natural conditions for an authentic museum-quality patina.",
            productId = "SK-008",
            imageUrl = "https://images.unsplash.com/photo-1590732501004-998f46d98d28?auto=format&fit=crop&w=800&q=80",
            origin = "Tamil Nadu",
            material = "Tanjore Sandstone",
            price = "₹2,20,000",
            dimensions = "30\" × 20\" × 4\"",
            category = "Stone"
        ),
        Sculpture(
            id = "9",
            title = "Yaksha Garden Guardian",
            description = "A Yaksha (nature spirit) standing in tribhanga (triple-flexion) posture, as seen in early Buddhist and Jain art from Sanchi. Carved in buff Chunar sandstone, this figure embodies the fertile, protective energies of the earth. Perfect as a garden centrepiece or for a curated interior with an archaeological aesthetic.",
            productId = "SK-009",
            imageUrl = "https://images.unsplash.com/photo-1542856391-010fb87dcfed?auto=format&fit=crop&w=800&q=80",
            origin = "Madhya Pradesh",
            material = "Chunar Sandstone",
            price = "₹1,10,000",
            dimensions = "36\" × 14\" × 10\"",
            category = "Stone"
        ),
        Sculpture(
            id = "10",
            title = "Sheshanaga — Cosmic Serpent",
            description = "The multi-hooded cosmic serpent Sheshanaga upon which Lord Vishnu reclines in yogic sleep (Anantashayana). This relief sculpture in black granite depicts Sheshanaga's hoods fanned overhead like a regal canopy, each scale individually chiselled. A meditative, deeply spiritual work for collectors of Vaishnava iconography.",
            productId = "SK-010",
            imageUrl = "https://images.unsplash.com/photo-1615966650071-855b15f29ad1?auto=format&fit=crop&w=800&q=80",
            origin = "Karnataka",
            material = "Black Granite",
            price = "₹1,95,000",
            dimensions = "18\" × 36\" × 5\"",
            category = "Stone"
        ),
        Sculpture(
            id = "11",
            title = "Rosewood Peacock",
            description = "An Indian peacock in full display, intricately carved from Indian rosewood (sheesham). The tail feathers are individually carved with eye (ocellus) patterns and finished in natural oils to bring out the deep reddish-brown lustre. A symbol of grace and national pride, ideal as a statement art piece.",
            productId = "SK-011",
            imageUrl = "https://images.unsplash.com/photo-1637680190013-bc7df84d47f9?auto=format&fit=crop&w=800&q=80",
            origin = "Rajasthan",
            material = "Indian Rosewood",
            price = "₹55,000",
            dimensions = "14\" × 24\" × 6\"",
            category = "Wood"
        ),
        Sculpture(
            id = "12",
            title = "Hampi Vittala Pillar",
            description = "A miniature recreation of the legendary musical pillars of the Vittala Temple at Hampi — a UNESCO World Heritage site. Each sub-pillar resonates with a different musical note when tapped. Carved in Deccan granite by master artisans trained in traditional Vijayanagara techniques. Truly one of a kind.",
            productId = "SK-012",
            imageUrl = "https://images.unsplash.com/photo-1600100397608-f0939517595c?auto=format&fit=crop&w=800&q=80",
            origin = "Karnataka",
            material = "Deccan Granite",
            price = "₹4,80,000",
            dimensions = "48\" × 12\" × 12\"",
            category = "Heritage"
        )
    )

    // ── Live mutable list (in-memory) ──────────────────────────────────────
    private val _sculptures = mutableListOf<Sculpture>()

    val sculptures: List<Sculpture> get() = _sculptures.toList()

    // ── Init (call once in MainActivity) ──────────────────────────────────
    fun init(context: Context) {
        if (_sculptures.isNotEmpty()) return          // already initialised
        if (AdminPrefs.isInitialized(context)) {
            _sculptures.addAll(AdminPrefs.getAllSculptures(context))
        } else {
            _sculptures.addAll(hardcodedSculptures)
            AdminPrefs.saveAllSculptures(context, _sculptures)
        }
    }

    // ── CRUD ──────────────────────────────────────────────────────────────
    fun add(context: Context, sculpture: Sculpture) {
        _sculptures.add(sculpture)
        AdminPrefs.saveAllSculptures(context, _sculptures)
    }

    fun update(context: Context, sculpture: Sculpture) {
        val idx = _sculptures.indexOfFirst { it.id == sculpture.id }
        if (idx >= 0) {
            _sculptures[idx] = sculpture
            AdminPrefs.saveAllSculptures(context, _sculptures)
        }
    }

    fun delete(context: Context, id: String) {
        _sculptures.removeAll { it.id == id }
        AdminPrefs.saveAllSculptures(context, _sculptures)
    }

    fun findById(id: String): Sculpture? = _sculptures.find { it.id == id }

    // ── Next available ID ──────────────────────────────────────────────────
    fun nextId(): String {
        val maxId = _sculptures.mapNotNull { it.id.toIntOrNull() }.maxOrNull() ?: 0
        return (maxId + 1).toString()
    }
}
