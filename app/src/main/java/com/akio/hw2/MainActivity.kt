package com.akio.hw2

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import com.akio.hw2.ui.theme.HW2Theme
import androidx.compose.material3.Surface
import androidx.core.app.NotificationCompat

class MainActivity : ComponentActivity() {
    private val gallery: GalleryViewModel by viewModels()
    private var selectedNumber = 0
    private val permissionRequest = registerForActivityResult(ActivityResultContracts.RequestPermission()) {
        showPhotoNumber(selectedNumber)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        selectedNumber = savedInstanceState?.getInt("selectedNumber") ?: 0
        setContent {
            HW2Theme {
                Surface {
                    GalleryScreen(gallery.state, gallery::loadPage, ::onPhotoClick)
                }
            }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putInt("selectedNumber", selectedNumber)
        super.onSaveInstanceState(outState)
    }

    private fun onPhotoClick(number: Int) {
        selectedNumber = number
        // просим разрешение, когда пользователь нажимает на фото
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            permissionRequest.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            showPhotoNumber(number)
        }
    }

    private fun showPhotoNumber(number: Int) {
        val text = getString(R.string.photo_number, number)
        val manager = getSystemService(NotificationManager::class.java)
        val channelId = "selected_photos"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            manager.createNotificationChannel(
                NotificationChannel(channelId, getString(R.string.channel_name), NotificationManager.IMPORTANCE_DEFAULT)
            )
        }
        if (manager.areNotificationsEnabled()) {
            val notification = NotificationCompat.Builder(this, channelId)
                .setSmallIcon(android.R.drawable.ic_menu_gallery)
                .setContentTitle(getString(R.string.app_name))
                .setContentText(text)
                .build()
            manager.notify(number, notification)
        } else {
            Toast.makeText(this, text, Toast.LENGTH_SHORT).show()
        }
    }
}
