package com.shulepearl.app.data.services

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.shulepearl.app.R
import com.shulepearl.app.domain.repository.UserRepository
import com.shulepearl.app.presentation.MainActivity
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class ShulePearlMessagingService : FirebaseMessagingService() {
    
    @Inject
    lateinit var userRepository: UserRepository
    
    private val serviceScope = CoroutineScope(Dispatchers.IO)
    
    override fun onNewToken(token: String) {
        super.onNewToken(token)
        
        // Update FCM token in user profile
        serviceScope.launch {
            try {
                userRepository.updateFcmToken(token)
            } catch (e: Exception) {
                // Handle error silently
            }
        }
    }
    
    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)
        
        // Handle different types of notifications
        val notificationType = remoteMessage.data["type"] ?: "general"
        
        when (notificationType) {
            "live_stream" -> handleLiveStreamNotification(remoteMessage)
            "post_like" -> handlePostLikeNotification(remoteMessage)
            "comment" -> handleCommentNotification(remoteMessage)
            "marketplace" -> handleMarketplaceNotification(remoteMessage)
            "community" -> handleCommunityNotification(remoteMessage)
            "distress" -> handleDistressNotification(remoteMessage)
            else -> handleGeneralNotification(remoteMessage)
        }
    }
    
    private fun handleLiveStreamNotification(remoteMessage: RemoteMessage) {
        val title = remoteMessage.data["title"] ?: "Live Stream Started"
        val body = remoteMessage.data["body"] ?: "Someone is going live!"
        val streamId = remoteMessage.data["streamId"]
        
        showNotification(
            title = title,
            body = body,
            channelId = "live_streams",
            channelName = "Live Streams",
            importance = NotificationManager.IMPORTANCE_HIGH,
            data = mapOf("type" to "live_stream", "streamId" to streamId)
        )
    }
    
    private fun handlePostLikeNotification(remoteMessage: RemoteMessage) {
        val title = remoteMessage.data["title"] ?: "New Like"
        val body = remoteMessage.data["body"] ?: "Someone liked your post"
        val postId = remoteMessage.data["postId"]
        
        showNotification(
            title = title,
            body = body,
            channelId = "post_interactions",
            channelName = "Post Interactions",
            importance = NotificationManager.IMPORTANCE_DEFAULT,
            data = mapOf("type" to "post_like", "postId" to postId)
        )
    }
    
    private fun handleCommentNotification(remoteMessage: RemoteMessage) {
        val title = remoteMessage.data["title"] ?: "New Comment"
        val body = remoteMessage.data["body"] ?: "Someone commented on your post"
        val postId = remoteMessage.data["postId"]
        
        showNotification(
            title = title,
            body = body,
            channelId = "post_interactions",
            channelName = "Post Interactions",
            importance = NotificationManager.IMPORTANCE_DEFAULT,
            data = mapOf("type" to "comment", "postId" to postId)
        )
    }
    
    private fun handleMarketplaceNotification(remoteMessage: RemoteMessage) {
        val title = remoteMessage.data["title"] ?: "Marketplace Update"
        val body = remoteMessage.data["body"] ?: "New activity in marketplace"
        val listingId = remoteMessage.data["listingId"]
        
        showNotification(
            title = title,
            body = body,
            channelId = "marketplace",
            channelName = "Marketplace",
            importance = NotificationManager.IMPORTANCE_DEFAULT,
            data = mapOf("type" to "marketplace", "listingId" to listingId)
        )
    }
    
    private fun handleCommunityNotification(remoteMessage: RemoteMessage) {
        val title = remoteMessage.data["title"] ?: "Community Update"
        val body = remoteMessage.data["body"] ?: "New activity in your community"
        val communityId = remoteMessage.data["communityId"]
        
        showNotification(
            title = title,
            body = body,
            channelId = "communities",
            channelName = "Communities",
            importance = NotificationManager.IMPORTANCE_DEFAULT,
            data = mapOf("type" to "community", "communityId" to communityId)
        )
    }
    
    private fun handleDistressNotification(remoteMessage: RemoteMessage) {
        val title = remoteMessage.data["title"] ?: "⚠️ Urgent Alert"
        val body = remoteMessage.data["body"] ?: "Immediate attention required"
        val childId = remoteMessage.data["childId"]
        
        showNotification(
            title = title,
            body = body,
            channelId = "distress_alerts",
            channelName = "Distress Alerts",
            importance = NotificationManager.IMPORTANCE_HIGH,
            data = mapOf("type" to "distress", "childId" to childId),
            isUrgent = true
        )
    }
    
    private fun handleGeneralNotification(remoteMessage: RemoteMessage) {
        val title = remoteMessage.notification?.title ?: "ShulePearl"
        val body = remoteMessage.notification?.body ?: "You have a new notification"
        
        showNotification(
            title = title,
            body = body,
            channelId = "general",
            channelName = "General",
            importance = NotificationManager.IMPORTANCE_DEFAULT
        )
    }
    
    private fun showNotification(
        title: String,
        body: String,
        channelId: String,
        channelName: String,
        importance: Int,
        data: Map<String, String?> = emptyMap(),
        isUrgent: Boolean = false
    ) {
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        
        // Create notification channel for Android O and above
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(channelId, channelName, importance).apply {
                description = "Notifications for $channelName"
                if (isUrgent) {
                    setBypassDnd(true)
                    lockscreenVisibility = android.app.Notification.VISIBILITY_PUBLIC
                }
            }
            notificationManager.createNotificationChannel(channel)
        }
        
        // Create intent for notification tap
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            data.forEach { (key, value) ->
                putExtra(key, value)
            }
        }
        
        val pendingIntent = PendingIntent.getActivity(
            this, 
            System.currentTimeMillis().toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        // Build notification
        val notificationBuilder = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(R.drawable.ic_launcher_foreground) // You'll need to add this icon
            .setContentTitle(title)
            .setContentText(body)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setPriority(if (isUrgent) NotificationCompat.PRIORITY_HIGH else NotificationCompat.PRIORITY_DEFAULT)
        
        if (isUrgent) {
            notificationBuilder
                .setCategory(NotificationCompat.CATEGORY_ALARM)
                .setFullScreenIntent(pendingIntent, true)
                .setVibrate(longArrayOf(0, 1000, 500, 1000))
        }
        
        // Show notification
        notificationManager.notify(System.currentTimeMillis().toInt(), notificationBuilder.build())
    }
}
