package com.example.data.repository

import com.example.data.model.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID
import kotlin.math.*

class MockCivicRepository : CivicRepository {

    private val defaultCitizen = User(
        id = "user_citizen_01",
        name = "Priya Sharma",
        email = "priya.sharma@civicloop.org",
        phone = "+91 98765 43210",
        role = Role.CITIZEN,
        city = "Metro City",
        ward = "Ward 04 - Central",
        credits = 1240,
        impactScore = 76,
        civicStreakDays = 7,
        badges = listOf("First Reporter", "Waste Warrior", "Recycling Champion", "7-Day Streak")
    )

    private val defaultWorker = User(
        id = "user_worker_01",
        name = "Rajesh Kumar",
        email = "rajesh.worker@civicloop.gov",
        phone = "+91 98111 22334",
        role = Role.WORKER,
        city = "Metro City",
        ward = "Ward 04 - Central",
        credits = 0,
        impactScore = 98
    )

    private val defaultAdmin = User(
        id = "user_admin_01",
        name = "Commissioner Mehta",
        email = "commissioner@metrocity.gov",
        phone = "+91 99999 00000",
        role = Role.ADMIN,
        city = "Metro City",
        ward = "All Wards",
        credits = 0,
        impactScore = 100
    )

    private val _currentUser = MutableStateFlow<User?>(defaultCitizen)
    override val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    private val initialWorkers = listOf(
        SanitationWorker(
            id = "worker_1",
            name = "Rajesh Kumar",
            phone = "+91 98111 22334",
            ward = "Ward 04",
            latitude = 12.9725,
            longitude = 77.5950,
            isAvailable = true,
            rating = 4.9,
            completedTasks = 142,
            avgResponseTimeMinutes = 14,
            activeTicketId = "ticket_02"
        ),
        SanitationWorker(
            id = "worker_2",
            name = "Amit Patil",
            phone = "+91 98222 33445",
            ward = "Ward 04",
            latitude = 12.9760,
            longitude = 77.5910,
            isAvailable = true,
            rating = 4.8,
            completedTasks = 98,
            avgResponseTimeMinutes = 19
        ),
        SanitationWorker(
            id = "worker_3",
            name = "Sunita Rao",
            phone = "+91 98333 44556",
            ward = "Ward 02",
            latitude = 12.9680,
            longitude = 77.6020,
            isAvailable = true,
            rating = 5.0,
            completedTasks = 176,
            avgResponseTimeMinutes = 11
        ),
        SanitationWorker(
            id = "worker_4",
            name = "Vikram Singh",
            phone = "+91 98444 55667",
            ward = "Ward 07",
            latitude = 12.9810,
            longitude = 77.5880,
            isAvailable = false,
            rating = 4.7,
            completedTasks = 84,
            avgResponseTimeMinutes = 22
        )
    )

    private val initialReports = listOf(
        Report(
            id = "rep_01",
            citizenId = "user_citizen_01",
            citizenName = "Priya Sharma",
            address = "MG Road, Near Metro Gate 2",
            ward = "Ward 04",
            description = "Overflowing plastic and cardboard waste near walkway",
            latitude = 12.9716,
            longitude = 77.5946,
            timestamp = System.currentTimeMillis() - 2 * 3600000,
            category = WasteCategory.RECYCLABLE,
            aiConfidence = 0.96f,
            status = ReportStatus.RESOLVED,
            priority = Priority.NORMAL,
            ticketId = "ticket_01"
        ),
        Report(
            id = "rep_02",
            citizenId = "user_citizen_01",
            citizenName = "Priya Sharma",
            address = "8th Cross, Brigade Road Corner",
            ward = "Ward 04",
            description = "Commercial mixed packaging waste on corner sidewalk",
            latitude = 12.9740,
            longitude = 77.5980,
            timestamp = System.currentTimeMillis() - 35 * 60000,
            category = WasteCategory.MIXED,
            aiConfidence = 0.89f,
            status = ReportStatus.IN_PROGRESS,
            priority = Priority.HIGH,
            isHotspot = true,
            ticketId = "ticket_02"
        ),
        Report(
            id = "rep_03",
            citizenId = "user_citizen_02",
            citizenName = "Kavita Nair",
            address = "Cubbon Park North Gate",
            ward = "Ward 02",
            description = "Discarded garden clippings & organic piles",
            latitude = 12.9780,
            longitude = 77.5920,
            timestamp = System.currentTimeMillis() - 15 * 60000,
            category = WasteCategory.ORGANIC,
            aiConfidence = 0.92f,
            status = ReportStatus.TICKET_CREATED,
            priority = Priority.LOW,
            ticketId = "ticket_03"
        )
    )

