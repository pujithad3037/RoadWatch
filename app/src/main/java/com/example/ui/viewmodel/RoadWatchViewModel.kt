package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.model.ComplaintCategory
import com.example.data.model.ComplaintEntity
import com.example.data.model.DamageSeverity
import com.example.data.model.NotificationEntity
import com.example.data.model.TimelineEventEntity
import com.example.data.model.UserEntity
import com.example.data.repository.RoadWatchRepository
import com.example.data.repository.SubmitResult
import java.util.UUID
import com.example.data.service.AIDamageAnalysis
import com.example.data.service.AIRepairVerification
import com.example.data.service.AiService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.Serializable

sealed class AppScreen {
    object Splash : AppScreen()
    object Onboarding1 : AppScreen()
    object Onboarding2 : AppScreen()
    object Onboarding3 : AppScreen()
    object RoleSelection : AppScreen()
    object Login : AppScreen()
    object SignUp : AppScreen()
    object FormReport : AppScreen()
    object MainDashboard : AppScreen()
}

class RoadWatchViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val repository = RoadWatchRepository(db)

    // --- NAVIGATION FLOW STATE ---
    private val _currentScreen = MutableStateFlow<AppScreen>(AppScreen.Splash)
    val currentScreen: StateFlow<AppScreen> = _currentScreen.asStateFlow()

    // --- CURRENT USER SESSION STATE ---
    private val _currentUser = MutableStateFlow<UserEntity?>(null)
    val currentUser: StateFlow<UserEntity?> = _currentUser.asStateFlow()

    // Default users lists for quick switching
    val citizenUser = UserEntity("reporter_john", "John Doe", "john@gmail.com", "9876543210", "REPORTER", "avatar_john", 45, "Safety Champion, Quick Reporter")
    val volunteerUser = UserEntity("volunteer_sara", "Sara Smith (Volunteer Group)", "sara@volunteer.org", "9812345670", "VOLUNTEER", "avatar_sara", 85, "Verified Volunteer, Fast Responder")
    val adminUser = UserEntity("admin_dave", "Commissioner Dave", "dave@municipality.gov", "9900990011", "ADMIN", "avatar_dave", 0, "City Planner")

    // --- SELECTION STATES & FILTERS ---
    private val _selectedComplaint = MutableStateFlow<ComplaintEntity?>(null)
    val selectedComplaintDetails: StateFlow<ComplaintEntity?> = _selectedComplaint.asStateFlow()

    private val _selectedCategoryFilter = MutableStateFlow<String?>(null)
    val selectedCategoryFilter = _selectedCategoryFilter.asStateFlow()

    private val _selectedSeverityFilter = MutableStateFlow<String?>(null)
    val selectedSeverityFilter = _selectedSeverityFilter.asStateFlow()

    // --- FORM STATES FOR REPORT CREATION ---
    val reportTitle = MutableStateFlow("")
    val reportDesc = MutableStateFlow("")
    val reportCategory = MutableStateFlow("POTHOLE")
    val reportSeverity = MutableStateFlow("MEDIUM")
    val reportEmergency = MutableStateFlow("Medium") // Low, Medium, High, Urgent
    val reportLatitude = MutableStateFlow(12.9716) // Default GPS Downtown
    val reportLongitude = MutableStateFlow(77.5946)
    val reportAddress = MutableStateFlow("Broadway Avenue, Downtown Circle")
    val reportBeforeImageUrl = MutableStateFlow("https://images.unsplash.com/photo-pothole-broken-road")

    // Camera simulated states
    private val _isCameraMockOpen = MutableStateFlow(false)
    val isCameraMockOpen = _isCameraMockOpen.asStateFlow()

    private val _capturedImage = MutableStateFlow<String?>(null)
    val capturedImage = _capturedImage.asStateFlow()

    // Map selection simulation state
    private val _isMapPickerOpen = MutableStateFlow(false)
    val isMapPickerOpen = _isMapPickerOpen.asStateFlow()

    // Verification Dialog & Feedback inputs
    val verifyComments = MutableStateFlow("")
    val verifySeverityOverride = MutableStateFlow<String?>(null)

    val feedbackRating = MutableStateFlow(5)
    val feedbackComment = MutableStateFlow("")

    val progressNotes = MutableStateFlow("")
    val progressImageMock = MutableStateFlow("https://images.unsplash.com/photo-road-repair-progress")

    // --- COROUTINE LOADING & ERROR STATES ---
    private val _isAiRunning = MutableStateFlow(false)
    val isAiRunning = _isAiRunning.asStateFlow()

    private val _aiAnalysisResult = MutableStateFlow<AIDamageAnalysis?>(null)
    val aiAnalysisResult = _aiAnalysisResult.asStateFlow()

    private val _aiVerifyResult = MutableStateFlow<AIRepairVerification?>(null)
    val aiVerifyResult = _aiVerifyResult.asStateFlow()

    private val _duplicateWarning = MutableStateFlow<ComplaintEntity?>(null)
    val duplicateWarning = _duplicateWarning.asStateFlow()

    private val _showSubmitSuccessDialog = MutableStateFlow(false)
    val showSubmitSuccessDialog = _showSubmitSuccessDialog.asStateFlow()

    // --- REACTIVE STORAGE TRIGGERS ---
    val complaints: StateFlow<List<ComplaintEntity>> = repository.getAllComplaints()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val leaderboard: StateFlow<List<UserEntity>> = repository.getLeaderboard()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notifications: StateFlow<List<NotificationEntity>> = repository.getNotificationsFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Timeline of active selected complaint
    val timelineEvents: StateFlow<List<TimelineEventEntity>> = combine(
        _selectedComplaint,
        complaints
    ) { sel, _ ->
        if (sel != null) {
            repository.getTimelineFlow(sel.id).stateIn(viewModelScope, SharingStarted.Eagerly, emptyList()).value
        } else {
            emptyList()
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        // Run database setup and pre-populating mock records on startup
        prepopulateDatabase()
        // Automatically start in Splash and navigate to Onboarding
        startAppSequence()
    }

    private fun startAppSequence() {
        viewModelScope.launch {
            // Check SLA escalator logs on launch
            repository.runEscalationCycle()
        }
    }

    private fun prepopulateDatabase() {
        viewModelScope.launch {
            val userTest = repository.getUser(citizenUser.id)
            if (userTest == null) {
                // Users loading
                repository.insertUser(citizenUser)
                repository.insertUser(volunteerUser)
                repository.insertUser(adminUser)

                // Populate five (5) rich sample complaints
                val reports = listOf(
                    ComplaintEntity(
                        id = 1,
                        reporterId = "reporter_john",
                        reporterName = "John Doe",
                        title = "Major Pothole near Broadway Intersection",
                        description = "There is a massive crater pothole dangerous for bicycle riders near the 4way crossing. It gets filled with water during active rain.",
                        category = "POTHOLE",
                        severity = "CRITICAL",
                        aiSeverity = "Critical",
                        aiConfidence = 89.4f,
                        emergencyLevel = "High",
                        latitude = 12.9716,
                        longitude = 77.5946,
                        address = "Broadway Crossing, Downtown",
                        accidentRiskScore = 88,
                        status = "PENDING",
                        beforeImageUrl = "https://images.unsplash.com/photo-1515162305285-0293e4767cc2?q=80&w=600",
                        createdAt = System.currentTimeMillis() - (8 * 3600000) // 8 hrs ago
                    ),
                    ComplaintEntity(
                        id = 2,
                        reporterId = "reporter_john",
                        reporterName = "John Doe",
                        title = "Asphalt Crack Expanding",
                        description = "Significant lateral cracking along 5th Avenue lane that causes tyres to slip. Needs timely patching.",
                        category = "ROAD_CRACK",
                        severity = "MEDIUM",
                        aiSeverity = "Moderate",
                        aiConfidence = 76.5f,
                        emergencyLevel = "Low",
                        latitude = 12.9740,
                        longitude = 77.5910,
                        address = "Avenue 5, block 4B",
                        accidentRiskScore = 35,
                        status = "VERIFIED",
                        beforeImageUrl = "https://images.unsplash.com/photo-1584467541268-b040f83be3fd?q=80&w=600",
                        createdAt = System.currentTimeMillis() - (4 * 24 * 3600000) // 4 days ago
                    ),
                    ComplaintEntity(
                        id = 3,
                        reporterId = "reporter_john",
                        reporterName = "John Doe",
                        title = "Flooded Subway Underpass Basin",
                        description = "Drainage blockage is causing severe high waterlogging inside the rail underpass. Bikes cannot pass.",
                        category = "WATER_LOGGING",
                        severity = "HIGH",
                        aiSeverity = "Severe",
                        aiConfidence = 84.1f,
                        emergencyLevel = "Urgent",
                        latitude = 12.9780,
                        longitude = 77.5992,
                        address = "Central subway rail bypass",
                        accidentRiskScore = 75,
                        status = "ASSIGNED",
                        assignedToId = "volunteer_sara",
                        assignedToName = "Sara Smith (Volunteer Group)",
                        beforeImageUrl = "https://images.unsplash.com/photo-1485134532658-d71188f76937?q=80&w=600",
                        createdAt = System.currentTimeMillis() - (10 * 24 * 3600000), // 10 days ago (Escalated)
                        escalationLevel = 2
                    ),
                    ComplaintEntity(
                        id = 4,
                        reporterId = "reporter_john",
                        reporterName = "John Doe",
                        title = "Open Sewer Drain Hole",
                        description = "An open concrete sewer well lid broken. High risk of pedestrian falls at night.",
                        category = "OPEN_MANHOLE",
                        severity = "CRITICAL",
                        aiSeverity = "Critical",
                        aiConfidence = 96.2f,
                        emergencyLevel = "Urgent",
                        latitude = 12.9755,
                        longitude = 77.5960,
                        address = "Market bypass lane 3 East",
                        accidentRiskScore = 95,
                        status = "COMPLETED",
                        assignedToId = "volunteer_sara",
                        assignedToName = "Sara Smith (Volunteer Group)",
                        beforeImageUrl = "https://images.unsplash.com/photo-1541888946425-d81bb19240f5?q=80&w=600",
                        afterImageUrl = "https://images.unsplash.com/photo-1504307651254-35680f356dfd?q=80&w=600",
                        createdAt = System.currentTimeMillis() - (16 * 24 * 3600000), // 16 days ago
                        escalationLevel = 3,
                        rating = 5,
                        ratingComments = "Excellent cover replace work! Fully restored level ground."
                    ),
                    ComplaintEntity(
                        id = 5,
                        reporterId = "reporter_john",
                        reporterName = "John Doe",
                        title = "Out of service streetlight glow block",
                        description = "Street junction lighting is dark. Extreme dangerous blind curve for motorist safety.",
                        category = "STREET_LIGHT_FAILURE",
                        severity = "HIGH",
                        aiSeverity = "Severe",
                        aiConfidence = 91.0f,
                        emergencyLevel = "High",
                        latitude = 12.9690,
                        longitude = 77.5910,
                        address = "Hill Road curve loop 2",
                        accidentRiskScore = 60,
                        status = "PENDING",
                        beforeImageUrl = "https://images.unsplash.com/photo-1509023464722-18d996393ca8?q=80&w=600",
                        createdAt = System.currentTimeMillis() - (20 * 24 * 3600000) // 20 days ago (Critical SLA Overdue)
                    )
                )

                for (rep in reports) {
                    db.complaintDao().insertComplaint(rep)

                    // Seed matching Timeline Logs
                    db.timelineDao().insertEvent(
                        TimelineEventEntity(
                            complaintId = rep.id,
                            status = "PENDING",
                            notes = "Complaint logged by Citizen Reporter. Category: ${rep.category}. Severity: ${rep.severity}.",
                            imageUrl = rep.beforeImageUrl,
                            updatedBy = rep.reporterName,
                            updatedAt = rep.createdAt
                        )
                    )

                    if (rep.status == "VERIFIED" || rep.status == "ASSIGNED" || rep.status == "COMPLETED") {
                        val verTime = rep.createdAt + 1800000 // +30m
                        db.timelineDao().insertEvent(
                            TimelineEventEntity(
                                complaintId = rep.id,
                                status = "VERIFIED",
                                notes = "Report successfully verified as Genuine. Recommended severity confirmed.",
                                updatedBy = "System Mod Sara",
                                updatedAt = verTime
                            )
                        )
                    }

                    if (rep.status == "ASSIGNED" || rep.status == "COMPLETED") {
                        val assTime = rep.createdAt + 7200000 // +2h
                        db.timelineDao().insertEvent(
                            TimelineEventEntity(
                                complaintId = rep.id,
                                status = "ASSIGNED",
                                notes = "Assigned task accepted by Volunteer: ${rep.assignedToName}",
                                updatedBy = rep.assignedToName ?: "Sara Smith",
                                updatedAt = assTime
                            )
                        )
                    }

                    if (rep.status == "COMPLETED") {
                        val finTime = rep.createdAt + 86400000 // +1d
                        db.timelineDao().insertEvent(
                            TimelineEventEntity(
                                complaintId = rep.id,
                                status = "COMPLETED",
                                notes = "Road restored. Final repair verified by AI comparison (Successful Repair - 91% match).",
                                imageUrl = rep.afterImageUrl,
                                updatedBy = rep.assignedToName ?: "Sara Smith",
                                updatedAt = finTime
                            )
                        )
                        if (rep.rating > 0) {
                            db.timelineDao().insertEvent(
                                TimelineEventEntity(
                                    complaintId = rep.id,
                                    status = "CLOSED_RATED",
                                    notes = "Reporter rated repair with ${rep.rating} Stars! comments: ${rep.ratingComments}",
                                    updatedBy = rep.reporterName,
                                    updatedAt = finTime + 3600000
                                )
                            )
                        }
                    }

                    // Seed Escalations
                    if (rep.escalationLevel > 0) {
                        db.timelineDao().insertEvent(
                            TimelineEventEntity(
                                complaintId = rep.id,
                                status = "ESCALATED",
                                notes = "SLA Alert triggered. Level reached Level ${rep.escalationLevel}. Escalated automatically by System Engine.",
                                updatedBy = "System Escalation Scheduler",
                                updatedAt = rep.createdAt + (rep.escalationLevel * 3 * 24 * 3600000)
                            )
                        )
                    }
                }

                // Setup Initial Notifications
                db.notificationDao().insertNotification(
                    NotificationEntity(
                        userId = null,
                        title = "Welcome to RoadWatch! 🦺",
                        message = "Your municipal partner in smart community road damage detection and volunteer restoration management."
                    )
                )

                db.notificationDao().insertNotification(
                    NotificationEntity(
                        userId = "reporter_john",
                        title = "Your Reporter Profile Registered",
                        message = "Ready to file reports. Help catalog local hazards to claim safety medals!"
                    )
                )
            }

            // Default Login as reporter on startup
            loginAsRole("REPORTER")
        }
    }

    // --- NAVIGATION API ---
    fun navigateTo(screen: AppScreen) {
        _currentScreen.value = screen
    }

    // --- SESSION CONTEXTS ---
    fun loginAsRole(roleName: String) {
        viewModelScope.launch {
            val user = when (roleName.uppercase()) {
                "REPORTER" -> citizenUser
                "VOLUNTEER" -> volunteerUser
                "ADMIN" -> adminUser
                else -> citizenUser
            }

            // Make sure user is inserted
            val existing = repository.getUser(user.id)
            if (existing == null) {
                repository.insertUser(user)
            }

            _currentUser.value = repository.getUser(user.id) ?: user
            _currentScreen.value = AppScreen.MainDashboard
        }
    }

    fun selectComplaint(complaint: ComplaintEntity?) {
        _selectedComplaint.value = complaint
    }

    fun setCategoryFilter(categoryName: String?) {
        _selectedCategoryFilter.value = categoryName
    }

    fun setSeverityFilter(severityName: String?) {
        _selectedSeverityFilter.value = severityName
    }

    // --- ACTION HANDLERS ---

    // Simple auth login/signup flow simulation
    fun processLogout() {
        _currentUser.value = null
        _currentScreen.value = AppScreen.RoleSelection
    }

    fun processRegistration(name: String, email: String, phone: String, role: String) {
        viewModelScope.launch {
            val uniqueId = "registered_" + UUID.randomUUID().toString().take(6)
            val newUser = UserEntity(
                id = uniqueId,
                fullName = name,
                email = email,
                phone = phone,
                role = role.uppercase(),
                profileImage = "avatar_default",
                points = 0
            )
            repository.insertUser(newUser)
            _currentUser.value = newUser
            _currentScreen.value = AppScreen.MainDashboard
        }
    }

    // Camera Simulators
    fun openMockCamera() {
        _isCameraMockOpen.value = true
    }

    fun captureMockPhoto(imageUri: String) {
        _capturedImage.value = imageUri
        reportBeforeImageUrl.value = imageUri
        _isCameraMockOpen.value = false
    }

    fun cancelMockCamera() {
        _isCameraMockOpen.value = false
    }

    // GPS/Maps Picker Simulators
    fun openMapPicker() {
        _isMapPickerOpen.value = true
    }

    fun confirmMapCoordinates(lat: Double, lng: Double, address: String) {
        reportLatitude.value = lat
        reportLongitude.value = lng
        reportAddress.value = address
        _isMapPickerOpen.value = false
    }

    fun closeMapPicker() {
        _isMapPickerOpen.value = false
    }

    /**
     * Submit Citizens report form with AI checkers
     */
    fun fileReport(force: Boolean = false) {
        val user = _currentUser.value ?: return

        _isAiRunning.value = true
        _duplicateWarning.value = null

        viewModelScope.launch {
            // Trigger submit report
            val result = repository.submitComplaint(
                reporterId = user.id,
                reporterName = user.fullName,
                title = reportTitle.value.ifBlank { "Unspecified Case" },
                description = reportDesc.value.ifBlank { "No detailed description written." },
                category = reportCategory.value,
                severity = reportSeverity.value,
                emergencyLevel = reportEmergency.value,
                latitude = reportLatitude.value,
                longitude = reportLongitude.value,
                address = reportAddress.value,
                beforeImageUrl = reportBeforeImageUrl.value,
                forceSubmit = force
            )

            _isAiRunning.value = false

            when (result) {
                is SubmitResult.DuplicateFound -> {
                    // Display warnings UI
                    _duplicateWarning.value = result.existingComplaint
                }
                is SubmitResult.Success -> {
                    // Success triggers
                    _duplicateWarning.value = null
                    _showSubmitSuccessDialog.value = true

                    // Reset form fields
                    reportTitle.value = ""
                    reportDesc.value = ""
                    reportSeverity.value = "MEDIUM"
                    reportEmergency.value = "Medium"

                    // Sync points
                    _currentUser.value = repository.getUser(user.id)
                }
            }
        }
    }

    fun cancelDuplicateWarning() {
        _duplicateWarning.value = null
    }

    fun closeSubmitSuccessDialog() {
        _showSubmitSuccessDialog.value = false
        _currentScreen.value = AppScreen.MainDashboard
    }

    /**
     * Verify / Moderate submissions (Volunteers / Admins)
     */
    fun performVerification(complaintId: Int, isGenuine: Boolean) {
        val user = _currentUser.value ?: return
        viewModelScope.launch {
            _isAiRunning.value = true
            repository.verifyComplaint(
                complaintId = complaintId,
                verifierId = user.id,
                verifierName = user.fullName,
                isGenuine = isGenuine,
                comments = verifyComments.value.ifBlank { "Verified genuine." },
                severityOverride = verifySeverityOverride.value
            )
            // Save state updates
            _isAiRunning.value = false
            verifyComments.value = ""
            verifySeverityOverride.value = null

            // Refresh selected complaint card details
            _currentUser.value = repository.getUser(user.id)
        }
    }

    /**
     * Accept repair assignments
     */
    fun acceptRepairTask(complaintId: Int) {
        val user = _currentUser.value ?: return
        if (user.role != "VOLUNTEER") return
        viewModelScope.launch {
            repository.acceptComplaintRepair(complaintId, user.id, user.fullName)
        }
    }

    /**
     * Submit interactive continuous progress steps
     */
    fun updateActiveProgress(complaintId: Int) {
        val user = _currentUser.value ?: return
        viewModelScope.launch {
            repository.updateRepairProgress(
                complaintId = complaintId,
                volunteerName = user.fullName,
                notes = progressNotes.value.ifBlank { "Ongoing surface repairs." },
                progressImageUri = progressImageMock.value
            )
            progressNotes.value = ""
        }
    }

    /**
     * Complete and verify completed patch (Run Before/After comparison validation checks)
     */
    fun completeActiveRepair(complaintId: Int, finalPatchImage: String, force: Boolean = false) {
        val user = _currentUser.value ?: return
        _isAiRunning.value = true
        _aiVerifyResult.value = null

        viewModelScope.launch {
            val verify = repository.completeRepair(
                complaintId = complaintId,
                volunteerId = user.id,
                volunteerName = user.fullName,
                notes = progressNotes.value.ifBlank { "Asphalt repaved successfully. Debris removed." },
                afterImageUri = finalPatchImage,
                forceCompletion = force
            )

            _isAiRunning.value = false
            _aiVerifyResult.value = verify

            if (verify.success || force) {
                progressNotes.value = ""
                _currentUser.value = repository.getUser(user.id)
            }
        }
    }

    fun clearVerifyResult() {
        _aiVerifyResult.value = null
    }

    /**
     * Citizens ratings of repairs
     */
    fun submitFeedback(complaintId: Int) {
        val user = _currentUser.value ?: return
        viewModelScope.launch {
            repository.submitCitizenFeedback(
                complaintId = complaintId,
                rating = feedbackRating.value,
                comments = feedbackComment.value.ifBlank { "Restoration looks great!" }
            )
            feedbackComment.value = ""
            _currentUser.value = repository.getUser(user.id)
        }
    }

    /**
     * Manual Overrides/Triggers of escalations SLA scanner (Admins)
     */
    fun triggerOverdueEscalationsCheck() {
        viewModelScope.launch {
            _isAiRunning.value = true
            repository.runEscalationCycle()
            _isAiRunning.value = false
        }
    }

    /**
     * Suspend/Reacted User accounts audits logs (Admins)
     */
    fun changeUserAuditStatus(userId: String, shouldSuspend: Boolean) {
        viewModelScope.launch {
            repository.suspendUser(userId, shouldSuspend)
        }
    }

    /**
     * Mark Notifications Read
     */
    fun clearAllNotifications() {
        viewModelScope.launch {
            repository.markAllNotificationsRead()
        }
    }
}
