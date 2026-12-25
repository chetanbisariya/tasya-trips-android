package com.tasyatrips.app

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tasyatrips.app.data.*
import com.tasyatrips.app.ui.theme.*
import java.net.URLEncoder
import kotlin.math.roundToInt

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TasyaTripsTheme {
                TasyaTripsApp()
            }
        }
    }
}

private enum class BottomTab { TRIPS, TOOLS, BOOKINGS }

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun TasyaTripsApp(vm: TasyaViewModel = viewModel()) {
    var activeTab by remember { mutableStateOf(BottomTab.TRIPS) }
    var selectedTrip by remember { mutableStateOf<TripItem?>(null) }
    var checkoutTrip by remember { mutableStateOf<TripItem?>(null) }
    var showAdminPinDialog by remember { mutableStateOf(false) }
    var adminUnlocked by remember { mutableStateOf(false) }

    val bookings by vm.bookings.collectAsState()
    val wishlistIds by vm.wishlistIds.collectAsState()
    val coupons by vm.coupons.collectAsState()
    val profile by vm.profile.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column(
                        modifier = Modifier.combinedClickable(
                            onClick = { selectedTrip = null; checkoutTrip = null; adminUnlocked = false },
                            onLongClick = { showAdminPinDialog = true }
                        )
                    ) {
                        Text(stringResource(R.string.app_name), fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                        Text(stringResource(R.string.tagline), fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        },
        bottomBar = {
            if (!adminUnlocked && selectedTrip == null && checkoutTrip == null) {
                NavigationBar {
                    NavigationBarItem(
                        selected = activeTab == BottomTab.TRIPS,
                        onClick = { activeTab = BottomTab.TRIPS },
                        icon = { Icon(Icons.Default.Explore, contentDescription = null) },
                        label = { Text(stringResource(R.string.tab_trips)) }
                    )
                    NavigationBarItem(
                        selected = activeTab == BottomTab.TOOLS,
                        onClick = { activeTab = BottomTab.TOOLS },
                        icon = { Icon(Icons.Default.Build, contentDescription = null) },
                        label = { Text(stringResource(R.string.tab_tools)) }
                    )
                    NavigationBarItem(
                        selected = activeTab == BottomTab.BOOKINGS,
                        onClick = { activeTab = BottomTab.BOOKINGS },
                        icon = { Icon(Icons.Default.ConfirmationNumber, contentDescription = null) },
                        label = { Text(stringResource(R.string.tab_bookings)) }
                    )
                }
            }
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            when {
                adminUnlocked -> AdminCaptainScreen(
                    bookings = bookings,
                    coupons = coupons,
                    onUpdateBooking = vm::updateBooking,
                    onAddCoupon = vm::addCoupon,
                    onDeleteCoupon = vm::deleteCoupon,
                    onExit = { adminUnlocked = false }
                )
                checkoutTrip != null -> CheckoutScreen(
                    trip = checkoutTrip!!,
                    vm = vm,
                    profile = profile,
                    onBack = { checkoutTrip = null },
                    onComplete = {
                        checkoutTrip = null
                        selectedTrip = null
                        activeTab = BottomTab.BOOKINGS
                    }
                )
                selectedTrip != null -> TripDetailScreen(
                    trip = selectedTrip!!,
                    isWishlisted = wishlistIds.contains(selectedTrip!!.id),
                    onToggleWishlist = { vm.toggleWishlist(selectedTrip!!.id) },
                    onBack = { selectedTrip = null },
                    onBook = { checkoutTrip = selectedTrip }
                )
                activeTab == BottomTab.TRIPS -> TripsStorefrontScreen(
                    wishlistIds = wishlistIds,
                    onToggleWishlist = vm::toggleWishlist,
                    onOpenTrip = { selectedTrip = it }
                )
                activeTab == BottomTab.TOOLS -> OfflineToolsScreen()
                activeTab == BottomTab.BOOKINGS -> BookingsLookupScreen(bookings = bookings)
            }
        }
    }

    if (showAdminPinDialog) {
        var pinInput by remember { mutableStateOf("") }
        var pinError by remember { mutableStateOf(false) }
        AlertDialog(
            onDismissRequest = { showAdminPinDialog = false },
            title = { Text(stringResource(R.string.admin_portal)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Enter Admin / Captain PIN (demo: 1234):", fontSize = 13.sp)
                    OutlinedTextField(
                        value = pinInput,
                        onValueChange = { pinInput = it; pinError = false },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        isError = pinError,
                        label = { Text("PIN") }
                    )
                    if (pinError) Text("Incorrect PIN", color = MapleCrimson, fontSize = 12.sp)
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (pinInput == TripCatalog.adminPin) {
                        adminUnlocked = true
                        showAdminPinDialog = false
                    } else pinError = true
                }) { Text("Unlock") }
            },
            dismissButton = { TextButton(onClick = { showAdminPinDialog = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun TripsStorefrontScreen(
    wishlistIds: Set<String>,
    onToggleWishlist: (String) -> Unit,
    onOpenTrip: (TripItem) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var region by remember { mutableStateOf("All") }
    var vibe by remember { mutableStateOf("All Vibes") }
    var sortAsc by remember { mutableStateOf(false) }

    val filtered = remember(query, region, vibe, sortAsc) {
        TripCatalog.trips.filter { t ->
            (region == "All" || t.category == region) &&
            (vibe == "All Vibes" || t.vibes.contains(vibe)) &&
            (query.isBlank() || t.title.contains(query, true) || t.pickupPoint.contains(query, true))
        }.let { if (sortAsc) it.sortedBy { x -> x.price } else it }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(vertical = 12.dp)
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(Brush.linearGradient(listOf(Color(0xFF1C1917), MapleCrimson, MapleAmber)))
                    .padding(18.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("TASYA TRIPS • OFFLINE READY", color = Color(0xFFFED7AA), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text("Take the trip. We'll hold the map.", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                    Text("12 India weekend getaways + 4 International escapes • Direct UPI checkout", color = Color(0xFFFFEDD5), fontSize = 12.sp)
                }
            }
        }
        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text(stringResource(R.string.search_hint)) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp)
            )
        }
        item {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("All", "India", "International").forEach { tab ->
                    FilterChip(selected = region == tab, onClick = { region = tab }, label = { Text(tab) })
                }
                FilterChip(selected = sortAsc, onClick = { sortAsc = !sortAsc }, label = { Text("Price Low→High") })
            }
        }
        item {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("All Vibes", "Solo-Friendly", "Women-Only", "Couples", "Beginner Trek", "Long Weekend").forEach { v ->
                    FilterChip(selected = vibe == v, onClick = { vibe = v }, label = { Text(v, fontSize = 12.sp) })
                }
            }
        }
        items(filtered, key = { it.id }) { trip ->
            ElevatedCard(
                onClick = { onOpenTrip(trip) },
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        AssistChip(onClick = {}, label = { Text("${trip.availableSeats} seats left", fontSize = 11.sp) })
                        IconButton(onClick = { onToggleWishlist(trip.id) }) {
                            Icon(
                                if (wishlistIds.contains(trip.id)) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = "Wishlist",
                                tint = if (wishlistIds.contains(trip.id)) MapleCrimson else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Text(trip.title, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)
                    Text("${trip.dates} • ${trip.pickupPoint}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (trip.ecoCo2Kg > 0) {
                        Text("Shared Tempo Traveller saves ~${trip.ecoCo2Kg} kg CO₂", fontSize = 11.sp, color = Color(0xFF15803D), fontWeight = FontWeight.SemiBold)
                    }
                    Row(modifier = Modifier.fillMaxWidth().padding(top = 4.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("₹${trip.price} / solo", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = MapleCrimson)
                        Button(onClick = { onOpenTrip(trip) }, shape = RoundedCornerShape(12.dp)) { Text("View Details") }
                    }
                }
            }
        }
    }
}

@Composable
private fun TripDetailScreen(
    trip: TripItem,
    isWishlisted: Boolean,
    onToggleWishlist: () -> Unit,
    onBack: () -> Unit,
    onBook: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null); Spacer(Modifier.width(4.dp)); Text("All Trips") }
            IconButton(onClick = onToggleWishlist) {
                Icon(if (isWishlisted) Icons.Default.Favorite else Icons.Default.FavoriteBorder, null, tint = MapleCrimson)
            }
        }
        Text(trip.title, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
        Text("${trip.dates}
Pickup: ${trip.pickupPoint}", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Card(colors = CardDefaults.cardColors(containerColor = MapleTint), shape = RoundedCornerShape(14.dp)) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Verified Captain & Solo-Female Safe", fontWeight = FontWeight.Bold, color = MapleCrimson, fontSize = 13.sp)
                Text("Squad discounts: 3+ seats (−₹300/seat) • 6+ seats (−₹500/seat) • Token deposit ₹999/seat available.", fontSize = 12.sp)
            }
        }
        Text(trip.description, fontSize = 14.sp)
        Text("Highlights", fontWeight = FontWeight.Bold, fontSize = 15.sp)
        trip.highlights.forEach { h -> Text("• $h", fontSize = 13.sp) }
        Spacer(Modifier.height(8.dp))
        Button(onClick = onBook, modifier = Modifier.fillMaxWidth().height(50.dp), shape = RoundedCornerShape(14.dp)) {
            Text("${stringResource(R.string.book_now)} — ₹${trip.price}", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun CheckoutScreen(
    trip: TripItem,
    vm: TasyaViewModel,
    profile: TravelerProfileEntity?,
    onBack: () -> Unit,
    onComplete: () -> Unit
) {
    val ctx = LocalContext.current
    var name by remember { mutableStateOf(profile?.name ?: "") }
    var phone by remember { mutableStateOf(profile?.phone ?: "") }
    var seats by remember { mutableIntStateOf(1) }
    var couponCode by remember { mutableStateOf("") }
    var couponMsg by remember { mutableStateOf("") }
    var couponDiscount by remember { mutableIntStateOf(0) }
    var payDeposit by remember { mutableStateOf(false) }
    var plantTree by remember { mutableStateOf(false) }
    var mealPref by remember { mutableStateOf(profile?.mealPref ?: "Veg") }
    var seatPref by remember { mutableStateOf(profile?.seatPref ?: "Window") }
    var utr by remember { mutableStateOf("") }

    val squadDisc = vm.squadDiscountPerSeat(seats) * seats
    val addonTotal = if (plantTree) 99 else 0
    val netTotal = (trip.price * seats - squadDisc - couponDiscount + addonTotal).coerceAtLeast(0)
    val payableNow = if (payDeposit) (999 * seats).coerceAtMost(netTotal) else netTotal
    val balanceDue = (netTotal - payableNow).coerceAtLeast(0)

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        TextButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null); Spacer(Modifier.width(4.dp)); Text("Back") }
        Text("Checkout: ${trip.title}", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)

        if (profile != null) {
            OutlinedButton(onClick = { name = profile.name; phone = profile.phone; mealPref = profile.mealPref; seatPref = profile.seatPref }) {
                Text("Autofill Saved Profile (${profile.name})")
            }
        }
        OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Full Name") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("10-digit Mobile") }, modifier = Modifier.fillMaxWidth(), singleLine = true)

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Seats: $seats", fontWeight = FontWeight.Bold)
            OutlinedButton(onClick = { if (seats > 1) seats-- }) { Text("-") }
            OutlinedButton(onClick = { if (seats < trip.availableSeats.coerceAtLeast(1)) seats++ }) { Text("+") }
        }

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(value = couponCode, onValueChange = { couponCode = it }, label = { Text("Coupon (TASYA250)") }, modifier = Modifier.weight(1f), singleLine = true)
            Button(onClick = {
                val (disc, msg) = vm.evaluateCoupon(couponCode, trip, seats)
                couponDiscount = disc
                couponMsg = msg
            }) { Text("Apply") }
        }
        if (couponMsg.isNotBlank()) Text(couponMsg, fontSize = 12.sp, color = if (couponDiscount > 0) Color(0xFF15803D) else MapleCrimson)

        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = payDeposit, onCheckedChange = { payDeposit = it })
            Text("Pay ₹999/seat token deposit now", fontSize = 13.sp)
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = plantTree, onCheckedChange = { plantTree = it })
            Text("Plant a Tree — Carbon Offset (+₹99)", fontSize = 13.sp)
        }

        Card(colors = CardDefaults.cardColors(containerColor = MapleTint), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Payable Now: ₹$payableNow", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = MapleCrimson)
                if (balanceDue > 0) Text("Balance before departure: ₹$balanceDue", fontSize = 12.sp)
                Text("UPI ID: ${TripCatalog.defaultUpiId}", fontSize = 12.sp)
            }
        }

        OutlinedButton(
            onClick = {
                val upiUri = Uri.parse(
                    "upi://pay?pa=${URLEncoder.encode(TripCatalog.defaultUpiId, "UTF-8")}" +
                    "&pn=${URLEncoder.encode(TripCatalog.companyName, "UTF-8")}" +
                    "&am=$payableNow&cu=INR&tn=${URLEncoder.encode(trip.title, "UTF-8")}"
                )
                runCatching { ctx.startActivity(Intent(Intent.ACTION_VIEW, upiUri)) }
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Open UPI App to Pay ₹$payableNow") }

        OutlinedTextField(value = utr, onValueChange = { utr = it }, label = { Text("12-digit UPI UTR / Reference") }, modifier = Modifier.fillMaxWidth(), singleLine = true)

        Button(
            enabled = name.isNotBlank() && phone.length >= 10 && utr.length >= 6,
            onClick = {
                vm.saveProfile(name, phone, mealPref, seatPref)
                val id = "TT-${(1000..9999).random()}"
                vm.createBooking(
                    BookingEntity(
                        id = id, tripId = trip.id, tripTitle = trip.title, tripDates = trip.dates,
                        customerName = name.trim(), phone = phone.trim(), seats = seats,
                        paymentMode = if (payDeposit) "deposit" else "full",
                        totalPaid = payableNow, balanceDue = balanceDue, utr = utr.trim(),
                        mealPref = mealPref, seatPref = seatPref
                    )
                )
                onComplete()
            },
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = RoundedCornerShape(14.dp)
        ) { Text("Submit Booking & Save Offline Receipt", fontWeight = FontWeight.Bold) }
    }
}