    private val initialTickets = listOf(
        Ticket(
            id = "ticket_01",
            reportId = "rep_01",
            citizenId = "user_citizen_01",
            citizenName = "Priya Sharma",
            workerId = "worker_1",
            workerName = "Rajesh Kumar",
            workerPhone = "+91 98111 22334",
            status = TicketStatus.VERIFIED,
            category = WasteCategory.RECYCLABLE,
            address = "MG Road, Near Metro Gate 2",
            ward = "Ward 04",
            latitude = 12.9716,
            longitude = 77.5946,
            distanceKm = 0.8,
            priority = Priority.NORMAL,
            beforePhoto = "before_01",
            afterPhoto = "after_01",
            civicTrustScore = 96,
            assignedAt = System.currentTimeMillis() - 2 * 3600000,
            startedAt = System.currentTimeMillis() - 110 * 60000,
            arrivedAt = System.currentTimeMillis() - 95 * 60000,
            completedAt = System.currentTimeMillis() - 75 * 60000,
            verifiedAt = System.currentTimeMillis() - 60 * 60000,
            citizenConfirmed = true
        ),
        Ticket(
            id = "ticket_02",
            reportId = "rep_02",
            citizenId = "user_citizen_01",
            citizenName = "Priya Sharma",
            workerId = "worker_1",
            workerName = "Rajesh Kumar",
            workerPhone = "+91 98111 22334",
            status = TicketStatus.EN_ROUTE,
            category = WasteCategory.MIXED,
            address = "8th Cross, Brigade Road Corner",
            ward = "Ward 04",
            latitude = 12.9740,
            longitude = 77.5980,
            distanceKm = 1.1,
            priority = Priority.HIGH,
            beforePhoto = "before_02",
            afterPhoto = null,
            civicTrustScore = 0,
            assignedAt = System.currentTimeMillis() - 30 * 60000,
            startedAt = System.currentTimeMillis() - 15 * 60000
        ),
        Ticket(
            id = "ticket_03",
            reportId = "rep_03",
            citizenId = "user_citizen_02",
            citizenName = "Kavita Nair",
            workerId = "worker_3",
            workerName = "Sunita Rao",
            workerPhone = "+91 98333 44556",
            status = TicketStatus.ASSIGNED,
            category = WasteCategory.ORGANIC,
            address = "Cubbon Park North Gate",
            ward = "Ward 02",
            latitude = 12.9780,
            longitude = 77.5920,
            distanceKm = 1.8,
            priority = Priority.LOW,
            beforePhoto = "before_03",
            afterPhoto = null,
            civicTrustScore = 0,
            assignedAt = System.currentTimeMillis() - 10 * 60000
        )
    )

    private val initialRewards = listOf(
        Reward(
            id = "rew_01",
            title = "Metro Transit Green Pass (5 Rides)",
            description = "Valid across all metro train lines during peak & off-peak hours.",
            partner = "Metro Transit Authority",
            category = "Transit",
            creditsCost = 250,
            terms = "Redeem at any metro token booth. Valid for 30 days."
        ),
        Reward(
            id = "rew_02",
            title = "₹150 EcoStore Voucher",
            description = "Get ₹150 off on organic groceries and zero-waste household items.",
            partner = "EcoMart Zero-Waste Store",
            category = "Eco Goods",
            creditsCost = 300,
            terms = "Applicable on orders above ₹500 at all local outlets."
        ),
        Reward(
            id = "rew_03",
            title = "Sponsor an Urban Tree Plant",
            description = "Plant a native sapling in your name at Metro City Green Belt with live GPS tracking tag.",
            partner = "Urban Forestry Mission",
            category = "Impact",
            creditsCost = 500,
            terms = "Includes digital certificate and geotagged growth photo every 3 months."
        ),
        Reward(
            id = "rew_04",
            title = "Stainless Steel Reusable Tumbler",
            description = "Premium double-walled insulated bottle to eliminate single-use plastic cups.",
            partner = "CleanEarth Initiative",
            category = "Merchandise",
            creditsCost = 450,
            terms = "Collect at any Ward Municipal Center with redemption QR."
        )
    )

