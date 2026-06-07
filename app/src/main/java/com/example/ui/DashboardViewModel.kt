package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.*

enum class DashboardTab(val label: String) {
    DASBOR("Dasbor"),
    PETA_TPS("Peta TPS"),
    LAPORAN_MASUK("Laporan Masuk"),
    KINERJA_PETUGAS("Kinerja Petugas"),
    KELURAHAN("Kelurahan"),
    EKSPOR_DATA("Ekspor Data"),
    PENGATURAN("Pengaturan")
}

class DashboardViewModel : ViewModel() {

    // Current screen navigation state
    private val _currentTab = MutableStateFlow(DashboardTab.DASBOR)
    val currentTab: StateFlow<DashboardTab> = _currentTab.asStateFlow()

    // Interactive Profile state
    private val _profileName = MutableStateFlow("USER")
    val profileName: StateFlow<String> = _profileName.asStateFlow()

    private val _profileRole = MutableStateFlow("Ketua")
    val profileRole: StateFlow<String> = _profileRole.asStateFlow()

    private val _profileAvatar = MutableStateFlow("avatar_boss") // identifier for custom drawing/avatar
    val profileAvatar: StateFlow<String> = _profileAvatar.asStateFlow()

    // Header date state
    val headerDate = "Juni 2026"

    // Dialog & UI pane toggles
    private val _showProfileModal = MutableStateFlow(false)
    val showProfileModal: StateFlow<Boolean> = _showProfileModal.asStateFlow()

    private val _showNotificationsPane = MutableStateFlow(false)
    val showNotificationsPane: StateFlow<Boolean> = _showNotificationsPane.asStateFlow()

    private val _notificationList = MutableStateFlow<List<DlhkNotification>>(emptyList())
    val notificationList: StateFlow<List<DlhkNotification>> = _notificationList.asStateFlow()

    // KPI Metrics state
    private val _metrics = MutableStateFlow(
        DashboardMetrics(
            wasteTonnage = 256.0,
            tonnageTrendPercent = 2.4,
            totalReportsToday = 127,
            unresolvedReportsToday = 12,
            resolutionRatePercent = 89,
            cleanLandIndex = 63.8,
            indexStatus = "Perlu peningkatan"
        )
    )
    val metrics: StateFlow<DashboardMetrics> = _metrics.asStateFlow()

    // Chart timeframe filter: "Minggu Ini", "Bulan Ini", "Sore Ini"
    private val _timeframeFilter = MutableStateFlow("Minggu Ini")
    val timeframeFilter: StateFlow<String> = _timeframeFilter.asStateFlow()

    // Horizontal chart states (filtered dynamically)
    private val _subdistrictReports = MutableStateFlow<List<SubdistrictReport>>(emptyList())
    val subdistrictReports: StateFlow<List<SubdistrictReport>> = _subdistrictReports.asStateFlow()

    // Radial Gauge/TPS status counters
    private val _tpsStatus = MutableStateFlow(
        TpsStatusData(totalTps = 937, tersediaCount = 665, hampirPenuhCount = 169, penuhCount = 103)
    )
    val tpsStatus: StateFlow<TpsStatusData> = _tpsStatus.asStateFlow()

    // Data table entries for "Skor Kebersihan per Kelurahan"
    private val _tableEntries = MutableStateFlow<List<SubdistrictTableEntry>>(emptyList())
    val tableEntries: StateFlow<List<SubdistrictTableEntry>> = _tableEntries.asStateFlow()

    // Sorting parameters
    private val _sortedColumn = MutableStateFlow("reportsIn") // name, tpsCount, reportsIn, reportsDone, responseTimeHours, status
    val sortedColumn: StateFlow<String> = _sortedColumn.asStateFlow()

    private val _sortAscending = MutableStateFlow(false)
    val sortAscending: StateFlow<Boolean> = _sortAscending.asStateFlow()

    // Table pagination
    private val _currentPage = MutableStateFlow(0)
    val currentPage: StateFlow<Int> = _currentPage.asStateFlow()
    val pageSize = 5

    // All active trash reports for reports feed
    private val _activeReports = MutableStateFlow<List<TrashReport>>(emptyList())
    val activeReports: StateFlow<List<TrashReport>> = _activeReports.asStateFlow()

