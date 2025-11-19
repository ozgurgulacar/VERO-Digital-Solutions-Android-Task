package com.marvapps.verodigitalsolutionsandroidtask.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.marvapps.verodigitalsolutionsandroidtask.R
import com.marvapps.verodigitalsolutionsandroidtask.ui.components.TaskCard
import com.marvapps.verodigitalsolutionsandroidtask.util.isInternetAvailable
import com.marvapps.verodigitalsolutionsandroidtask.viewmodel.home.HomeState
import com.marvapps.verodigitalsolutionsandroidtask.viewmodel.home.HomeViewModel

@Composable
fun HomeScreen(
    homeViewModel: HomeViewModel = viewModel()
) {
    val searchQuery by homeViewModel.searchQuery
    val homeState by homeViewModel.homeState.collectAsState()
    val context = LocalContext.current



    LaunchedEffect("key") {
        if (!context.isInternetAvailable()) {
            Toast.makeText(context, "No internet connection", Toast.LENGTH_SHORT).show()
        } else {
            homeViewModel.getTasks(context)
        }
    }

    Scaffold { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {

            SearchBarWithQR(
                searchQuery = searchQuery,
                onQueryChange = { homeViewModel.onSearchQueryChange(it) },
                onSearchAction = { },
                onQRClick = { }
            )

            when (homeState) {
                is HomeState.Loading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
                }

                is HomeState.Error -> {
                    Text(
                        text = "Error: ${(homeState as HomeState.Error).dataError.error.message}",
                        color = Color.Red,
                        modifier = Modifier.padding(16.dp)
                    )
                }

                is HomeState.Success -> {
                    val tasks = (homeState as HomeState.Success).dataSuccess
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(tasks) { task ->
                            TaskCard(task = task)
                        }
                    }
                }

                else -> {}
            }

        }
    }


}


@Composable
fun SearchBarWithQR(
    searchQuery: String,
    onQueryChange: (String) -> Unit,
    onSearchAction: () -> Unit,
    onQRClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        SearchBar(
            query = searchQuery,
            onQueryChange = onQueryChange,
            onSearchAction = onSearchAction,
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 56.dp)
        )

        Spacer(modifier = Modifier.width(8.dp))

        IconButton(
            onClick = onQRClick,
            modifier = Modifier
                .height(56.dp)
                .width(56.dp)
                .background(
                    color = Color(0xFFF1F1F1),
                    shape = RoundedCornerShape(24.dp)
                )
        ) {
            Icon(
                imageVector = Icons.Default.QrCodeScanner,
                contentDescription = "QR Scanner",
                tint = Color.Gray
            )
        }
    }
}


@Composable
fun SearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onSearchAction: () -> Unit,
    modifier: Modifier = Modifier
) {
    TextField(
        value = query,
        onValueChange = onQueryChange,
        placeholder = { Text(stringResource(R.string.search_hint), color = Color.Gray) },
        singleLine = true,
        modifier = modifier
            .background(
                color = Color(0xFFF1F1F1),
                shape = RoundedCornerShape(24.dp)
            ),
        leadingIcon = {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = "Search",
                tint = Color.Gray
            )
        },
        keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { onSearchAction() })
    )
}