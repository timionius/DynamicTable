package com.dynamictable.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.dynamictable.data.RandomTableRepository
import com.dynamictable.domain.GenerateRandomTextsUseCase
import com.dynamictable.ui.theme.DynamicTableTheme
import kotlin.math.min

class MainActivity : ComponentActivity() {
    
    // Composition root: wire up dependencies
    private val tableRepository = RandomTableRepository()
    private val generateRandomTextsUseCase = GenerateRandomTextsUseCase(tableRepository)
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Compute smallest width in dp at runtime
        val configuration = resources.configuration
        val smallestWidthDp = min(
            configuration.screenWidthDp,
            configuration.screenHeightDp
        )
        
        setContent {
            DynamicTableTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    if (smallestWidthDp < 600) {
                        TabletRequiredMessage()
                    } else {
                        DynamicTableApp(generateRandomTextsUseCase)
                    }
                }
            }
        }
    }
}

@Composable
fun TabletRequiredMessage() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "This app requires a tablet",
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun DynamicTableApp(generateRandomTextsUseCase: GenerateRandomTextsUseCase) {
    val navController = rememberNavController()
    
    NavHost(
        navController = navController,
        startDestination = "config"
    ) {
        composable("config") {
            ConfigScreen(
                onBuildTable = { rows, columns ->
                    navController.navigate("table/$rows/$columns")
                }
            )
        }
        
        composable(
            route = "table/{rows}/{columns}",
            arguments = listOf(
                navArgument("rows") { type = NavType.IntType },
                navArgument("columns") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val rows = backStackEntry.arguments?.getInt("rows")?.toString() ?: ""
            val columns = backStackEntry.arguments?.getInt("columns")?.toString() ?: ""
            TableScreen(
                rows = rows,
                columns = columns,
                viewModelFactory = {
                    TableScreenViewModel(
                        rows = rows.toIntOrNull() ?: 1,
                        columns = columns.toIntOrNull() ?: 1,
                        generateRandomTexts = generateRandomTextsUseCase
                    )
                }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DefaultPreview() {
    DynamicTableTheme {
        ConfigScreen(
            onBuildTable = { _, _ -> }
        )
    }
}
