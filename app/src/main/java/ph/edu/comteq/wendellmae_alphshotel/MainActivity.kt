package ph.edu.comteq.wendellmae_alphshotel

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.google.gson.Gson
import ph.edu.comteq.wendellmae_alphshotel.ui.theme.WendellMae_AlphsHotelTheme

// Colors
val PrimaryColor = Color(0xFF2196F3)
val SurfaceColor = Color(0xFFFFFFFF)
val BackgroundColor = Color(0xFFFAFAFA)
val TextPrimary = Color(0xFF000000)
val TextSecondary = Color(0xFF666666)
val DividerColor = Color(0xFFEEEEEE)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WendellMae_AlphsHotelTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = BackgroundColor
                ) {
                    val navController = rememberNavController()
                    var hotels by remember { mutableStateOf(emptyList<Hotel>()) }

                    val context = LocalContext.current
                    LaunchedEffect(Unit) {
                        val json = context.assets.open("hotels.json").bufferedReader().use { it.readText() }
                        hotels = Gson().fromJson(json, Array<Hotel>::class.java).toList()
                    }

                    NavHost(navController = navController, startDestination = "home") {
                        composable("home") { Homepage(navController, hotels) }
                        composable("profile") { UserProfile(navController) }
                        composable("hotels_details_screen/{hotelId}") { backStackEntry ->
                            val hotelId = backStackEntry.arguments?.getString("hotelId")?.toInt()
                            val hotel = hotels.find { it.hotel_id == hotelId }
                            hotel?.let { HotelDetailsScreen(navController, it) }
                        }
                        composable("booking_confirm/{hotelId}/{roomId}") { backStackEntry ->
                            val hotelId = backStackEntry.arguments?.getString("hotelId")?.toInt()
                            val roomId = backStackEntry.arguments?.getString("roomId")?.toInt()
                            val hotel = hotels.find { it.hotel_id == hotelId }
                            val context = LocalContext.current
                            var details by remember { mutableStateOf<HotelDetails?>(null) }

                            LaunchedEffect(hotelId) {
                                try {
                                    val fileName = "hotels_details.$hotelId.json"
                                    val json = context.assets.open(fileName).bufferedReader().use { it.readText() }
                                    details = Gson().fromJson(json, HotelDetails::class.java)
                                } catch (e: Exception) {
                                    e.printStackTrace()
                                }
                            }
                            hotel?.let { BookingConfirm(navController, it, roomId, details) }
                        }
                        composable("my_bookings") { MyBookingScreen(navController) }
                    }
                }
            }
        }
    }
}


//Homepage
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Homepage(navController: NavController, hotels: List<Hotel>) {
    var searchQuery by remember { mutableStateOf("") }
    val filteredHotels = hotels.filter {
        it.hotel_name.contains(searchQuery, ignoreCase = true)
    }

    Scaffold(
        topBar = {
            TopAppBar(
//                header
                title = { Row (verticalAlignment = Alignment.CenterVertically){
                    Text("The Alp's Hotel", color = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                    Image(
                        painter = painterResource(R.drawable.france_national_flag),
                        contentDescription = "France National Flag",
                        modifier = Modifier.size(24.dp)
                    )
                }
                },
//                bookmark and user icon
                actions = {
                    Icon(
                        painter = painterResource(R.drawable.bookmark),
                        contentDescription = "My Bookings",
                        modifier = Modifier.clickable { navController.navigate("my_bookings") }
                    )
                    Icon(
                        imageVector = Icons.Filled.Person,
                        contentDescription = "Profile",
                        modifier = Modifier.clickable { navController.navigate("profile") }
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PrimaryColor)
            )
        }
    ) { innerPadding ->
        Column(Modifier.padding(innerPadding).fillMaxSize()) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                placeholder = { Text("Search hotels...") }
            )
            LazyColumn {
                items(filteredHotels) { hotel ->
                    HotelCard(hotel) {
                        navController.navigate("hotels_details_screen/${hotel.hotel_id}")
                    }
                }
            }
        }
    }
}

//HotelCard
@Composable
fun HotelCard(hotel: Hotel, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = SurfaceColor)
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data("file:///android_asset/${hotel.hotel_cover_image}")
                    .build(),
                contentDescription = hotel.hotel_name,
                modifier = Modifier.size(100.dp).clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop
            )
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text(hotel.hotel_name, fontSize = 16.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(hotel.hotel_rating.toString())
                    Spacer(Modifier.width(4.dp))
                    repeat(hotel.hotel_rating.toInt()) {
                        Icon(Icons.Filled.Star, contentDescription = "Stars", tint = Color(0xFFFFB300))
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text("${hotel.hotel_to_ski_distance} km to ski lift", fontSize = 12.sp, color = TextSecondary)
            }
        }
    }
}

