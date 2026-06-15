package com.example.data.repository

import com.example.data.local.AppDatabase
import com.example.data.local.ComplaintDao
import com.example.data.local.NotificationDao
import com.example.data.local.TimelineDao
import com.example.data.local.UserDao
import com.example.data.model.ComplaintEntity
import com.example.data.model.NotificationEntity
import com.example.data.model.TimelineEventEntity
import com.example.data.model.UserEntity
import com.example.data.service.AiService
import com.example.data.service.AIDamageAnalysis
import com.example.data.service.AIRepairVerification
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import java.util.UUID

class RoadWatchRepository(private val db: AppDatabase) {

    private val userDao = db.userDao()
    private val complaintDao = db.complaintDao()
    private val timelineDao = db.timelineDao()
    private val notificationDao = db.notificationDao()

    // --- USER METHODS ---
    fun getUserFlow(userId: String): Flow<UserEntity?> = userDao.getUserByIdFlow(userId)

    suspend fun getUser(userId: String): UserEntity? = userDao.getUserById(userId)

    fun getLeaderboard(): Flow<List<UserEntity>> = userDao.getLeaderboardFlow()

    suspend fun insertUser(user: UserEntity) = userDao.insertUser(user)

    suspend fun updatePointsAndCheckRewards(userId: String, pointsToAdd: Int) {
        val currentUser = userDao.getUserById(userId) ?: return
        val newPoints = currentUser.points + pointsToAdd
        userDao.addPoints(userId, pointsToAdd)

        // Automatic Badge Progression
        val currentBadges = currentUser.badges.split(",").map { it.trim() }.filter { it.isNotEmpty() }.toMutableList()
        var badgeAdded = false

        fun addBadgeIfMissing(badge: String) {
            if (!currentBadges.contains(badge)) {
                currentBadges.add(badge)
                badgeAdded = true
            }
        }

        if (currentUser.role == "REPORTER") {
            if (newPoints >= 25) addBadgeIfMissing("Safety Champion")
            if (newPoints >= 60) addBadgeIfMissing("Super Reporter")
            if (newPoints >= 120) addBadgeIfMissing("Road Guardian")
        } else if (currentUser.role == "VOLUNTEER") {
            if (newPoints >= 30) addBadgeIfMissing("Verified Volunteer")
            if (newPoints >= 80) addBadgeIfMissing("Fast Responder")
            if (newPoints >= 150) addBadgeIfMissing("Community Hero")
            if (newPoints >= 250) addBadgeIfMissing("Top Contributor")
        }

        if (badgeAdded) {
            val badgeString = currentBadges.joinToString(", ")
            userDao.updateBadges(userId, badgeString)
            // Save Achievement Notification
            notificationDao.insertNotification(
                NotificationEntity(
                    userId = userId,
                    title = "New Badge Unlocked! 🏆",
                    message = "Congratulations! You have unlocked the '${currentBadges.last()}' badge based on your contribution activity!"
                )
            )
        }
    }

    suspend fun suspendUser(userId: String, isSuspended: Boolean) {
        val status = if (isSuspended) "SUSPENDED" else "ACTIVE"
        userDao.updateStatus(userId, status)
    }

    // --- COMPLAINT METHODS ---
    fun getAllComplaints(): Flow<List<ComplaintEntity>> = complaintDao.getAllComplaintsFlow()

    fun getComplaintById(id: Int): Flow<ComplaintEntity?> = complaintDao.getComplaintByIdFlow(id)

    fun getComplaintsByReporter(reporterId: String): Flow<List<ComplaintEntity>> =
        complaintDao.getComplaintsByReporterFlow(reporterId)

    fun getComplaintsByVolunteer(userId: String): Flow<List<ComplaintEntity>> =
        complaintDao.getComplaintsByVolunteerFlow(userId)

