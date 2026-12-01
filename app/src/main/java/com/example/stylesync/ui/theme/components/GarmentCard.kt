package com.example.stylesync.ui.theme.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.stylesync.ui.components.GarmentImage

@Composable
fun GarmentCard(
    garmentName: String,
    category: String,
    colorHex: String,
    onClick: () -> Unit,
    imageUri: String = "",
    imageUrl: String = ""
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
            .clickable { onClick() }
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            GarmentImage(
                imageUri = imageUri,
                imageUrl = imageUrl,
                modifier = Modifier.fillMaxWidth().height(100.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = garmentName, style = MaterialTheme.typography.titleMedium)
            Text(text = categoryDisplayName(category), style = MaterialTheme.typography.bodySmall)
            Spacer(modifier = Modifier.height(4.dp))
            ColorChip(colorHex = colorHex)
        }
    }
}