    // Officer Performance logs
    private val _officers = MutableStateFlow<List<OfficerPerformance>>(emptyList())
    val officers: StateFlow<List<OfficerPerformance>> = _officers.asStateFlow()

    // Export stimulation state
    private val _exportResultToast = MutableStateFlow<String?>(null)
    val exportResultToast: StateFlow<String?> = _exportResultToast.asStateFlow()

    // Simulated local map TPS coordinates representing Kota Kendari
    data class MapTpsBin(
        val id: String,
        val name: String,
        val subdistrict: String,
        val fillLevelPercent: Int, // 0 to 100
        val latitudeOffset: Float, // custom grid offset
        val longitudeOffset: Float
    )

    private val _mapTpsBins = MutableStateFlow<List<MapTpsBin>>(emptyList())
    val mapTpsBins: StateFlow<List<MapTpsBin>> = _mapTpsBins.asStateFlow()

    init {
        loadMockData()
        startPeriodicDataRefresh()
    }

    fun selectTab(tab: DashboardTab) {
        _currentTab.value = tab
    }

    fun toggleProfileModal(show: Boolean) {
        _showProfileModal.value = show
    }

    fun updateProfile(name: String, role: String, avatar: String) {
        _profileName.value = name
        _profileRole.value = role
        _profileAvatar.value = avatar
        _showProfileModal.value = false
        addNotification("Profil Diperbarui", "Identitas admin berhasil disesuaikan dengan nama baru: $name")
    }

    fun toggleNotificationsPane(show: Boolean) {
        _showNotificationsPane.value = show
    }

    fun setTimeframeFilter(filter: String) {
        _timeframeFilter.value = filter
        refreshSubdistrictChart(filter)
    }

    fun setCleanLandIndex(score: Double) {
        val status = when {
            score >= 80.0 -> "Sangat Baik"
            score >= 70.0 -> "Baik"
            score >= 60.0 -> "Perlu peningkatan"
            else -> "Darurat Sampah"
        }
        _metrics.update { it.copy(cleanLandIndex = score, indexStatus = status) }
    }

    fun addNotification(title: String, description: String) {
        val newNotif = DlhkNotification(
            id = UUID.randomUUID().toString(),
            title = title,
            description = description,
            timestamp = "Baru Saja",
            isRead = false
        )
        _notificationList.update { listOf(newNotif) + it }
    }

    fun markNotificationsRead() {
        _notificationList.update { list ->
            list.map { it.copy(isRead = true) }
        }
    }

    fun deleteNotification(id: String) {
        _notificationList.update { list -> list.filterNot { it.id == id } }
    }

    // Interactive Map: user can empty a full bin!
    fun cleanTpsBin(id: String) {
        _mapTpsBins.update { list ->
            list.map { bin ->
                if (bin.id == id) {
                    addNotification("TPS Dikosongkan", "Petugas dikerahkan menuju ${bin.name} (${bin.subdistrict})")
                    bin.copy(fillLevelPercent = 5) // Cleaned database status!
                } else {
                    bin
                }
            }
        }
        recalculateTpsGauge()
    }

    // Empty all reports inside a subdistrict
    fun resolveReportsForSubdistrict(name: String) {
        _activeReports.update { list ->
            list.map { report ->
                if (report.subdistrictName == name) {
                    report.copy(status = "Selesai")
                } else {
                    report
                }
            }
        }
        _tableEntries.update { list ->
            list.map { entry ->
                if (entry.name == name) {
                    entry.copy(reportsDone = entry.reportsIn, status = "Baik")
                } else {
                    entry
                }
            }
        }
        addNotification("Evaluasi Berhasil", "Semua laporan masuk Kelurahan $name dialihkan ke status Selesai")
    }

    // Toggle specific report status
    fun updateReportStatus(reportId: String, newStatus: String) {
        _activeReports.update { list ->
            list.map {
                if (it.id == reportId) {
                    val statusText = if (newStatus == "Selesai") "terselesaikan" else "diproses"
                    addNotification("Laporan Diperbarui", "Laporan #${it.id.take(6)} $statusText oleh petugas.")
                    it.copy(status = newStatus)
                } else {
                    it
                }
            }
        }
        // Recalculate metrics based on resolved/unresolved counts
        val activeList = _activeReports.value
        val unresolved = activeList.count { it.status == "Belum Diproses" }
        val resolved = activeList.count { it.status == "Selesai" }
        val rate = if (activeList.isNotEmpty()) (resolved * 100) / activeList.size else 89

        _metrics.update {
            it.copy(
                unresolvedReportsToday = unresolved,
                resolutionRatePercent = rate
            )
        }
    }

