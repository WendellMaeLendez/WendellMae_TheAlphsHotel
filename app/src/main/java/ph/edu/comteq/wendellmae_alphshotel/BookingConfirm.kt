package ph.edu.comteq.wendellmae_alphshotel


import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import kotlin.math.ceil



@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingConfirm(navController: NavController, hotel: Hotel, roomId: Int?, details: HotelDetails?) {
    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
    var checkInDate by remember { mutableStateOf("") }
    var checkOutDate by remember { mutableStateOf("") }
    var adults by remember { mutableStateOf("1") }
    var children by remember { mutableStateOf("0") }
    var travelPurpose by remember { mutableStateOf("sightseeing") }
    var paymentMethod by remember { mutableStateOf("cash") }

    var showConfirmationDialog by remember { mutableStateOf(false) }
    var showErrorDialog by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }

    val room = details?.rooms?.find { it.room_id == roomId }
    val totalGuests = remember(adults, children) {
        (adults.toIntOrNull() ?: 1) + (children.toIntOrNull() ?: 0)
    }
    val calculatedRooms = remember(totalGuests, room) {
        if (room != null && room.room_total_number_of_guests > 0) {
            ceil(totalGuests.toDouble() / room.room_total_number_of_guests).toInt()
        } else 1
    }

    val totalPrice = remember(calculatedRooms, room, travelPurpose) {
        var price = (room?.room_price_for_one_night ?: 0.0) * calculatedRooms
        if (travelPurpose == "business") price += 150
        price
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Confirm Booking", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // Hotel Info Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                elevation = CardDefaults.cardElevation(4.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        hotel.hotel_name,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        room?.room_type ?: "Room",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        "Bed: ${room?.room_bed_type ?: "N/A"} • Guests: ${room?.room_total_number_of_guests ?: 0}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Personal Information
            Text(
                "Personal Information",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = firstName,
                    onValueChange = { firstName = it },
                    label = { Text("First Name") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                OutlinedTextField(
                    value = lastName,
                    onValueChange = { lastName = it },
                    label = { Text("Last Name") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
            }

            // Dates
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = checkInDate,
                    onValueChange = { checkInDate = it },
                    label = { Text("Check-in") },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("MM/DD/YY") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = checkOutDate,
                    onValueChange = { checkOutDate = it },
                    label = { Text("Check-out") },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("MM/DD/YY") },
                    singleLine = true
                )
            }

            // Guests
            Text(
                "Number of Guests",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = adults,
                    onValueChange = { if (it.all { char -> char.isDigit() }) adults = it },
                    label = { Text("Adults") },
                    modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
                OutlinedTextField(
                    value = children,
                    onValueChange = { if (it.all { char -> char.isDigit() }) children = it },
                    label = { Text("Children") },
                    modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
            }

            Text(
                "Total Rooms: $calculatedRooms",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            // Travel Purpose
            Text(
                "Travel Purpose",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            Column(modifier = Modifier.padding(bottom = 16.dp)) {
                listOf(
                    "sightseeing" to "For sightseeing",
                    "business" to "Business (+₱150 meeting room)"
                ).forEach { (value, text) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { travelPurpose = value }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = travelPurpose == value,
                            onClick = { travelPurpose = value }
                        )
                        Text(text, modifier = Modifier.padding(start = 8.dp))
                    }
                }
            }

            // Payment Method
            Text(
                "Payment Method",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            Column(modifier = Modifier.padding(bottom = 24.dp)) {
                listOf(
                    "cash" to "Cash",
                    "credit" to "Credit Card",
                    "epay" to "E-pay"
                ).forEach { (value, text) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { paymentMethod = value }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = paymentMethod == value,
                            onClick = { paymentMethod = value }
                        )
                        Text(text, modifier = Modifier.padding(start = 8.dp))
                    }
                }
            }

            // Total Price & Book Button
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "Total Price",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        "₱${String.format("%.0f", totalPrice)}",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            if (validateBooking(firstName, lastName, checkInDate, checkOutDate, adults, children)) {
                                showConfirmationDialog = true
                            } else {
                                showErrorDialog = true
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Text("Book Now", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Dialogs
        if (showErrorDialog) {
            AlertDialog(
                onDismissRequest = { showErrorDialog = false },
                title = { Text("Error") },
                text = { Text(errorMessage) },
                confirmButton = {
                    Button(onClick = { showErrorDialog = false }) {
                        Text("OK")
                    }
                }
            )
        }

        if (showConfirmationDialog) {
            AlertDialog(
                onDismissRequest = { showConfirmationDialog = false },
                title = { Text("Confirm Booking") },
                text = { Text("Are you sure you want to book this room?") },
                confirmButton = {
                    Button(
                        onClick = {
                            val booking = Booking(
                                id = 0,
                                hotelName = hotel.hotel_name,
                                roomType = room?.room_type ?: "Room",
                                firstName = firstName,
                                lastName = lastName,
                                checkInDate = checkInDate,
                                checkOutDate = checkOutDate,
                                adults = adults.toInt(),
                                children = children.toInt(),
                                totalRooms = calculatedRooms,
                                totalPrice = totalPrice,
                                paymentMethod = paymentMethod,
                                bookingType = travelPurpose
                            )
                            BookingManager.addBooking(booking)
                            showConfirmationDialog = false
                            navController.navigate("my_bookings")
                        }
                    ) {
                        Text("Confirm")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showConfirmationDialog = false }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}

fun validateBooking(
    firstName: String,
    lastName: String,
    checkInDate: String,
    checkOutDate: String,
    adults: String,
    children: String
): Boolean {
    return firstName.isNotEmpty() && lastName.isNotEmpty() &&
            checkInDate.isNotEmpty() && checkOutDate.isNotEmpty() &&
            adults.isNotEmpty() && children.isNotEmpty()
    }