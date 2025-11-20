package com.marvapps.verodigitalsolutionsandroidtask.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import com.marvapps.verodigitalsolutionsandroidtask.R
import com.marvapps.verodigitalsolutionsandroidtask.data.local.db.entity.TaskEntity
import com.marvapps.verodigitalsolutionsandroidtask.navigation.ScreenNames
import com.marvapps.verodigitalsolutionsandroidtask.ui.components.TaskCard
import com.marvapps.verodigitalsolutionsandroidtask.util.isInternetAvailable
import com.marvapps.verodigitalsolutionsandroidtask.viewmodel.home.HomeState
import com.marvapps.verodigitalsolutionsandroidtask.viewmodel.home.HomeViewModel
import com.marvapps.verodigitalsolutionsandroidtask.viewmodel.home.HomeViewModelFactory


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(navController: NavHostController) {
    val homeViewModel: HomeViewModel =
        viewModel(factory = HomeViewModelFactory(LocalContext.current))

    val searchQuery by homeViewModel.searchQuery.collectAsState()
    val homeState by homeViewModel.homeState.collectAsState()
    val context = LocalContext.current
    val tasks: LazyPagingItems<TaskEntity> = homeViewModel.tasksFlow.collectAsLazyPagingItems()
    val navBackStackEntry by navController.currentBackStackEntryAsState()


    LaunchedEffect(navBackStackEntry) {
        val backStackEntry = navBackStackEntry
        backStackEntry?.savedStateHandle?.get<String>(ScreenNames.QR_SCAN_RESULT_KEY)
            ?.let { result ->
                backStackEntry.savedStateHandle.remove<String>(ScreenNames.QR_SCAN_RESULT_KEY)
                homeViewModel.onSearchQueryChange(result)
            }
    }

    LaunchedEffect(Unit) {
        if (!context.isInternetAvailable()) {
            Toast.makeText(context, context.getString(R.string.no_internet), Toast.LENGTH_SHORT)
                .show()
        } else {
            homeViewModel.syncTasks(context)
        }
    }

    Scaffold { innerPadding ->


        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {

            IconButton(
                modifier = Modifier
                    .align(Alignment.End)
                    .padding(end = 16.dp),
                onClick = {
                    homeViewModel.logOut(context = context)
                    navController.navigate(ScreenNames.Login) {
                        popUpTo(ScreenNames.Home) { inclusive = true }
                    }
                }) {
                Icon(
                    imageVector = Icons.Default.ExitToApp,
                    contentDescription = "Logout"
                )
            }

            SearchBarWithQR(
                searchQuery = searchQuery,
                onQueryChange = { homeViewModel.onSearchQueryChange(it) },
                onSearchAction = { },
                onQRClick = { navController.navigate(ScreenNames.QrScanner) }
            )

            PullToRefreshBox(
                isRefreshing = homeState is HomeState.Loading,
                onRefresh = {
                    if (!context.isInternetAvailable()) {
                        print(homeState.toString())
                        homeViewModel.makeSuccessHomeStateStatus()
                        print(homeState.toString())
                        Toast.makeText(
                            context,
                            context.getString(R.string.no_internet),
                            Toast.LENGTH_SHORT
                        )
                            .show()
                    } else {
                        homeViewModel.syncTasks(context)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentWidth(Alignment.CenterHorizontally)
            ) {

                when (homeState) {
                    is HomeState.Error -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState()),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(32.dp)
                            ) {
                                Text(
                                    text = "Error: ${(homeState as HomeState.Error).dataError.error.message}",
                                    color = Color.Red,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Button(onClick = { homeViewModel.syncTasks(context) }) {
                                    Text(stringResource(R.string.retry))
                                }
                            }
                        }
                    }

                    is HomeState.Success, is HomeState.Idle -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(
                                count = tasks.itemCount,
                                key = tasks.itemKey { it.task }
                            ) { index ->
                                val task = tasks[index]
                                task?.let {
                                    TaskCard(task = it)
                                }
                            }
                        }
                        when (tasks.loadState.refresh) {
                            is LoadState.Loading -> {
                                Column(
                                    modifier = Modifier.fillMaxSize(),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    CircularProgressIndicator()
                                    Text(text = stringResource(R.string.loading_tasks))
                                }
                            }

                            is LoadState.Error -> {
                                val error = (tasks.loadState.refresh as LoadState.Error).error
                                Column(
                                    modifier = Modifier.fillMaxSize(),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    val errorMessage =
                                        error.message ?: stringResource(R.string.unknown_error)
                                    Text(
                                        text = stringResource(
                                            R.string.loading_error_with_message,
                                            errorMessage
                                        ),
                                        color = Color.Red,
                                        modifier = Modifier.padding(16.dp)
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Button(onClick = tasks::retry) {
                                        Text(stringResource(R.string.retry))
                                    }
                                }
                            }

                            else -> {}
                        }

                        when (tasks.loadState.append) {
                            is LoadState.Loading -> {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(8.dp),
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    CircularProgressIndicator(modifier = Modifier.width(32.dp))
                                }
                            }

                            is LoadState.Error -> {
                                Snackbar(
                                    action = {
                                        Button(onClick = tasks::retry) {
                                            Text(
                                                stringResource(
                                                    R.string.retry
                                                )
                                            )
                                        }
                                    },
                                    modifier = Modifier.padding(16.dp)
                                ) {
                                    Text(text = stringResource(R.string.paging_load_error))
                                }
                            }

                            else -> {}
                        }

                    }

                    else -> {}
                }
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