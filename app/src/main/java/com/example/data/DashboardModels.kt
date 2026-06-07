package com.example.data

// KPI Metrics Model
data class DashboardMetrics(
    val wasteTonnage: Double, // e.g. 256.4
    val tonnageTrendPercent: Double, // e.g. +2.4
    val totalReportsToday: Int, // e.g. 127
    val unresolvedReportsToday: Int, // e.g. 12
    val resolutionRatePercent: Int, // e.g. 89%
    val cleanLandIndex: Double, // e.g. 63.8
    val indexStatus: String // e.g. "Perlu peningkatan"
)

// Chart Item for Report per Subdistrict (Kelurahan)
data class SubdistrictReport(
    val subdistrictName: String,
    val reportCount: Int
)

// TPS Status breakdown (Total, Tersedia, Hampir Penuh, Penuh)
data class TpsStatusData(
    val totalTps: Int,
    val tersediaCount: Int,
    val hampirPenuhCount: Int,
    val penuhCount: Int
) {
    val tersediaPercent: Int get() = if (totalTps > 0) Math.round((tersediaCount.toDouble() / totalTps) * 100).toInt() else 0
    val hampirPenuhPercent: Int get() = if (totalTps > 0) Math.round((hampirPenuhCount.toDouble() / totalTps) * 100).toInt() else 0
    val penuhPercent: Int get() = if (totalTps > 0) Math.round((penuhCount.toDouble() / totalTps) * 100).toInt() else 0
}

// Table row representation for "Skor Kebersihan per Kelurahan"
data class SubdistrictTableEntry(
    val name: String,
    val tpsCount: Int,
    val reportsIn: Int,
    val reportsDone: Int,
    val responseTimeHours: Double,
    val status: String // "Baik", "Cukup", "Perlu Perhatian"
)

// Individual Report inside the active list
data class TrashReport(
    val id: String,
    val subdistrictName: String,
    val locationDescription: String,
    val reporterName: String,
    val reporterAvatar: String,
    val timestamp: String,
    val status: String, // "Belum Diproses", "Dalam Proses", "Selesai"
    val urgency: String, // "Tinggi", "Sedang", "Rendah"
    val notes: String = ""
)

// Active Waste collection officers (performance tracker)
data class OfficerPerformance(
    val id: String,
    val name: String,
    val role: String,
    val avatarUrl: String,
    val tasksCompleted: Int,
    val avgResponseMinutes: Int,
    val rating: Double,
    val currentStatus: String // "Aktif", "Istirahat", "Off"
)

// Notifications system
data class DlhkNotification(
    val id: String,
    val title: String,
    val description: String,
    val timestamp: String,
    val isRead: Boolean = false
)
