package com.dynamictable.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.dynamictable.ui.theme.DynamicTableTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            DynamicTableTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    DynamicTableApp()
                }
            }
        }
    }
}

@Composable
fun DynamicTableApp() {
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
            TableScreen(rows = rows, columns = columns)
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
