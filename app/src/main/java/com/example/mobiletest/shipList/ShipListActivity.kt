package com.example.mobiletest.shipList

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.mobiletest.model.entry.Airline
import com.example.mobiletest.model.entry.Airport
import com.example.mobiletest.model.entry.Segment
import com.example.mobiletest.model.entry.ShipResponse

class ShipListActivity : ComponentActivity() {
    companion object {
        private const val TAG = "ShipListActivity"
    }

    private val viewModel: ShipListViewModel by viewModels()
    private var isFirstLoad = true
    private var isConfigChange = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        isConfigChange = savedInstanceState != null
        setContent {
            ShipListScreen()
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.loadShipData(isFirstLoad && !isConfigChange)
        isFirstLoad = false
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun ShipListScreen() {
        val shipResponse by viewModel.shipResponse.collectAsStateWithLifecycle()
        val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
        val error by viewModel.error.collectAsStateWithLifecycle()

        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("列表") },
                    navigationIcon = {
                        IconButton(onClick = { this@ShipListActivity.finish() }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                        }
                    },
                )
            },
        ) { paddingValues ->
            when {
                isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                error != null -> Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column {
                        Text("网络加载失败")
                        Button(onClick = { viewModel.loadShipData(forceLoad = true) }) {
                            Text("点击重试")
                        }
                    }
                }

                shipResponse != null -> ShipList(shipResponse!!, paddingValues)
            }
        }
    }

    @Composable
    fun ShipList(shipResponse: ShipResponse, paddingValues: PaddingValues) {
        LaunchedEffect(Unit) {
            Log.i(TAG, "ShipList 页面数据刷新: $shipResponse")
        }
        Column(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
            Header(shipResponse)
            LazyColumn(
                modifier = Modifier.weight(1f)
            ) {
                items(shipResponse.segments.size) { index ->
                    SegmentItem(segment = shipResponse.segments[index])
                }
            }
        }
    }

    @Composable
    fun Header(shipResponse: ShipResponse) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = "shipReference: ${shipResponse.shipReference}",
                modifier = Modifier.padding(bottom = 8.dp)
            )
            Text(
                text = "shipToken: ${shipResponse.shipToken}",
                modifier = Modifier.padding(bottom = 8.dp)
            )
            Text(
                text = "canIssueTicketChecking: ${shipResponse.canIssueTicketChecking}",
                modifier = Modifier.padding(bottom = 8.dp)
            )
            Text(
                text = "expiryTime: ${shipResponse.expiryTime}",
                modifier = Modifier.padding(bottom = 8.dp)
            )
            Text(
                text = "duration: ${shipResponse.duration}秒"
            )
        }
    }

    @Composable
    fun SegmentItem(segment: Segment) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = "id: ${segment.id}",
                modifier = Modifier.padding(bottom = 8.dp)
            )
            SegmentRow(segment.originAndDestinationPair)
        }
    }

    @Composable
    fun SegmentRow(segment: Airline) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp),
                horizontalAlignment = Alignment.Start
            ) {
                Text(
                    text = "起点：${segment.originCity}",
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                AirPort(segment.origin)
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 8.dp),
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = "终点：${segment.destinationCity}",
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                AirPort(segment.destination)
            }
        }
    }

    @Composable
    private fun AirPort(airport: Airport) {
        Text(
            text = airport.code,
            fontSize = 12.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = airport.url,
            fontSize = 12.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = airport.displayName,
            fontSize = 12.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}