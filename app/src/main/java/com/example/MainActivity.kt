package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import com.example.data.TaskDatabase
import com.example.data.TaskRepository
import com.example.ui.DailyFlowApp
import com.example.ui.DailyFlowViewModel
import com.example.ui.DailyFlowViewModelFactory
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Initialize Database & Repository
        val database = TaskDatabase.getDatabase(applicationContext)
        val repository = TaskRepository(database.taskDao)

        // Instantiate ViewModel
        val viewModelFactory = DailyFlowViewModelFactory(application, repository)
        val viewModel = ViewModelProvider(this, viewModelFactory)[DailyFlowViewModel::class.java]

        setContent {
            MyApplicationTheme {
                DailyFlowApp(viewModel = viewModel)
            }
        }
    }
}