    /**
     * Submit Citizens report
     * Performs AI Duplicate verification, Risk compilation, and severity diagnostics
     */
    suspend fun submitComplaint(
        reporterId: String,
        reporterName: String,
        title: String,
        description: String,
        category: String,
        severity: String,
        emergencyLevel: String,
        latitude: Double,
        longitude: Double,
        address: String,
        beforeImageUrl: String,
        forceSubmit: Boolean = false
    ): SubmitResult {
        val allComplaints = complaintDao.getAllComplaintsFlow().firstOrNull() ?: emptyList()

        // 1. AI Duplicate Detection (100 Meter same-category threshold)
        val duplicate = AiService.checkDuplicateComplaint(latitude, longitude, category, allComplaints)
        if (duplicate != null && !forceSubmit) {
            return SubmitResult.DuplicateFound(duplicate)
        }

        // 2. AI Severity Detection
        val aiAnalysis = AiService.analyzeDamage(category, description, beforeImageUrl)

        // 3. AI Accident Risk Score compiler
        val riskScore = AiService.predictAccidentRisk(category, severity, duplicate != null)

        val complaint = ComplaintEntity(
            reporterId = reporterId,
            reporterName = reporterName,
            title = title,
            description = description,
            category = category,
            severity = severity,
            aiSeverity = aiAnalysis.aiSeverity,
            aiConfidence = aiAnalysis.confidence,
            emergencyLevel = emergencyLevel,
            latitude = latitude,
            longitude = longitude,
            address = address,
            accidentRiskScore = riskScore,
            status = "PENDING",
            beforeImageUrl = beforeImageUrl
        )

        val complaintId = complaintDao.insertComplaint(complaint).toInt()

        // Write Initial Timeline Entry
        timelineDao.insertEvent(
            TimelineEventEntity(
                complaintId = complaintId,
                status = "PENDING",
                notes = "Complaint submitted by citizen. AI Severity classified as '${aiAnalysis.aiSeverity}' (${String.format("%.1f", aiAnalysis.confidence)}% confidence). Accident Risk predicted is $riskScore/100.",
                imageUrl = beforeImageUrl,
                updatedBy = "System AI Engine"
            )
        )

        // General Broadcast Notification
        notificationDao.insertNotification(
            NotificationEntity(
                userId = null,
                title = "New Road Damage Reported ⚠️",
                message = "A new unresolved '$category' was reported at: $address. Damage is currently pending validation."
            )
        )

        // User specific reward notification
        notificationDao.insertNotification(
            NotificationEntity(
                userId = reporterId,
                title = "Complaint Submitted Successfully Checkpoint 🎉",
                message = "Your complaint for '$title' is successfully saved and logged. You earned 10 pending Points!"
            )
        )

        return SubmitResult.Success(complaintId)
    }

    /**
     * Community Verification Loop
     */
    suspend fun verifyComplaint(
        complaintId: Int,
        verifierId: String,
        verifierName: String,
        isGenuine: Boolean,
        comments: String,
        severityOverride: String? = null
    ) {
        val complaint = complaintDao.getComplaintById(complaintId) ?: return

        val nextStatus = if (isGenuine) "VERIFIED" else "REJECTED_FAKE"
        val updatedComplaint = complaint.copy(
            status = nextStatus,
            verificationComments = comments,
            verifiedBy = verifierName,
            severity = severityOverride ?: complaint.severity,
            updatedAt = System.currentTimeMillis()
        )

        complaintDao.updateComplaint(updatedComplaint)

        // Logging events
        timelineDao.insertEvent(
            TimelineEventEntity(
                complaintId = complaintId,
                status = nextStatus,
                notes = "Community volunteer validation: ${if (isGenuine) "Genuine Complaint (Verified)" else "Fake / Spam (Rejected)"}\nVerifier comments: $comments" +
                        (if (severityOverride != null) "\nSeverity updated by verifier to: $severityOverride" else ""),
                updatedBy = verifierName
            )
        )

        if (isGenuine) {
            // Citizen rewards +10
            updatePointsAndCheckRewards(complaint.reporterId, 10)
            // Volunteer rewards +15
            updatePointsAndCheckRewards(verifierId, 15)

            notificationDao.insertNotification(
                NotificationEntity(
                    userId = complaint.reporterId,
                    title = "Complaint Verified! 👍",
                    message = "Your report: '${complaint.title}' was verified by clean community moderators. You earned +10 reward points!"
                )
            )
        } else {
            notificationDao.insertNotification(
                NotificationEntity(
                    userId = complaint.reporterId,
                    title = "Complaint Closed ❌",
                    message = "Your report: '${complaint.title}' was reviewed and flagged as fake or span. Please submit valid issues."
                )
            )
        }
    }

    /**
     * Accept Repair Job by Volunteer
     */
    suspend fun acceptComplaintRepair(
        complaintId: Int,
        volunteerId: String,
        volunteerName: String
    ) {
        val complaint = complaintDao.getComplaintById(complaintId) ?: return
        val updated = complaint.copy(
            status = "ASSIGNED",
            assignedToId = volunteerId,
            assignedToName = volunteerName,
            updatedAt = System.currentTimeMillis()
        )
        complaintDao.updateComplaint(updated)

        timelineDao.insertEvent(
            TimelineEventEntity(
                complaintId = complaintId,
                status = "ASSIGNED",
                notes = "Repair job accepted by community group.",
                updatedBy = volunteerName
            )
        )

        notificationDao.insertNotification(
            NotificationEntity(
                userId = complaint.reporterId,
                title = "Volunteer Assigned 🛠️",
                message = "Great news! Champion volunteer group ($volunteerName) has taken on the assignment to repair '${complaint.title}'."
            )
        )
    }

