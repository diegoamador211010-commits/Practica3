package com.example.clasesdemenus.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.clasesdemenus.R

@Composable
fun EmailScreen(navController: NavController) {
    Box(modifier = Modifier.fillMaxSize()
        .background(MaterialTheme.colorScheme.background)) {
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(Icons.Default.Email, contentDescription = "Email", modifier = Modifier.size(150.dp), tint = Color(0xFF2E7D32))
            Spacer(Modifier.height(16.dp))
            Text(stringResource(R.string.email), style = MaterialTheme.typography.headlineMedium)
        }
    }
}