    private val initialTransactions = listOf(
        CreditTransaction("tx_01", "user_citizen_01", 50, true, "Verified Report: MG Road Waste", System.currentTimeMillis() - 7200000),
        CreditTransaction("tx_02", "user_citizen_01", 20, true, "AI Classification Match Bonus", System.currentTimeMillis() - 7200000),
        CreditTransaction("tx_03", "user_citizen_01", 30, true, "Cleanup Confirmation Verified", System.currentTimeMillis() - 3600000),
        CreditTransaction("tx_04", "user_citizen_01", 100, true, "Recycling Contribution Streak", System.currentTimeMillis() - 86400000)
    )

    private val initialNotifications = listOf(
        CivicNotification("notif_01", "user_citizen_01", "Worker Assigned!", "Rajesh Kumar (Ward 04) has accepted your waste report.", System.currentTimeMillis() - 1800000, true),
        CivicNotification("notif_02", "user_citizen_01", "+100 Civic Credits Earned", "Your report on MG Road was verified with a 96% CivicTrust Score!", System.currentTimeMillis() - 3600000, false)
    )

    private val _reports = MutableStateFlow(initialReports)
    override val reports: StateFlow<List<Report>> = _reports.asStateFlow()

    private val _tickets = MutableStateFlow(initialTickets)
    override val tickets: StateFlow<List<Ticket>> = _tickets.asStateFlow()

    private val _workers = MutableStateFlow(initialWorkers)
    override val workers: StateFlow<List<SanitationWorker>> = _workers.asStateFlow()

    private val _rewards = MutableStateFlow(initialRewards)
    override val rewards: StateFlow<List<Reward>> = _rewards.asStateFlow()

    private val _redemptions = MutableStateFlow<List<Redemption>>(emptyList())
    override val redemptions: StateFlow<List<Redemption>> = _redemptions.asStateFlow()

    private val _transactions = MutableStateFlow(initialTransactions)
    override val transactions: StateFlow<List<CreditTransaction>> = _transactions.asStateFlow()

    private val _notifications = MutableStateFlow(initialNotifications)
    override val notifications: StateFlow<List<CivicNotification>> = _notifications.asStateFlow()

    override suspend fun login(role: Role, email: String): Result<User> {
        val user = when (role) {
            Role.CITIZEN -> defaultCitizen.copy(email = if (email.isNotBlank()) email else defaultCitizen.email)
            Role.WORKER -> defaultWorker.copy(email = if (email.isNotBlank()) email else defaultWorker.email)
            Role.ADMIN -> defaultAdmin.copy(email = if (email.isNotBlank()) email else defaultAdmin.email)
        }
        _currentUser.value = user
        return Result.success(user)
    }

    override suspend fun switchRole(role: Role) {
        val user = when (role) {
            Role.CITIZEN -> defaultCitizen
            Role.WORKER -> defaultWorker
            Role.ADMIN -> defaultAdmin
        }
        _currentUser.value = user
    }

    override suspend fun logout() {
        _currentUser.value = null
    }

    override suspend fun submitReport(
        description: String,
        address: String,
        ward: String,
        latitude: Double,
        longitude: Double,
        category: WasteCategory,
        aiConfidence: Float,
        imageUrl: String
    ): Result<Report> {
        val reportId = "rep_${UUID.randomUUID().toString().take(6)}"
        val ticketId = "ticket_${UUID.randomUUID().toString().take(6)}"
        val citizen = _currentUser.value ?: defaultCitizen

        // Smart nearest worker assignment
        val suitableWorker = _workers.value
            .filter { it.isAvailable }
            .minByOrNull { calculateDistance(it.latitude, it.longitude, latitude, longitude) }
            ?: _workers.value.first()

        val distanceKm = calculateDistance(suitableWorker.latitude, suitableWorker.longitude, latitude, longitude)

        val newReport = Report(
            id = reportId,
            citizenId = citizen.id,
            citizenName = citizen.name,
            address = address,
            ward = ward,
            description = description,
            latitude = latitude,
            longitude = longitude,
            timestamp = System.currentTimeMillis(),
            category = category,
            aiConfidence = aiConfidence,
            status = ReportStatus.TICKET_CREATED,
            priority = if (category == WasteCategory.HAZARDOUS || category == WasteCategory.E_WASTE) Priority.HIGH else Priority.NORMAL,
            ticketId = ticketId
        )

        val newTicket = Ticket(
            id = ticketId,
            reportId = reportId,
            citizenId = citizen.id,
            citizenName = citizen.name,
            workerId = suitableWorker.id,
            workerName = suitableWorker.name,
            workerPhone = suitableWorker.phone,
            status = TicketStatus.ASSIGNED,
            category = category,
            address = address,
            ward = ward,
            latitude = latitude,
            longitude = longitude,
            distanceKm = (distanceKm * 10).roundToInt() / 10.0,
            priority = newReport.priority,
            beforePhoto = "photo_${reportId}",
            assignedAt = System.currentTimeMillis()
        )

        // Award +50 credits for verified report & +20 AI match
        val updatedCredits = citizen.credits + 70
        val updatedUser = citizen.copy(credits = updatedCredits, impactScore = citizen.impactScore + 2)
        _currentUser.value = updatedUser

        // Append to state lists
        _reports.value = listOf(newReport) + _reports.value
        _tickets.value = listOf(newTicket) + _tickets.value

        // Add credit transactions
        _transactions.value = listOf(
            CreditTransaction(UUID.randomUUID().toString(), citizen.id, 50, true, "Report Submitted: $address"),
            CreditTransaction(UUID.randomUUID().toString(), citizen.id, 20, true, "AI Classification Match (+20)")
        ) + _transactions.value

        // Send notification
        _notifications.value = listOf(
            CivicNotification(
                UUID.randomUUID().toString(),
                citizen.id,
                "Report Registered in CivicLoop",
                "Assigned to worker ${suitableWorker.name}. You earned +70 Civic Credits!"
            )
        ) + _notifications.value

        return Result.success(newReport)
    }