    /**
     * Progressive Repair Report
     */
    suspend fun updateRepairProgress(
        complaintId: Int,
        volunteerName: String,
        notes: String,
        progressImageUri: String?
    ) {
        val complaint = complaintDao.getComplaintById(complaintId) ?: return
        val updated = complaint.copy(
            status = "UNDER_REPAIR",
            progressImageUrl = progressImageUri ?: complaint.progressImageUrl,
            updatedAt = System.currentTimeMillis()
        )
        complaintDao.updateComplaint(updated)

        timelineDao.insertEvent(
            TimelineEventEntity(
                complaintId = complaintId,
                status = "UNDER_REPAIR",
                notes = "Repair progress update: $notes",
                imageUrl = progressImageUri,
                updatedBy = volunteerName
            )
        )

        notificationDao.insertNotification(
            NotificationEntity(
                userId = complaint.reporterId,
                title = "Repair in Progress! 🚧",
                message = "The team is actively working on '${complaint.title}'. Progress note: $notes"
            )
        )
    }

    /**
     * Complete Repair with AI Before/After Visual Check
     */
    suspend fun completeRepair(
        complaintId: Int,
        volunteerId: String,
        volunteerName: String,
        notes: String,
        afterImageUri: String,
        forceCompletion: Boolean = false
    ): AIRepairVerification {
        val complaint = complaintDao.getComplaintById(complaintId) ?: return AIRepairVerification(false, 0f, "Database Error")

        // 1. Run AI Before/After Comparison diagnostics
        val aiVerify = AiService.verifyRepair(complaint.beforeImageUrl, afterImageUri, complaint.description)

        if (!aiVerify.success && !forceCompletion) {
            // Visual check failed - require revision/reupload unless forced by authority
            timelineDao.insertEvent(
                TimelineEventEntity(
                    complaintId = complaintId,
                    status = "UNDER_REPAIR",
                    notes = "AI Repair Verification failed: ${aiVerify.status} (${String.format("%.1f", aiVerify.confidence)}% confidence). Review requested.",
                    imageUrl = afterImageUri,
                    updatedBy = "System AI Engine"
                )
            )
            return aiVerify
        }

        // Complete the repair
        val updated = complaint.copy(
            status = "COMPLETED",
            afterImageUrl = afterImageUri,
            updatedAt = System.currentTimeMillis()
        )
        complaintDao.updateComplaint(updated)

        timelineDao.insertEvent(
            TimelineEventEntity(
                complaintId = complaintId,
                status = "COMPLETED",
                notes = "Repair successfully certified and completed! Notes: $notes. AI certification status: '${aiVerify.status}' (${String.format("%.1f", aiVerify.confidence)}% confidence).",
                imageUrl = afterImageUri,
                updatedBy = volunteerName
            )
        )

        // Points Allocation
        var pointsToAdd = 50 // Base points for completing a repair
        val wasQuick = (System.currentTimeMillis() - complaint.createdAt) < (2 * 1000 * 60 * 60 * 24) // 2 days
        if (wasQuick) {
            pointsToAdd += 20 // Early completion bonus!
        }

        updatePointsAndCheckRewards(volunteerId, pointsToAdd)

        notificationDao.insertNotification(
            NotificationEntity(
                userId = complaint.reporterId,
                title = "Road Issue Repaired! 🎉🥂",
                message = "Woohoo! The reported hazard '${complaint.title}' has been successfully repaired and verified by AI. You can now rate the work!"
            )
        )

        notificationDao.insertNotification(
            NotificationEntity(
                userId = volunteerId,
                title = "Repair Certified! 👷‍♀️",
                message = "Your repair submission was validated successfully by AI. You gained +$pointsToAdd Points!"
            )
        )

        return aiVerify
    }

    /**
     * Submit Citizen Rating
     */
    suspend fun submitCitizenFeedback(
        complaintId: Int,
        rating: Int,
        comments: String
    ) {
        val complaint = complaintDao.getComplaintById(complaintId) ?: return
        val updated = complaint.copy(
            rating = rating,
            ratingComments = comments
        )
        complaintDao.updateComplaint(updated)

        timelineDao.insertEvent(
            TimelineEventEntity(
                complaintId = complaintId,
                status = "CLOSED_RATED",
                notes = "Citizen rated repair: $rating / 5 stars.\nFeedback: $comments",
                updatedBy = "Reporter Citizen"
            )
        )

        // Citizen rating bonus
        updatePointsAndCheckRewards(complaint.reporterId, 5)

        // If volunteer finished the job and rating is superb (5 stars), give volunteer bonus points
        val volunteerId = complaint.assignedToId
        if (rating == 5 && volunteerId != null) {
            updatePointsAndCheckRewards(volunteerId, 15) // rating bonus
            notificationDao.insertNotification(
                NotificationEntity(
                    userId = volunteerId,
                    title = "5-Star Rating Received! ⭐⭐⭐⭐⭐",
                    message = "Awesome! The citizen rated your repair of '${complaint.title}' with 5 stars. You received +15 bonus points."
                )
            )
        }
    }

