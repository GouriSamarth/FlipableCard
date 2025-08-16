package com.example.flipcards

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.flipcards.ui.theme.FlipCardsTheme
import kotlin.math.abs

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FlipCardsTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    FlippableCardDemo(
                        frontView = R.drawable.frontofimage, // put your own drawable here
                        backView = R.drawable.backofimage,   // put your own drawable here
                        modifier = Modifier
                            .padding(innerPadding)
                            .size(200.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun FlippableCardDemo(
    frontView: Int,
    backView: Int,
    modifier: Modifier = Modifier,
    sizes: List<String> = listOf("S", "M", "L", "XL", "XXL")
) {
    var flipped by remember { mutableStateOf(false) }  // flipping state
    var expanded by remember { mutableStateOf(false) }
    var selectedSize by remember { mutableStateOf<String?>(null) }
    val rotation by animateFloatAsState(
        targetValue = if (flipped) 180f else 0f,
        label = ""
    )

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        ElevatedCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .animateContentSize()
                .clickable { expanded = !expanded },
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            shape = RoundedCornerShape(32.dp)
        ) {

            Column(modifier = Modifier.padding(16.dp)) {

                if (!expanded) {
                    Row(verticalAlignment = Alignment.CenterVertically) {

                        FlippableImage(
                            frontView = frontView,
                            backView = backView,
                            rotation = rotation,
                            flipped = flipped,
                            onClick = { flipped = !flipped } // toggle flip
                        )

                        Spacer(modifier = Modifier.width(16.dp))

                        Column {
                            CardInfo(rotation)
                        }
                    }
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {

                        FlippableImage(
                            frontView = frontView,
                            backView = backView,
                            rotation = rotation,
                            flipped = flipped,
                            onClick = { flipped = !flipped }, // toggle flip
                            imageSize = 250.dp
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        CardInfo(rotation)

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "The items are available in all the sizes.",
                            style = MaterialTheme.typography.bodyLarge
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            sizes.forEach { size ->
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(Color.White)
                                        .border(
                                            width = if (selectedSize == size) 3.dp else 0.dp,
                                            color = if (selectedSize == size) Color.Blue else Color.Transparent,
                                            shape = CircleShape
                                        )
                                        .clickable { selectedSize = size },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = size,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.Black
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}


@Composable
fun FlippableImage(
    frontView: Int,
    backView: Int,
    rotation: Float,
    flipped: Boolean,
    onClick: () -> Unit,
    imageSize: Dp = 190.dp
) {
    Box(
        modifier = Modifier
            .clickable { onClick() }  // toggles flip
            .graphicsLayer {
                rotationY = rotation
                cameraDistance = 12 * density
            },
        contentAlignment = Alignment.Center
    ) {
        val imageRes = if (abs(rotation) <= 90) frontView else backView
        Image(
            painter = painterResource(id = imageRes),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(imageSize)
                .clip(RoundedCornerShape(16.dp))
        )
    }
}


@Composable
fun CardInfo(rotationValue: Float) {
    Box(modifier = Modifier.fillMaxWidth()) {
        // Column with main content
        Column(
            modifier = Modifier
                .align(Alignment.TopStart)

        ) {
            Text(
                text = if (abs(rotationValue) <= 90) "Front View" else "Back View",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "T-Shirt",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Price: $29",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = { /* handle click */ },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Blue,
                    contentColor = Color.White
                )
            ) { Text("Buy Now", fontSize = 15.sp) }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = { /* handle click */ },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                ,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Blue,
                    contentColor = Color.White
                )
            ) { Text("Add To Cart", fontSize = 15.sp) }
        }

        // Share icon fixed at top-right
        Icon(
            imageVector = Icons.Filled.Share,
            contentDescription = "Share",
            modifier = Modifier
                .size(24.dp)
                .align(Alignment.TopEnd) // fixed position
                .padding(16.dp),
            tint = Color.Gray
        )
    }
}