    override suspend fun updateTicketStatus(ticketId: String, status: TicketStatus): Result<Ticket> {
        val currentList = _tickets.value.toMutableList()
        val index = currentList.indexOfFirst { it.id == ticketId }
        if (index == -1) return Result.failure(Exception("Ticket not found"))

        val current = currentList[index]
        val updated = when (status) {
            TicketStatus.EN_ROUTE -> current.copy(status = status, startedAt = System.currentTimeMillis())
            TicketStatus.ARRIVED -> current.copy(status = status, arrivedAt = System.currentTimeMillis())
            TicketStatus.IN_PROGRESS -> current.copy(status = status)
            TicketStatus.COMPLETED -> current.copy(status = status, completedAt = System.currentTimeMillis())
            TicketStatus.VERIFIED -> current.copy(status = status, verifiedAt = System.currentTimeMillis())
            else -> current.copy(status = status)
        }
        currentList[index] = updated
        _tickets.value = currentList

        // Sync corresponding report
        val repIndex = _reports.value.indexOfFirst { it.id == updated.reportId }
        if (repIndex != -1) {
            val repList = _reports.value.toMutableList()
            val repStatus = when (status) {
                TicketStatus.ASSIGNED -> ReportStatus.ASSIGNED
                TicketStatus.EN_ROUTE, TicketStatus.IN_PROGRESS -> ReportStatus.IN_PROGRESS
                TicketStatus.COMPLETED -> ReportStatus.CLEANED_PENDING_CONFIRMATION
                TicketStatus.VERIFIED -> ReportStatus.RESOLVED
                else -> repList[repIndex].status
            }
            repList[repIndex] = repList[repIndex].copy(status = repStatus)
            _reports.value = repList
        }

        return Result.success(updated)
    }

    override suspend fun submitCleanupEvidence(ticketId: String, afterPhoto: String): Result<Ticket> {
        val currentList = _tickets.value.toMutableList()
        val index = currentList.indexOfFirst { it.id == ticketId }
        if (index == -1) return Result.failure(Exception("Ticket not found"))

        val current = currentList[index]
        // Compute CivicTrust Score based on:
        // Location Match (98%), Evidence present (100%), Timeliness (95%)
        val computedCivicTrustScore = 94

        val updated = current.copy(
            status = TicketStatus.COMPLETED,
            afterPhoto = afterPhoto,
            civicTrustScore = computedCivicTrustScore,
            completedAt = System.currentTimeMillis()
        )
        currentList[index] = updated
        _tickets.value = currentList

        // Update Report
        val repIndex = _reports.value.indexOfFirst { it.id == updated.reportId }
        if (repIndex != -1) {
            val repList = _reports.value.toMutableList()
            repList[repIndex] = repList[repIndex].copy(status = ReportStatus.CLEANED_PENDING_CONFIRMATION)
            _reports.value = repList
        }

        // Notify Citizen
        _notifications.value = listOf(
            CivicNotification(
                UUID.randomUUID().toString(),
                updated.citizenId,
                "Waste Cleaned! Confirm to Close Loop",
                "Worker ${updated.workerName ?: "Team"} cleaned the site. Confirm to earn +30 bonus credits."
            )
        ) + _notifications.value

        return Result.success(updated)
    }

