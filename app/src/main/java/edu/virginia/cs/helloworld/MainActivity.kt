package edu.virginia.cs.helloworld

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DisplayMode
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import edu.virginia.cs.helloworld.model.Game
import edu.virginia.cs.helloworld.model.GamesDatabase
import edu.virginia.cs.helloworld.model.GamesRepository
import edu.virginia.cs.helloworld.ui.theme.HelloWorldTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

class MainActivity : ComponentActivity() {
    private val gamesRepository by lazy {
        GamesRepository(GamesDatabase.getDatabase(applicationContext).gameDao())
    }

    @Suppress("UNCHECKED_CAST")
    private val viewModel by viewModels<MainActivityViewModel>(
        factoryProducer = {
            object : ViewModelProvider.Factory {
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return MainActivityViewModel(gamesRepository) as T
                }
            }
        }
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        viewModel.getGameScores(true, Date())

        enableEdgeToEdge()
        setContent {
            HelloWorldTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Surface(modifier = Modifier.padding(innerPadding)) {
                        MainScreenContent(viewModel)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreenContent(viewModel: MainActivityViewModel) {
    val searchState by viewModel.searchState.collectAsState()
    val games by viewModel.gamesState.collectAsState()
    val state = rememberPullToRefreshState()

    PullToRefreshBox(
        isRefreshing = searchState.isLoading,
        onRefresh = {viewModel.getGameScores(searchState.isMens, searchState.date)},
        state = state
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                Text(
                    text = "NCAA Basketball Scoreboard",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
            }
            item {
                GenderToggle(searchState.isMens) {
                    viewModel.toggleGender()
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
            item {
                DatePickerFieldToModal(
                    currentDate = searchState.date,
                    onDateSelected = { newDate ->
                        viewModel.updateDate(newDate)
                    }
                )
                Spacer(modifier = Modifier.height(16.dp))
            }
            if (searchState.isLoading) {
                item {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        CircularProgressIndicator()
                    }
                }
            } else {
                items(games) { game ->
                    GameScoreboardItem(game)
                }
            }

        }
    }
}

@Composable
fun GameScoreboardItem(game: Game) {
    val backgroundColor = MaterialTheme.colorScheme.primary

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
            .background(backgroundColor, RoundedCornerShape(8.dp))
            .padding(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier
                    .weight(0.65f)
                    .fillMaxHeight()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = game.awayName,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = if (game.awayWinner) FontWeight.Bold else FontWeight.Normal
                        ),
                        color = Color.White
                    )
                    Text(
                        text = game.awayScore,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = if (game.awayWinner) FontWeight.Bold else FontWeight.Normal
                        ),
                        color = Color.White
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth().padding(8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = game.homeName,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = if (game.homeWinner) FontWeight.Bold else FontWeight.Normal
                        ),
                        color = Color.White
                    )
                    Text(
                        text = game.homeScore,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = if (game.homeWinner) FontWeight.Bold else FontWeight.Normal
                        ),
                        color = Color.White
                    )
                }
            }
            Column(
                modifier = Modifier
                    .weight(0.35f)
                    .fillMaxHeight(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                when (game.gameState) {
                    "final" -> {
                        Row (
                            modifier = Modifier.fillMaxWidth().padding(10.dp),
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "Final",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White
                            )
                        }
                    }
                    "pre" -> {
                        Row (
                            modifier = Modifier.fillMaxWidth().padding(10.dp),
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = game.date,
                                style = MaterialTheme.typography.bodyLarge,
                                color = Color.White
                            )
                        }
                        Row (
                            modifier = Modifier.fillMaxWidth().padding(10.dp),
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = game.time,
                                style = MaterialTheme.typography.bodyLarge,
                                color = Color.White
                            )
                        }
                    }
                    "live" -> {
                        Row (
                            modifier = Modifier.fillMaxWidth().padding(10.dp),
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = game.timeRemaining,
                                style = MaterialTheme.typography.bodyLarge,
                                color = Color.White
                            )
                        }
                        Row (
                            modifier = Modifier.fillMaxWidth().padding(10.dp),
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = game.currentPeriod,
                                style = MaterialTheme.typography.bodyLarge,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GenderToggle(
    isMens: Boolean,
    onToggle: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
            .background(Color.LightGray, shape = MaterialTheme.shapes.medium),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        Text(
            text = "Mens",
            modifier = Modifier
                .weight(1f)
                .clickable { onToggle(true) }
                .background(if (isMens) MaterialTheme.colorScheme.primary else Color.Transparent, shape = MaterialTheme.shapes.medium)
                .padding(8.dp),
            color = if (isMens) Color.White else Color.Black
        )
        Text(
            text = "Womens",
            modifier = Modifier
                .weight(1f)
                .clickable { onToggle(false) }
                .background(if (!isMens) MaterialTheme.colorScheme.primary else Color.Transparent, shape = MaterialTheme.shapes.medium)
                .padding(8.dp),
            color = if (!isMens) Color.White else Color.Black
        )
    }
}

//Below code from here: https://developer.android.com/develop/ui/compose/components/datepickers
@Composable
fun DatePickerFieldToModal(
    currentDate: Date,
    onDateSelected: (Date) -> Unit,
    modifier: Modifier = Modifier
) {
    val selectedDate by remember { mutableStateOf<Long?>(null) }
    var showModal by remember { mutableStateOf(false) }

    OutlinedTextField(
        value = convertMillisToDate(currentDate.time),
        onValueChange = { },
        label = { Text("Date") },
        placeholder = { Text("MM/DD/YYYY") },
        trailingIcon = {
            Icon(Icons.Default.DateRange, contentDescription = "Select date")
        },
        modifier = modifier
            .fillMaxWidth()
            .pointerInput(selectedDate) {
                awaitEachGesture {
                    // Modifier.clickable doesn't work for text fields, so we use Modifier.pointerInput
                    // in the Initial pass to observe events before the text field consumes them
                    // in the Main pass.
                    awaitFirstDown(pass = PointerEventPass.Initial)
                    val upEvent = waitForUpOrCancellation(pass = PointerEventPass.Initial)
                    if (upEvent != null) {
                        showModal = true
                    }
                }
            }
    )

    if (showModal) {
        DatePickerModal(
            currentDate = currentDate,
            onDateSelected = { newDate ->
                onDateSelected(newDate)
                showModal = false
            },
            onDismiss = { showModal = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DatePickerModal(
    currentDate: Date,
    onDateSelected: (Date) -> Unit,
    onDismiss: () -> Unit
) {
    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = currentDate.time,
        initialDisplayMode = DisplayMode.Input
    )

    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = {
                datePickerState.selectedDateMillis?.let { selectedMillis ->
                    onDateSelected(Date(selectedMillis))
                }
                onDismiss()
            }) {
                Text("OK")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    ) {
        DatePicker(state = datePickerState)
    }
}

fun convertMillisToDate(millis: Long): String {
    val formatter = SimpleDateFormat("MM-dd-yyyy", Locale.getDefault())
    formatter.timeZone = TimeZone.getTimeZone("UTC")
    return formatter.format(Date(millis))
}