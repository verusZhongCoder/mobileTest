package com.example.mobiletest.main

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.mobiletest.shipList.ShipListActivity
import com.example.mobiletest.ui.theme.MobileTestTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MobileTestTheme {
                Scaffold(modifier = Modifier.Companion.fillMaxSize()) { _ ->
                    Greeting()
                }
            }
        }
    }

    @Composable
    fun Greeting() {
        Button(
            onClick = {
                val intent = Intent(this, ShipListActivity::class.java)
                startActivity(intent)
            },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.Companion
                .padding(top = 100.dp)
                .fillMaxWidth()
                .wrapContentWidth(Alignment.Companion.CenterHorizontally)
                .size(128.dp, 56.dp)
        ) {
            Text(
                text = "列表",
            )
        }
    }

}