    // Dynamic Report Form submission
    fun createTrashReport(subdistrict: String, desc: String, urgency: String, notes: String) {
        val idStr = "REP" + (1000..9999).random().toString()
        val r = TrashReport(
            id = idStr,
            subdistrictName = subdistrict,
            locationDescription = desc,
            reporterName = "Masyarakat Kendari",
            reporterAvatar = "user_icon",
            timestamp = "Baru saja",
            status = "Belum Diproses",
            urgency = urgency,
            notes = notes
        )
        _activeReports.update { listOf(r) + it }
        
        // Update statistics of table
        _tableEntries.update { entries ->
            entries.map { e ->
                if (e.name == subdistrict) {
                    e.copy(
                        reportsIn = e.reportsIn + 1,
                        status = "Perlu Perhatian"
                    )
                } else {
                    e
                }
            }
        }
        // Update KPI metrics
        _metrics.update {
            it.copy(
                totalReportsToday = it.totalReportsToday + 1,
                unresolvedReportsToday = it.unresolvedReportsToday + 1
            )
        }
        addNotification("Aduan Baru Masuk", "Laporan penumpukan sampah di $subdistrict: \"$desc\"")
    }

    // Sorting logic for the Table
    fun sortTable(column: String) {
        if (_sortedColumn.value == column) {
            _sortAscending.value = !_sortAscending.value
        } else {
            _sortedColumn.value = column
            _sortAscending.value = true
        }
        applyTableSorting()
    }

    private fun applyTableSorting() {
        val col = _sortedColumn.value
        val asc = _sortAscending.value
        _tableEntries.update { list ->
            val sorted = when (col) {
                "name" -> list.sortedWith(compareBy { it.name })
                "tpsCount" -> list.sortedWith(compareBy { it.tpsCount })
                "reportsIn" -> list.sortedWith(compareBy { e -> e.reportsIn })
                "reportsDone" -> list.sortedWith(compareBy { e -> e.reportsDone })
                "responseTimeHours" -> list.sortedWith(compareBy { it.responseTimeHours })
                "status" -> list.sortedWith(compareBy { it.status })
                else -> list
            }
            if (asc) sorted else sorted.reversed()
        }
    }

    fun setPage(page: Int) {
        _currentPage.value = page
    }

    // simulated export of data
    fun triggerExportSimulation() {
        viewModelScope.launch {
            _exportResultToast.value = "Menyiapkan file ekspor laporan..."
            delay(1200)
            val csvContent = buildString {
                appendLine("Kelurahan, Jumlah TPS, Laporan Masuk, Laporan Selesai, Waktu Respons")
                _tableEntries.value.forEach {
                    appendLine("${it.name}, ${it.tpsCount}, ${it.reportsIn}, ${it.reportsDone}, ${it.responseTimeHours} jam")
                }
            }
            _exportResultToast.value = "Unduhan Dimulai: Monitoring_Sampah_Report_Juni_2026.csv (${csvContent.length} bytes)"
            addNotification("Ekspor Berhasil", "Berkas .csv laporan seluruh Kelurahan diekspor sukses.")
            delay(4000)
            _exportResultToast.value = null
        }
    }

