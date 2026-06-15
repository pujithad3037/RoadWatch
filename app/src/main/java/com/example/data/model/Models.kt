package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.io.Serializable

enum class UserRole {
    REPORTER,      // Citizen
    VOLUNTEER,     // Community Repair / Volunteer
    ADMIN          // Government Authority
}

enum class ComplaintCategory(val displayName: String) {
    POTHOLE("Pothole"),
    ROAD_CRACK("Road Crack"),
    DRAINAGE_ISSUE("Drainage Issue"),
    GARBAGE("Garbage Accumulation"),
    STREET_LIGHT_FAILURE("Street Light Failure"),
    WATER_LOGGING("Water Logging"),
    OPEN_MANHOLE("Open Manhole"),
    ROAD_COLLAPSE("Road Collapse")
}

enum class DamageSeverity(val displayName: String) {
    LOW("Low"),
    MEDIUM("Medium"),
    HIGH("High"),
    CRITICAL("Critical")
}

enum class ComplaintStatus(val displayName: String) {
    PENDING("Submitted (Pending Verification)"),
    VERIFIED("Verified"),
    ASSIGNED("Assigned"),
    UNDER_REPAIR("Under Repair"),
    COMPLETED("Completed & Repaired"),
    REJECTED_FAKE("Rejected (Spam / Fake)")
}

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: String,
    val fullName: String,
    val email: String,
    val phone: String,
    val role: String, // UserRole enum name
    val profileImage: String,
    val points: Int = 0,
    val badges: String = "", // Comma-separated badge names
    val accountStatus: String = "ACTIVE" // ACTIVE, SUSPENDED
) : Serializable

@Entity(tableName = "complaints")
data class ComplaintEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val reporterId: String,
    val reporterName: String,
    val title: String,
    val description: String,
    val category: String, // ComplaintCategory enum name
    val severity: String, // DamageSeverity enum name
    val aiSeverity: String = "None",
    val aiConfidence: Float = 0.0f,
    val emergencyLevel: String = "Medium", // Low, Medium, High, Urgent
    val latitude: Double,
    val longitude: Double,
    val address: String,
    val accidentRiskScore: Int = 10, // 0 to 100 risk factor
    val status: String = "PENDING", // ComplaintStatus enum name
    val assignedToId: String? = null,
    val assignedToName: String? = null,
    val escalationLevel: Int = 0, // 0 = standard, 1 = reminder (3 days), 2 = escalated (7 days), 3 = critical (15 days)
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val beforeImageUrl: String,
    val progressImageUrl: String? = null,
    val afterImageUrl: String? = null,
    val verificationComments: String? = null,
    val verifiedBy: String? = null,
    val rating: Int = 0, // 0 is no feedback, 1-5 rating
    val ratingComments: String? = null
) : Serializable

@Entity(tableName = "timeline_events")
data class TimelineEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val complaintId: Int,
    val status: String,
    val notes: String,
    val imageUrl: String? = null,
    val updatedBy: String,
    val updatedAt: Long = System.currentTimeMillis()
) : Serializable

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: String?, // null if global broadcast
    val title: String,
    val message: String,
    val isRead: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
) : Serializable
