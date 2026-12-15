package com.example.ui.components

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.Navy900
import com.example.ui.theme.Teal500

private fun queryIsOnline(context: Context): Boolean {
  return try {
    val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
      ?: return true
    val network = cm.activeNetwork ?: return false
    val caps = cm.getNetworkCapabilities(network) ?: return false
    caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
  } catch (_: Exception) {
    true
  }
}

/**
 * Shows real device connectivity and confirms online laboratory mode.
 */
@Composable
fun OfflineStatusPill(modifier: Modifier = Modifier) {
  val context = LocalContext.current
  var isOnline by remember { mutableStateOf(queryIsOnline(context)) }
  var showInfoDialog by remember { mutableStateOf(false) }

  DisposableEffect(context) {
    val cm = try {
      context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
    } catch (_: Exception) {
      null
    }
    val callback = object : ConnectivityManager.NetworkCallback() {
      override fun onAvailable(network: Network) {
        isOnline = true
      }

      override fun onLost(network: Network) {
        isOnline = queryIsOnline(context)
      }
    }
    if (cm != null) {
      try {
        cm.registerDefaultNetworkCallback(callback)
      } catch (_: Exception) {
        // Ignore if unavailable in test environment
      }
    }
    onDispose {
      if (cm != null) {
        try {
          cm.unregisterNetworkCallback(callback)
        } catch (_: Exception) {
          // Ignore
        }
      }
    }
  }

  Surface(
    color = if (isOnline) Color(0xFF059669) else Color(0xFFF59E0B),
    shape = CircleShape,
    shadowElevation = 2.dp,
    modifier = modifier
      .clickable { showInfoDialog = true }
      .testTag("online_status_pill")
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
    ) {
      Icon(
        imageVector = if (isOnline) Icons.Default.CloudDone else Icons.Default.WifiOff,
        contentDescription = if (isOnline) "Online mode active" else "Internet connection required",
        tint = if (isOnline) Color.White else Navy900,
        modifier = Modifier.size(13.dp)
      )
      Spacer(modifier = Modifier.width(5.dp))
      Text(
        text = if (isOnline) "Online" else "No Signal",
        fontSize = 10.sp,
        fontWeight = FontWeight.Bold,
        color = if (isOnline) Color.White else Navy900
      )
    }
  }

  if (showInfoDialog) {
    AlertDialog(
      onDismissRequest = { showInfoDialog = false },
      containerColor = Color.White,
      shape = RoundedCornerShape(18.dp),
      title = {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Default.CheckCircle,
            contentDescription = null,
            tint = Color(0xFF059669),
            modifier = Modifier.size(22.dp)
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = if (isOnline) "Connected • Online Mode" else "Internet Connection Required",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = Navy900)
          )
        }
      },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = "Learn online with 55+ interactive science simulations, 3D guided practicals, AI research briefs, and clinical labs.",
            fontSize = 13.sp,
            color = Color(0xFF334155),
            lineHeight = 19.sp
          )
          Surface(
            color = Color(0xFFF0FDFA),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth()
          ) {
            Text(
              text = "An active internet connection is required for this online version.",
              fontSize = 12.sp,
              fontWeight = FontWeight.Medium,
              color = Color(0xFF115E59),
              modifier = Modifier.padding(10.dp)
            )
          }
        }
      },
      confirmButton = {
        Button(
          onClick = { showInfoDialog = false },
          colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF059669), contentColor = Color.White)
        ) {
          Text("Got it", fontWeight = FontWeight.Bold)
        }
      }
    )
  }
}