    private fun loadMockData() {
        // Initial Table Rows
        val initialRows = listOf(
            SubdistrictTableEntry("Anduonohu", 24, 42, 31, 4.2, "Perlu Perhatian"),
            SubdistrictTableEntry("Poasia", 18, 31, 29, 1.8, "Baik"),
            SubdistrictTableEntry("Lepo-Lepo", 15, 25, 22, 2.5, "Cukup"),
            SubdistrictTableEntry("Korumba", 20, 18, 18, 0.9, "Baik"),
            SubdistrictTableEntry("Wundumbatu", 12, 11, 11, 1.2, "Baik"),
            SubdistrictTableEntry("Baruga", 16, 9, 8, 2.1, "Baik"),
            SubdistrictTableEntry("Kambu", 19, 28, 20, 3.4, "Cukup"),
            SubdistrictTableEntry("Bunu", 10, 15, 10, 4.5, "Perlu Perhatian")
        )
        _tableEntries.value = initialRows
        applyTableSorting()

        // Bar Chart Initial Values based on "Minggu Ini"
        refreshSubdistrictChart("Minggu Ini")

        // Map TPS Bins
        _mapTpsBins.value = listOf(
            MapTpsBin("TPS-01", "TPS Pasar Anduonohu", "Anduonohu", 92, -0.3f, 0.2f),
            MapTpsBin("TPS-02", "TPS Bundaran Kantor Gubernur", "Poasia", 45, 0.4f, 0.5f),
            MapTpsBin("TPS-03", "TPS Depan Lippo Plaza", "Lepo-Lepo", 81, -0.6f, -0.4f),
            MapTpsBin("TPS-04", "TPS Jembatan Bahteramas", "Wundumbatu", 15, 0.7f, -0.1f),
            MapTpsBin("TPS-05", "TPS Kampus UHO Gate 1", "Kambu", 63, -0.1f, -0.6f),
            MapTpsBin("TPS-06", "TPS MT Haryono", "Lepo-Lepo", 88, -0.5f, -0.1f),
            MapTpsBin("TPS-07", "TPS By Pass Kendari Beach", "Korumba", 10, 0.2f, -0.3f),
            MapTpsBin("TPS-08", "TPS Pasar Sentral Kota", "Wundumbatu", 95, 0.5f, -0.7f)
        )
        recalculateTpsGauge()

        // Active reports lists
        _activeReports.value = listOf(
            TrashReport("REP4501", "Anduonohu", "Belakang Pasar Anduonohu, tumpukan sampah plastik menggunung", "Budi Santoso", "avatar_1", "30 mnt lalu", "Belum Diproses", "Tinggi", "Perlu truk sampah tambahan"),
            TrashReport("REP3081", "Kambu", "Jalan Mokodompit dekat kos putri, bau menyengat", "Amelia Putri", "avatar_2", "1 jam lalu", "Dalam Proses", "Sedang", "Sedang dikoordinasi dengan kru roda tiga"),
            TrashReport("REP7712", "Lepo-Lepo", "Depan komplek ruko bypass lepas kendali, meluber ke trotoar", "Hendrik", "avatar_3", "2 jam lalu", "Belum Diproses", "Tinggi", "Masyarakat membakar sampah mandiri"),
            TrashReport("REP9021", "Korumba", "Belakang kantor dinas, tumpukan dahan pohon patah", "Dahlan", "avatar_4", "3 jam lalu", "Selesai", "Rendah", "Selesai diangkut damkar"),
            TrashReport("REP5521", "Wundumbatu", "Dekat kontainer sampah utama roboh", "Siti Aminah", "avatar_5", "5 jam lalu", "Selesai", "Sedang", "Kontainer sudah didirikan kembali")
        )

        // Officers profiles
        _officers.value = listOf(
            OfficerPerformance("OFF01", "Rahmat Hidayat", "Driver Truk Anduonohu", "driver_1", 24, 45, 4.8, "Aktif"),
            OfficerPerformance("OFF02", "Agus Setiawan", "Supir Kontainer Lepo-Lepo", "driver_2", 19, 65, 4.5, "Aktif"),
            OfficerPerformance("OFF03", "Yusuf Pratama", "Pembersih Motor Roda 3 Kambu", "driver_3", 15, 32, 4.9, "Istirahat"),
            OfficerPerformance("OFF04", "Bambang Wijaya", "Penyapu Jalan Bypass", "driver_4", 32, 20, 4.7, "Aktif"),
            OfficerPerformance("OFF05", "Dedi Kurniawan", "Driver Truk Poasia", "driver_5", 8, 120, 3.8, "Off")
        )

        // Notifications
        _notificationList.value = listOf(
            DlhkNotification("N1", "Indeks Kebersihan Menurun", "Indeks ESC Clean Land Kota Kendari turun ke 63.8 (Kategori: Perlu peningkatan).", "10 mnt lalu"),
            DlhkNotification("N2", "Laporan Darurat TPS", "TPS Pasar Anduonohu terpantau kapasitas 92% oleh sensor armada.", "1 jam lalu"),
            DlhkNotification("N3", "Presensi Petugas", "5/5 kru armada pengangkut tim pagi telah masuk presensi kerja.", "4 jam lalu"),
            DlhkNotification("N4", "Instruksi Ketua Monitoring", "Lakukan monitoring intensif area bypass menjelang sore hari.", "1 hari lalu")
        )
    }

