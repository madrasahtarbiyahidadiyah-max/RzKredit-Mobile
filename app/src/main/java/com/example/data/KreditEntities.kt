package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "nasabah")
data class Nasabah(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nama: String,
    val plafon: Double,       // Loan principal (e.g. 1000000.0)
    val tenor: Int,          // Total tenor months (12 or 24)
    val sisaTenor: Int,      // Remaining tenor months
    val sisaHutang: Double,     // Remaining outstanding balance (Angsuran * sisaTenor)
    val tanggalDaftar: Long = System.currentTimeMillis()
)

@Entity(tableName = "setoran")
data class Setoran(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nasabahNama: String,  // Referencing borrower name for matching
    val jumlahSetoran: Double, // Paid amount (normally matches monthly installment)
    val tanggalBayar: Long = System.currentTimeMillis()
)
