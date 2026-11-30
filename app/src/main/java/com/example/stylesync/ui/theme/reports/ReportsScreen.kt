package com.example.stylesync.ui.theme.reports

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.stylesync.R

@Composable
fun ReportsScreen() {
    Column(modifier = Modifier.padding(16.dp).fillMaxSize(), verticalArrangement = Arrangement.Center) {
        Text(stringResource(R.string.reports_title))
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = { /* Lógica simulada de descarga PDF */ }, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.reports_weekly_pdf))
        }
        Spacer(modifier = Modifier.height(8.dp))
        Button(onClick = { /* Lógica simulada de descarga CSV */ }, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.reports_inventory_csv))
        }
    }
}