    private fun refreshSubdistrictChart(timeframe: String) {
        val list = when (timeframe) {
            "Sore Ini" -> listOf(
                SubdistrictReport("Anduonohu", 15),
                SubdistrictReport("Poasia", 9),
                SubdistrictReport("Lepo-Lepo", 8),
                SubdistrictReport("Korumba", 4),
                SubdistrictReport("Wundumbatu", 2)
            )
            "Bulan Ini" -> listOf(
                SubdistrictReport("Anduonohu", 168),
                SubdistrictReport("Poasia", 124),
                SubdistrictReport("Lepo-Lepo", 112),
                SubdistrictReport("Korumba", 82),
                SubdistrictReport("Wundumbatu", 55)
            )
            else -> listOf( // "Minggu Ini"
                SubdistrictReport("Anduonohu", 42),
                SubdistrictReport("Poasia", 31),
                SubdistrictReport("Lepo-Lepo", 25),
                SubdistrictReport("Korumba", 18),
                SubdistrictReport("Wundumbatu", 11)
            )
        }
        _subdistrictReports.value = list
    }

    private fun recalculateTpsGauge() {
        val bins = _mapTpsBins.value
        val total = 937 // Keep 937 matching image_0 screen
        // Count statuses on the mock list of 8 bins to extrapolate total ratio
        val counts = bins.groupBy {
            when {
                it.fillLevelPercent >= 85 -> "PENUH"
                it.fillLevelPercent >= 50 -> "HAMPIR"
                else -> "TERSEDIA"
            }
        }
        val highBins = counts["PENUH"]?.size ?: 1
        val midBins = counts["HAMPIR"]?.size ?: 2
        val lowBins = counts["TERSEDIA"]?.size ?: 5

        val sampleTotal = bins.size
        val pHigh = (highBins.toDouble() / sampleTotal)
        val pMid = (midBins.toDouble() / sampleTotal)

        val full = (total * pHigh).toInt().coerceAtLeast(50)
        val near = (total * pMid).toInt().coerceAtLeast(100)
        val avail = total - full - near

        _tpsStatus.value = TpsStatusData(
            totalTps = total,
            tersediaCount = avail,
            hampirPenuhCount = near,
            penuhCount = full
        )
    }

    // Live Simulator Ticks: simulate dynamic reports popping in/out
    private fun startPeriodicDataRefresh() {
        viewModelScope.launch {
            while (true) {
                delay(12000) // Ticks every 12 seconds
                // Simulate fluctuation of waste tonnage or reports incoming
                val fluctuation = (-3..4).random()
                if (fluctuation > 0 && Math.random() > 0.5) {
                    // Generate random notification and increment reports today
                    val subdistricts = listOf("Anduonohu", "Poasia", "Lepo-Lepo", "Korumba", "Wundumbatu")
                    val sub = subdistricts.random()
                    _metrics.update {
                        it.copy(
                            totalReportsToday = it.totalReportsToday + 1,
                            unresolvedReportsToday = it.unresolvedReportsToday + 1,
                            wasteTonnage = it.wasteTonnage + (0.5 + Math.random() * 1.6)
                        )
                    }
                    createTrashReport(
                        sub,
                        "${listOf("Tumpukan kantong hitam", "Limbah sayuran pasar meluap", "Kotak styrofoam liar").random()} di area pinggir jalan.",
                        listOf("Sedang", "Tinggi", "Rendah").random(),
                        "Laporan otomatis terdeteksi via sensor IoT Monitoring Sampah Kampus."
                    )
                } else if (_metrics.value.unresolvedReportsToday > 3 && Math.random() > 0.6) {
                    // Simulate an officer resolving an issue!
                    val unsolvedNotifs = _activeReports.value.filter { it.status != "Selesai" }
                    if (unsolvedNotifs.isNotEmpty()) {
                        val target = unsolvedNotifs.random()
                        updateReportStatus(target.id, "Selesai")
                    }
                }
            }
        }
    }
}