@Composable
private fun OfflineToolsScreen() {
    var backpackKg by remember { mutableStateOf(1.2f) }
    var clothesKg by remember { mutableStateOf(2.4f) }
    var extrasKg by remember { mutableStateOf(1.5f) }
    val totalKg = backpackKg + clothesKg + extrasKg

    var ticketRs by remember { mutableStateOf("4499") }
    var days by remember { mutableStateOf("3") }
    var foodDay by remember { mutableStateOf("600") }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Offline Traveler Tools", fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)

        ElevatedCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Baggage & Cabin Weight Estimator", fontWeight = FontWeight.Bold)
                Text("Total: ${"%.1f".format(totalKg)} kg — ${if (totalKg <= 7f) "Cabin OK (≤7 kg)" else if (totalKg <= 15f) "Check-in OK (≤15 kg)" else "Over 15 kg!"}", color = MapleCrimson, fontWeight = FontWeight.Bold)
                Text("Clothes: ${"%.1f".format(clothesKg)} kg", fontSize = 12.sp)
                Slider(value = clothesKg, onValueChange = { clothesKg = it }, valueRange = 0.5f..8f)
                Text("Gear & Extras: ${"%.1f".format(extrasKg)} kg", fontSize = 12.sp)
                Slider(value = extrasKg, onValueChange = { extrasKg = it }, valueRange = 0.5f..8f)
            }
        }

        ElevatedCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Full Trip Budget Planner", fontWeight = FontWeight.Bold)
                OutlinedTextField(value = ticketRs, onValueChange = { ticketRs = it }, label = { Text("Ticket (₹)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = days, onValueChange = { days = it }, label = { Text("Days") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = foodDay, onValueChange = { foodDay = it }, label = { Text("Food/day (₹)") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                val tk = ticketRs.toIntOrNull() ?: 0
                val dy = (days.toIntOrNull() ?: 1).coerceAtLeast(1)
                val fd = (foodDay.toIntOrNull() ?: 0) * dy
                val est = ((tk + fd) * 1.1).roundToInt()
                Text("All-in Estimate (+10% buffer): ₹$est (₹${est / dy}/day)", fontWeight = FontWeight.ExtraBold, color = MapleOrange)
            }
        }

        ElevatedCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Quick Phrasebook (India + Intl)", fontWeight = FontWeight.Bold)
                Text("• Kannada: Namaskara (Hello) • Eshtu? (How much?) • Dhanyavadagalu (Thanks)", fontSize = 12.sp)
                Text("• Malayalam: Namaskaram • Ethra aanu? • Nanni", fontSize = 12.sp)
                Text("• Indonesian: Halo • Berapa harganya? • Terima kasih", fontSize = 12.sp)
                Text("• Thai: Sawasdee • Tao rai? • Khob khun", fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun BookingsLookupScreen(bookings: List<BookingEntity>) {
    var query by remember { mutableStateOf("") }
    val ctx = LocalContext.current
    val list = bookings.filter { query.isBlank() || it.id.contains(query, true) || it.phone.contains(query, true) }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("My Bookings & Boarding Passes", fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
        OutlinedTextField(value = query, onValueChange = { query = it }, label = { Text("Search by Booking ID or Phone") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        if (list.isEmpty()) {
            Text("No offline bookings saved yet.", color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 12.dp))
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(list, key = { it.id }) { b ->
                    ElevatedCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("${b.id} • ${b.status}", fontWeight = FontWeight.ExtraBold, color = MapleCrimson)
                            Text(b.tripTitle, fontWeight = FontWeight.Bold)
                            Text("${b.customerName} • ${b.seats} seat(s) • Paid ₹${b.totalPaid}", fontSize = 12.sp)
                            Text("UTR: ${b.utr} • Boarded: ${if (b.boarded) "Yes ✓" else "Pending"}", fontSize = 12.sp)
                            OutlinedButton(onClick = {
                                val msg = "Tasya Trips Boarding Pass: ${b.id} | ${b.tripTitle} | ${b.customerName} (${b.seats} seat)"
                                val intent = Intent(Intent.ACTION_SEND).apply { type = "text/plain"; putExtra(Intent.EXTRA_TEXT, msg) }
                                ctx.startActivity(Intent.createChooser(intent, "Share Pass"))
                            }) { Text("Share Boarding Pass") }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminCaptainScreen(
    bookings: List<BookingEntity>,
    coupons: List<CouponEntity>,
    onUpdateBooking: (BookingEntity) -> Unit,
    onAddCoupon: (String, Int, Int, String) -> Unit,
    onDeleteCoupon: (String) -> Unit,
    onExit: () -> Unit
) {
    val ctx = LocalContext.current
    var newCode by remember { mutableStateOf("") }
    var newDisc by remember { mutableStateOf("300") }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Admin & Captain Mode", fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, color = MapleCrimson)
                OutlinedButton(onClick = onExit) { Text("Lock & Exit") }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                Button(onClick = { runCatching { ctx.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:112"))) } }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = MapleCrimson)) { Text("SOS 112") }
                Button(onClick = { runCatching { ctx.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:108"))) } }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = MapleOrange)) { Text("Med 108") }
            }
        }
        item {
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Dynamic Coupon Builder (${coupons.size})", fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = newCode, onValueChange = { newCode = it }, label = { Text("CODE") }, modifier = Modifier.weight(1f), singleLine = true)
                        OutlinedTextField(value = newDisc, onValueChange = { newDisc = it }, label = { Text("₹ Off") }, modifier = Modifier.width(90.dp), singleLine = true)
                        Button(onClick = {
                            if (newCode.isNotBlank()) {
                                onAddCoupon(newCode, newDisc.toIntOrNull() ?: 250, 1, "all")
                                newCode = ""
                            }
                        }) { Text("Add") }
                    }
                    coupons.forEach { c ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("${c.code} — ₹${c.discount} (${c.scope})", fontSize = 12.sp)
                            TextButton(onClick = { onDeleteCoupon(c.code) }) { Text("Delete", color = MapleCrimson) }
                        }
                    }
                }
            }
        }
        item { Text("Bookings Queue (${bookings.size})", fontWeight = FontWeight.Bold) }
        items(bookings, key = { it.id }) { b ->
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("${b.id} • ${b.customerName} (${b.seats} seat) — ${b.status}", fontWeight = FontWeight.Bold)
                    Text("${b.tripTitle} • Paid ₹${b.totalPaid} • UTR ${b.utr}", fontSize = 12.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(selected = b.status == "Confirmed", onClick = { onUpdateBooking(b.copy(status = if (b.status == "Confirmed") "Pending" else "Confirmed")) }, label = { Text("Confirm") })
                        FilterChip(selected = b.boarded, onClick = { onUpdateBooking(b.copy(boarded = !b.boarded)) }, label = { Text("Boarded") })
                        FilterChip(selected = b.docGovId, onClick = { onUpdateBooking(b.copy(docGovId = !b.docGovId)) }, label = { Text("ID") })
                        FilterChip(selected = b.docWaiver, onClick = { onUpdateBooking(b.copy(docWaiver = !b.docWaiver)) }, label = { Text("Waiver") })
                    }
                }
            }
        }
    }
}