    // --- TIMELINE EVENTS ---
    fun getTimelineFlow(complaintId: Int): Flow<List<TimelineEventEntity>> =
        timelineDao.getEventsByComplaintFlow(complaintId)

    // --- NOTIFICATIONS ---
    fun getNotificationsFlow(): Flow<List<NotificationEntity>> =
        notificationDao.getAllNotificationsFlow()

    suspend fun markAllNotificationsRead() = notificationDao.markAllAsRead()

    /**
     * Automated Escalation Rules cron cycle
     * Can be invoked manually from authority panel, or runs during dashboard opens
     */
    suspend fun runEscalationCycle() {
        val complaints = complaintDao.getAllComplaintsFlow().firstOrNull() ?: return
        val now = System.currentTimeMillis()

        for (complaint in complaints) {
            if (complaint.status == "COMPLETED" || complaint.status == "REJECTED_FAKE") continue

            val elapsedMillis = now - complaint.createdAt
            val elapsedDays = elapsedMillis / (1000 * 60 * 60 * 24)

            var nextEscalationLevel = complaint.escalationLevel

            if (elapsedDays >= 15 && complaint.escalationLevel < 3) {
                nextEscalationLevel = 3 // Critical Escalation (15 days overdue)
            } else if (elapsedDays >= 7 && complaint.escalationLevel < 2) {
                nextEscalationLevel = 2 // Heightened Authority Intervention (7 days overdue)
            } else if (elapsedDays >= 3 && complaint.escalationLevel < 1) {
                nextEscalationLevel = 1 // Basic Alert Reminder (3 days overdue)
            }

            if (nextEscalationLevel != complaint.escalationLevel) {
                var riskMultiplier = 0
                val titleEscalation: String
                val messageEscalation: String

                when (nextEscalationLevel) {
                    1 -> {
                        titleEscalation = "Automatic Warning: Unresolved Job 🚧"
                        messageEscalation = "Report '${complaint.title}' is still pending verification after 3 days. Active volunteers notified."
                        riskMultiplier = 5
                    }
                    2 -> {
                        titleEscalation = "Overdue Alert: Escalated to Dashboard! ⚡"
                        messageEscalation = "Report '${complaint.title}' remains unassigned after 7 days. Escalated to Municipal Board Officials."
                        riskMultiplier = 15
                    }
                    3 -> {
                        titleEscalation = "CRITICAL LIMIT OVERDUE! 🚨"
                        messageEscalation = "Hazard: '${complaint.title}' exceeds the 15-day SLA limits. It has been marked CRITICAL PRIORITY."
                        riskMultiplier = 30
                    }
                    else -> {
                        titleEscalation = ""
                        messageEscalation = ""
                    }
                }

                val newRisk = (complaint.accidentRiskScore + riskMultiplier).coerceIn(10, 100)
                val updated = complaint.copy(
                    escalationLevel = nextEscalationLevel,
                    accidentRiskScore = newRisk,
                    updatedAt = now
                )
                complaintDao.updateComplaint(updated)

                // Timeline update
                timelineDao.insertEvent(
                    TimelineEventEntity(
                        complaintId = complaint.id,
                        status = "ESCALATED",
                        notes = "System Escalation SLA triggered. Escalation level raised to $nextEscalationLevel. Risk score increased by $riskMultiplier to: $newRisk.",
                        updatedBy = "System Escalation Engine"
                    )
                )

                // Trigger in-app notifications
                notificationDao.insertNotification(
                    NotificationEntity(
                        userId = null, // Global Authority alert
                        title = titleEscalation,
                        message = messageEscalation
                    )
                )

                if (complaint.assignedToId != null) {
                    notificationDao.insertNotification(
                        NotificationEntity(
                            userId = complaint.assignedToId,
                            title = "Overdue Job Alert!",
                            message = "${complaint.title} is now escalated to Level $nextEscalationLevel. Please update progress immediately."
                        )
                    )
                }
            }
        }
    }
}

sealed interface SubmitResult {
    data class Success(val complaintId: Int) : SubmitResult
    data class DuplicateFound(val existingComplaint: ComplaintEntity) : SubmitResult
}