//UserProfile
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserProfile(navController: NavController) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Profile", color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PrimaryColor)
            )
        }
    ) { innerPadding ->
        Column(
            Modifier.padding(innerPadding).fillMaxSize().padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(R.drawable.user_profile),
                contentDescription = "Profile",
                modifier = Modifier.size(100.dp).clip(RoundedCornerShape(50.dp)),
                contentScale = ContentScale.Crop
            )
            Spacer(Modifier.height(24.dp))
            Text("Wendell Mae Lendez", fontSize = 18.sp)
            Spacer(Modifier.height(8.dp))
            Text("Developer", fontSize = 14.sp, color = TextSecondary)
            Spacer(Modifier.height(24.dp))
            Text(
                "Wendell Mae Lendez is a 4th year Student at COMTEQ Computer Business College",
                fontSize = 14.sp,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )
        }
    }
}

//HotelDetailsScreen
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HotelDetailsScreen(navController: NavController, hotel: Hotel) {
    val context = LocalContext.current
    var details by remember { mutableStateOf<HotelDetails?>(null) }
    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("Reviews", "Rooms")

    LaunchedEffect(hotel.hotel_id) {
        try {
            val fileName = "hotels_details.${hotel.hotel_id}.json"
            val json = context.assets.open(fileName).bufferedReader().use { it.readText() }
            details = Gson().fromJson(json, HotelDetails::class.java)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(hotel.hotel_name, maxLines = 1, overflow = TextOverflow.Ellipsis, color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PrimaryColor)
            )
        }
    ) { innerPadding ->
        Column(Modifier.padding(innerPadding).fillMaxSize()) {
            TabRow(selectedTabIndex = selectedTab) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(title) }
                    )
                }
            }
            when (selectedTab) {
                0 -> GuestReview(details)
                1 -> RoomSelection(details, navController, hotel)
            }
        }
    }
}

//GuestReview
@Composable
fun GuestReview(details: HotelDetails?) {
    if (details == null) return

    LazyColumn(Modifier.fillMaxSize().padding(16.dp)) {
        item { Text("Ratings", fontSize = 16.sp, modifier = Modifier.padding(bottom = 16.dp)) }

        items(details.guest_reviews.ratings_categories) { category ->
            val entry = category.entries.first()
            Row(Modifier.fillMaxWidth().padding(vertical = 12.dp)) {
                Text(entry.key, Modifier.weight(1f))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(entry.value.toString())
                    Spacer(Modifier.width(8.dp))
                    Icon(Icons.Filled.Star, contentDescription = "Rating", tint = Color(0xFFFFB300))
                }
            }
        }

        item { Text("Guest Reviews", fontSize = 16.sp, modifier = Modifier.padding(vertical = 16.dp)) }

        items(details.guest_reviews.reviews_objects) { review ->
            Card(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                Column(Modifier.padding(16.dp)) {
                    Row(Modifier.fillMaxWidth()) {
                        Text(review.username, Modifier.weight(1f))
                        Text(review.country, fontSize = 12.sp, color = TextSecondary)
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(review.review_text, fontSize = 12.sp, lineHeight = 18.sp, color = TextSecondary)
                }
            }
        }
    }
}

//RoomSelection
@Composable
fun RoomSelection(details: HotelDetails?, navController: NavController, hotel: Hotel) {
    if (details == null) return

    LazyColumn(Modifier.fillMaxSize().padding(16.dp)) {
        items(details.rooms) { room ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
                    .clickable {
                        navController.navigate("booking_confirm/${hotel.hotel_id}/${room.room_id}")
                    }
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text(room.room_type, fontSize = 16.sp)
                    Spacer(Modifier.height(12.dp))
                    Row(Modifier.fillMaxWidth()) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Person, contentDescription = "Bed")
                                Spacer(Modifier.width(8.dp))
                                Text(room.room_bed_type, fontSize = 12.sp, color = TextSecondary)
                            }
                            Spacer(Modifier.height(8.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Person, contentDescription = "Guests")
                                Spacer(Modifier.width(8.dp))
                                Text("Guests: ${room.room_total_number_of_guests}", fontSize = 12.sp, color = TextSecondary)
                            }
                        }
                        Text("₱${String.format("%.0f", room.room_price_for_one_night)}", fontSize = 16.sp, color = PrimaryColor)
                    }
                    Spacer(Modifier.height(12.dp))
                    Text("Features:", fontSize = 12.sp, modifier = Modifier.padding(bottom = 8.dp))
                    room.room_features.forEach { feature ->
                        Text("• $feature", fontSize = 12.sp, color = TextSecondary)
                    }
                }
            }
        }
    }
}