    override suspend fun confirmCitizenCleanup(ticketId: String): Result<Ticket> {
        val currentList = _tickets.value.toMutableList()
        val index = currentList.indexOfFirst { it.id == ticketId }
        if (index == -1) return Result.failure(Exception("Ticket not found"))

        val current = currentList[index]
        val updated = current.copy(
            status = TicketStatus.VERIFIED,
            citizenConfirmed = true,
            verifiedAt = System.currentTimeMillis()
        )
        currentList[index] = updated
        _tickets.value = currentList

        // Update Report
        val repIndex = _reports.value.indexOfFirst { it.id == updated.reportId }
        if (repIndex != -1) {
            val repList = _reports.value.toMutableList()
            repList[repIndex] = repList[repIndex].copy(status = ReportStatus.RESOLVED)
            _reports.value = repList
        }

        // Award +30 credits to citizen
        val citizen = _currentUser.value
        if (citizen != null) {
            _currentUser.value = citizen.copy(
                credits = citizen.credits + 30,
                impactScore = citizen.impactScore + 4
            )
            _transactions.value = listOf(
                CreditTransaction(UUID.randomUUID().toString(), citizen.id, 30, true, "Verified Cleanup Confirmation (+30)")
            ) + _transactions.value
        }

        return Result.success(updated)
    }

    override suspend fun redeemReward(rewardId: String): Result<Redemption> {
        val user = _currentUser.value ?: return Result.failure(Exception("Not logged in"))
        val reward = _rewards.value.firstOrNull { it.id == rewardId }
            ?: return Result.failure(Exception("Reward not found"))

        if (user.credits < reward.creditsCost) {
            return Result.failure(Exception("Insufficient Civic Credits. You have ${user.credits} credits, but ${reward.creditsCost} required."))
        }

        // Deduct
        _currentUser.value = user.copy(credits = user.credits - reward.creditsCost)

        val code = "CL-${reward.category.uppercase().take(3)}-${(10000..99999).random()}"
        val redemption = Redemption(
            id = UUID.randomUUID().toString(),
            userId = user.id,
            rewardId = reward.id,
            rewardTitle = reward.title,
            partner = reward.partner,
            creditsCost = reward.creditsCost,
            redemptionCode = code,
            timestamp = System.currentTimeMillis()
        )

        _redemptions.value = listOf(redemption) + _redemptions.value
        _transactions.value = listOf(
            CreditTransaction(UUID.randomUUID().toString(), user.id, reward.creditsCost, false, "Redeemed: ${reward.title}")
        ) + _transactions.value

        _notifications.value = listOf(
            CivicNotification(
                UUID.randomUUID().toString(),
                user.id,
                "Reward Redeemed!",
                "Voucher code: $code for ${reward.title}"
            )
        ) + _notifications.value

        return Result.success(redemption)
    }

    override suspend fun adminReassignWorker(ticketId: String, workerId: String): Result<Unit> {
        val worker = _workers.value.firstOrNull { it.id == workerId }
            ?: return Result.failure(Exception("Worker not found"))
        val currentList = _tickets.value.toMutableList()
        val index = currentList.indexOfFirst { it.id == ticketId }
        if (index == -1) return Result.failure(Exception("Ticket not found"))

        val current = currentList[index]
        currentList[index] = current.copy(
            workerId = worker.id,
            workerName = worker.name,
            workerPhone = worker.phone,
            status = TicketStatus.ASSIGNED,
            assignedAt = System.currentTimeMillis()
        )
        _tickets.value = currentList
        return Result.success(Unit)
    }

    override suspend fun adminOverrideStatus(ticketId: String, status: TicketStatus): Result<Unit> {
        return updateTicketStatus(ticketId, status).map { }
    }

    override suspend fun adminAddReward(reward: Reward): Result<Unit> {
        _rewards.value = listOf(reward) + _rewards.value
        return Result.success(Unit)
    }

    override suspend fun adminUpdateReward(reward: Reward): Result<Unit> {
        val currentList = _rewards.value.toMutableList()
        val index = currentList.indexOfFirst { it.id == reward.id }
        if (index != -1) {
            currentList[index] = reward
            _rewards.value = currentList
            return Result.success(Unit)
        }
        return Result.failure(Exception("Reward not found"))
    }

    override suspend fun adminDeleteReward(rewardId: String): Result<Unit> {
        _rewards.value = _rewards.value.filter { it.id != rewardId }
        return Result.success(Unit)
    }

    private fun calculateDistance(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6371.0 // Earth radius km
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
                cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
                sin(dLon / 2) * sin(dLon / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return r * c
    }
}
