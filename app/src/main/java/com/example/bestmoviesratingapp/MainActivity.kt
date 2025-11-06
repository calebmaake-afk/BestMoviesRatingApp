package com.example.bestmoviesratingapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bestmoviesratingapp.ui.theme.BestMoviesRatingAppTheme
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            BestMoviesRatingApp()
        }
    }
}

@Composable
fun BestMoviesRatingApp() {
    var currentScreen by remember { mutableStateOf("splash") }


// Dynamic movie lists for the example a user is going to see once the review the results
    val movieTitles = remember { mutableStateListOf("The Godfather", "The Dark Knight", "Pulp Fiction") }
    val directors = remember { mutableStateListOf("Francis Ford Coppola", "Christopher Nolan", "Quentin Tarantino") }
    val ratings = remember { mutableStateListOf(5, 5, 4) }
    val comments = remember { mutableStateListOf(
        "A masterpiece of cinema.",
        "Brilliant and intense.",
        "Quirky and captivating."
    ) }

    when (currentScreen) {
        "splash" -> SplashScreen { currentScreen = "main" }
        "main" -> MainScreen(movieTitles, directors, ratings, comments) { screen ->
            currentScreen = screen
        }
        "review" -> ReviewScreen(movieTitles, directors, ratings, comments) { screen ->
            currentScreen = screen
        }
    }


}

// Splash Screen
@Composable
fun SplashScreen(onFinish: () -> Unit) {
    LaunchedEffect(true) {
        delay(3000)
        onFinish()
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "Best Movie Rating App",
            color = Color.White,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
    }
}

// Main Screen
@Composable
fun MainScreen(
    titles: MutableList<String>,
    directors: MutableList<String>,
    ratings: MutableList<Int>,
    comments: MutableList<String>,
    navigate: (String) -> Unit
) {
    var showDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .border(2.dp, Color.Gray, RoundedCornerShape(8.dp))
                .padding(16.dp)
        ) {
            Text(
                text = "Welcome to the Best Movie Rating App!!!!",
                textAlign = TextAlign.Center,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(30.dp))

        Button(onClick = { showDialog = true }) {
            Text("Add Movie")
        }

        Spacer(modifier = Modifier.height(15.dp))

        Button(onClick = { navigate("review") }) {
            Text("View Reviews")
        }

        Spacer(modifier = Modifier.height(15.dp))

    }

// Dialog to add movie
    if (showDialog) {
        AddMovieDialog(
            onDismiss = { showDialog = false },
            onAdd = { title, director, rating, comment ->
                titles.add(title)
                directors.add(director)
                ratings.add(rating)
                comments.add(comment)
                showDialog = false
            }
        )
    }


}

// Add Movie Dialog
@Composable
fun AddMovieDialog(onDismiss: () -> Unit, onAdd: (String, String, Int, String) -> Unit) {
    var title by remember { mutableStateOf("") }
    var director by remember { mutableStateOf("") }
    var ratingText by remember { mutableStateOf("") }
    var comment by remember { mutableStateOf("") }


    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add New Movie") },
        text = {
            Column {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title") }
                )
                OutlinedTextField(
                    value = director,
                    onValueChange = { director = it },
                    label = { Text("Director") }
                )
                OutlinedTextField(
                    value = ratingText,
                    onValueChange = { ratingText = it },
                    label = { Text("Rating (1-5)") }
                )
                OutlinedTextField(
                    value = comment,
                    onValueChange = { comment = it },
                    label = { Text("Comment") }
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                val rating = ratingText.toIntOrNull() ?: 0
                if (title.isNotBlank() && director.isNotBlank() && rating in 1..5 && comment.isNotBlank()) {
                    onAdd(title, director, rating, comment)
                }
            }) {
                Text("Add")
            }
        },
        dismissButton = {
            Button(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )


}

// Review Screen
@Composable
fun ReviewScreen(
    titles: MutableList<String>,
    directors: MutableList<String>,
    ratings: MutableList<Int>,
    comments: MutableList<String>,
    navigate: (String) -> Unit
) {
    val average = if (ratings.isNotEmpty()) ratings.sum().toDouble() / ratings.size else 0.0
    val color =
        if (average >= 4.5) Color(0xFF2E7D32) else if (average >= 3.5) Color(0xFFFFA000) else Color.Red


    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(

            text = "Movie Reviews",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "Average Rating: %.1f".format(average),
            color = color,
            fontSize = 18.sp,
            fontWeight = FontWeight.Medium
        )


        Spacer(modifier = Modifier.height(10.dp))

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            itemsIndexed(titles) { index, title ->
                Card(
                    modifier = Modifier
                        .padding(8.dp)
                        .fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("$title - ${directors[index]}", fontWeight = FontWeight.Bold)
                        Text("Rating: ${ratings[index]} ⭐")
                        Text(comments[index])
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Button(onClick = { navigate("main") }) {
                Text("Back")
            }
            Button(onClick = { navigate("splash") }) {
                Text("Exit App")
            }
            Button(onClick = {
                titles.clear()
                directors.clear()
                ratings.clear()
                comments.clear()
            }) {
                Text("Clear All Movies")
            }
        }
    }

}
