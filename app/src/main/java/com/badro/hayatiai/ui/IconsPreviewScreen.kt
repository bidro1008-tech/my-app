package com.badro.hayatiai.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.badro.hayatiai.R

@Composable
fun IconsPreviewScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Preview Icons & Drawables")

        Image(painter = painterResource(id = R.mipmap.ic_notification), contentDescription = "ic_notification")
        Image(painter = painterResource(id = R.mipmap.ic_notification_foreground), contentDescription = "ic_notification_foreground")
        Image(painter = painterResource(id = R.mipmap.ic_notification_round), contentDescription = "ic_notification_round")

        Image(painter = painterResource(id = R.drawable.ic_notification_background), contentDescription = "ic_notification_background")
        Image(painter = painterResource(id = R.drawable.ic_notification_foreground), contentDescription = "ic_notification_foreground")
        Image(painter = painterResource(id = R.drawable.outline_10k_24), contentDescription = "outline_10k_24")
    }
}


