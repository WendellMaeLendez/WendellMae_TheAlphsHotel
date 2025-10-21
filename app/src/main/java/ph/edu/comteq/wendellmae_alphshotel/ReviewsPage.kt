package ph.edu.comteq.wendellmae_alphshotel

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ph.edu.comteq.wendellmae_alphshotel.ui.theme.WendellMae_AlphsHotelTheme

class ReviewsPage : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WendellMae_AlphsHotelTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    HotelDetails(
                        name = "Android",
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun HotelDetails(name: String, modifier: Modifier = Modifier) {
//    LazyColumn (
//        modifier = modifier.fillMaxSize()
//    ){
//        Row {
//            Text(
//                text = "Hotel Details",
//                modifier = Modifier.padding(16.dp)
//            )
//        }
//
//    }
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview2() {
    WendellMae_AlphsHotelTheme {
        HotelDetails("Android")
    }
}