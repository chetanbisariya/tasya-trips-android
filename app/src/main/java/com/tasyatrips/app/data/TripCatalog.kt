package com.tasyatrips.app.data

data class TripItem(
    val id: String,
    val title: String,
    val category: String, // "India" | "International"
    val dates: String,
    val pickupPoint: String,
    val price: Int,
    val totalSeats: Int,
    val bookedSeats: Int,
    val ecoCo2Kg: Int,
    val vibes: List<String>,
    val description: String,
    val highlights: List<String>
) {
    val availableSeats: Int get() = (totalSeats - bookedSeats).coerceAtLeast(0)
    val isInternational: Boolean get() = category.equals("International", ignoreCase = true)
}

object TripCatalog {
    val defaultUpiId = "tasya.trips@okaxis"
    val companyName = "Tasya Trips"
    val adminPin = "1234"

    val trips: List<TripItem> = listOf(
        TripItem("coorg-weekend", "Coorg Weekend Getaway", "India", "Jan 23–25, 2027", "Bengaluru (Majestic / Silk Board)", 4499, 18, 12, 28,
            listOf("Solo-Friendly", "Women-Only", "Couples", "Long Weekend"),
            "Misty coffee estates, Abbey Falls, Mandalpatti 4x4 sunrise jeep ride, and estate bonfire.",
            listOf("Estate Homestay & Coffee Walk", "Mandalpatti Jeep Sunrise", "AC Tempo Traveller from Bengaluru")),
        TripItem("gokarna-beach-trek", "Gokarna Beach Trek", "India", "Jan 29–31, 2027", "Bengaluru (Indiranagar / Yeshwanthpur)", 3999, 20, 15, 28,
            listOf("Solo-Friendly", "Beginner Trek", "Long Weekend"),
            "5-beach coastal trail from Belekan to Om Beach, sunset shacks, and Mirjan Fort.",
            listOf("Guided 5-Beach Coastal Trek", "Beachside Stay & Campfire", "Honnavar Backwater Boating")),
        TripItem("chikmagalur-feb", "Chikmagalur Mullayanagiri Trek", "India", "Feb 5–7, 2027", "Bengaluru (Majestic / Yeshwanthpur)", 4299, 18, 11, 28,
            listOf("Solo-Friendly", "Beginner Trek", "Long Weekend"),
            "Karnataka's highest peak sunrise, Hebbe Falls jeep trail, and local Malnad cuisine.",
            listOf("Mullayanagiri Peak Trek", "Hebbe Falls 4x4 Ride", "Plantation Homestay")),
        TripItem("hampi-feb", "Hampi Heritage & Bouldering Escape", "India", "Feb 12–14, 2027", "Bengaluru (Majestic / Hebbal)", 4699, 18, 10, 36,
            listOf("Solo-Friendly", "Women-Only", "Long Weekend"),
            "UNESCO temple ruins, Matanga Hill sunrise, coracle ride on Tungabhadra, and Hippie Island cafés.",
            listOf("Guided UNESCO Ruins Tour", "Coracle Ride & Cliff Sunset", "Boutique Stay")),
        TripItem("wayanad-feb", "Wayanad Rainforest & Waterfall Retreat", "India", "Feb 19–21, 2027", "Bengaluru (Silk Board / Mysore Rd)", 4899, 16, 9, 36,
            listOf("Solo-Friendly", "Women-Only", "Long Weekend"),
            "900 Kandi glass bridge, Chembra heart-lake trail, Edakkal Caves, and spice estates.",
            listOf("900 Kandi Off-Road & Glass Bridge", "Banasura Sagar Dam", "Forest Resort Stay")),
        TripItem("dandeli-feb", "Dandeli River Rafting & Jungle Camp", "India", "Feb 26–28, 2027", "Bengaluru (Yeshwanthpur / Nelamangala)", 4599, 20, 13, 36,
            listOf("Solo-Friendly", "Long Weekend"),
            "Kali River white-water rafting, kayaking, zip-lining, and riverside jungle camp.",
            listOf("Kali River Rafting & Kayaking", "Jungle Resort & Campfire", "Syntheri Rocks")),
        TripItem("pondicherry-mar", "Pondicherry French Quarter & Surf Weekend", "India", "Mar 5–7, 2027", "Bengaluru (Silk Board / Electronic City)", 4799, 18, 12, 36,
            listOf("Solo-Friendly", "Women-Only", "Couples", "Long Weekend"),
            "White Town cycling, Auroville Matrimandir, beginner surf lesson, and seaside cafés.",
            listOf("White Town Heritage Walk", "Beginner Surf / Mangrove Kayak", "Boutique Hotel")),
        TripItem("ooty-mar", "Ooty & Coonoor Misty Hills Getaway", "India", "Mar 12–14, 2027", "Bengaluru (Silk Board / Mysore Rd)", 4999, 16, 10, 36,
            listOf("Solo-Friendly", "Couples", "Long Weekend"),
            "Nilgiri tea estates, Coonoor toy train segment, Doddabetta peak, and homemade chocolate stops.",
            listOf("Nilgiri Toy Train Experience", "Tea Factory & Dolphin's Nose", "Hillside Stay")),
        TripItem("munnar-mar", "Munnar Tea Trails & Kolukkumalai Sunrise", "India", "Mar 19–21, 2027", "Bengaluru (Silk Board / Hosur Rd)", 5499, 16, 11, 48,
            listOf("Solo-Friendly", "Couples", "Beginner Trek"),
            "World's highest organic tea estate jeep sunrise, Eravikulam rolling hills, and spice gardens.",
            listOf("Kolukkumalai 4x4 Sunrise", "Tea Museum & Mattupetty", "Valley View Stay")),
        TripItem("goa-holi-mar", "Goa Holi Beach & Coastal Escape", "India", "Mar 21–24, 2027", "Bengaluru (Majestic / Yeshwanthpur)", 6999, 22, 17, 48,
            listOf("Solo-Friendly", "Long Weekend"),
            "South & North Goa beaches, Chapora sunset, Fontainhas walk, and organic Holi celebration.",
            listOf("Organic Beachfront Holi", "North + South Goa Highlights", "Poolside Resort")),
        TripItem("varkala-gf-mar", "Varkala Cliffside & Backwater (Good Friday)", "India", "Mar 26–28, 2027", "Bengaluru (Silk Board / Electronic City)", 5999, 18, 14, 48,
            listOf("Solo-Friendly", "Couples", "Long Weekend"),
            "Red laterite cliff cafés, Munroe Island mangrove kayaking, and Jatayu Earth's Center.",
            listOf("Cliffside Boutique Stay", "Munroe Island Sunrise Kayak", "Black Sand Beach")),
        TripItem("sakleshpur-gf-mar", "Sakleshpur Estate & Trek (Good Friday)", "India", "Mar 26–28, 2027", "Bengaluru (Majestic / Goraguntepalya)", 3899, 18, 12, 28,
            listOf("Solo-Friendly", "Beginner Trek", "Long Weekend"),
            "Manjarabad star-shaped fort, misty railway-bridge trek views, and estate stream splash.",
            listOf("Estate Stream & Bonfire", "Guided Ridge Trek", "Malnad Meals Included")),
        TripItem("intl-bali-apr", "Bali Island Escape (6D/5N)", "International", "Apr 10–15, 2027", "Bengaluru BLR Airport (Group Meet)", 44999, 14, 9, 0,
            listOf("Solo-Friendly", "Couples"),
            "Ubud rice terraces, Nusa Penida cliff tour, Mount Batur sunrise, and Seminyak beach clubs.",
            listOf("Nusa Penida Fast Boat Tour", "Ubud + Kuta 4-Star Stays", "Visa-on-Arrival Assistance")),
        TripItem("intl-vietnam-may", "Vietnam Highlights (6D/5N)", "International", "May 14–19, 2027", "Bengaluru BLR Airport (Group Meet)", 48999, 14, 8, 0,
            listOf("Solo-Friendly", "Couples"),
            "Hanoi Old Quarter, Ha Long Bay overnight cruise, Ninh Binh boat ride, and Da Nang Golden Bridge.",
            listOf("Ha Long Bay Cruise", "E-Visa Guidance Included", "Local Captain & Transfers")),
        TripItem("intl-thailand-jun", "Thailand Tropical (5D/4N)", "International", "Jun 11–15, 2027", "Bengaluru BLR Airport (Group Meet)", 36999, 16, 11, 0,
            listOf("Solo-Friendly", "Women-Only"),
            "Krabi 4-Island speedboat tour, Phi Phi snorkeling, Ao Nang night market, and Phuket sunset.",
            listOf("Phi Phi + 4-Island Speedboat", "Visa-Free Entry for Indians", "Beachside 4-Star Stay")),
        TripItem("intl-dubai-oct", "Dubai Desert & Skyline (5D/4N)", "International", "Oct 15–19, 2027", "Bengaluru BLR Airport (Group Meet)", 52999, 14, 7, 0,
            listOf("Solo-Friendly", "Couples"),
            "Burj Khalifa At The Top, red-dune desert safari BBQ, Marina dhow cruise, and Abu Dhabi Mosque.",
            listOf("Desert Safari & Dune Bashing", "Burj Khalifa + Marina Cruise", "E-Visa Support"))
    )
}
