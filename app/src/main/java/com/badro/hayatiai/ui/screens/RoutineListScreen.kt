package com.badro.hayatiai.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import com.badro.hayatiai.data.model.Routine
import viewmodel.RoutineViewModel

@Composable
fun RoutineListScreen(viewModel: RoutineViewModel) {
    val pagingItems = viewModel.routinesFlow.collectAsLazyPagingItems()
    val listState = rememberLazyListState()

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize()
        ) {
            items(pagingItems.itemCount) { index ->
                val routine = pagingItems[index]
                routine?.let {
                    RoutineRow(it)
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                }
            }

            // Footer for different loading states
            item {
                when {
                    pagingItems.loadState.refresh is LoadState.Loading -> {
                        LoadingView("جاري تحميل البيانات ...")
                    }
                    pagingItems.loadState.append is LoadState.Loading -> {
                        LoadingView("جاري تحميل المزيد ...")
                    }
                    pagingItems.loadState.refresh is LoadState.Error -> {
                        val e = (pagingItems.loadState.refresh as LoadState.Error).error
                        ErrorView(
                            message = "فشل التحميل: ${e.localizedMessage}",
                            onRetry = { pagingItems.retry() }
                        )
                    }
                    pagingItems.loadState.append is LoadState.Error -> {
                        val e = (pagingItems.loadState.append as LoadState.Error).error
                        ErrorView(
                            message = "حدث خطأ أثناء تحميل المزيد: ${e.localizedMessage}",
                            onRetry = { pagingItems.retry() }
                        )
                    }
                    pagingItems.loadState.append is LoadState.NotLoading &&
                            pagingItems.loadState.refresh is LoadState.NotLoading &&
                            pagingItems.itemCount == 0 -> {
                        EmptyView()
                    }
                }
            }
        }
    }
}

@Composable
private fun RoutineRow(routine: Routine) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp)
    ) {
        Text(
            text = routine.interests,
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "روتين يومي: ${routine.dailyRoutine}",
            style = MaterialTheme.typography.bodyMedium
        )
        Text(
            text = "روتين أسبوعي: ${routine.weeklyRoutine}",
            style = MaterialTheme.typography.bodyMedium
        )
        Text(
            text = "روتين شهري: ${routine.monthlyRoutine}",
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
private fun LoadingView(message: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator()
            Spacer(Modifier.height(8.dp))
            Text(message)
        }
    }
}

@Composable
private fun ErrorView(message: String, onRetry: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(message, color = MaterialTheme.colorScheme.error)
        Spacer(Modifier.height(8.dp))
        Button(onClick = onRetry) {
            Text("إعادة المحاولة")
        }
    }
}

@Composable
private fun EmptyView() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Text("لا توجد عناصر")
    }
}
