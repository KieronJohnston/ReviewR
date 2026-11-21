package com.example.reviewr

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.reviewr.ui.mylist.MyListScreen
import com.example.reviewr.ui.theme.ReviewRTheme

// App start
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ReviewRTheme {
                MyListScreen()
            }
        }
    }
}
