package com.example.data

import kotlinx.coroutines.flow.Flow

class KreditRepository(private val dao: KreditDao) {

    val allNasabah: Flow<List<Nasabah>> = dao.getAllNasabah()
    val allSetoran: Flow<List<Setoran>> = dao.getAllSetoran()

    suspend fun getNasabahByName(nama: String): Nasabah? {
        return dao.getNasabahByName(nama)
    }

    suspend fun registerNasabah(nama: String, plafon: Double, tenor: Int): Result<Unit> {
        if (nama.trim().isEmpty()) {
            return Result.failure(IllegalArgumentException("Nama tidak boleh kosong"))
        }
        val existing = dao.getNasabahByName(nama.trim())
        if (existing != null && existing.sisaTenor > 0) {
            return Result.failure(IllegalArgumentException("Debitur dengan nama ini sudah memiliki kontrak aktif!"))
        }

        val angsuranBulanan = hitungAngsuran(plafon)
        val totalSisaHutang = angsuranBulanan * tenor

        val nasabah = Nasabah(
            nama = nama.trim(),
            plafon = plafon,
            tenor = tenor,
            sisaTenor = tenor,
            sisaHutang = totalSisaHutang
        )
        dao.insertNasabah(nasabah)
        return Result.success(Unit)
    }

    suspend fun simpanSetoran(nama: String, jumlahSetoran: Double): Result<Unit> {
        val nasabah = dao.getNasabahByName(nama) ?: return Result.failure(IllegalArgumentException("Debitur tidak ditemukan"))
        if (nasabah.sisaTenor <= 0) {
            return Result.failure(IllegalArgumentException("Kontrak debitur sudah lunas / selesai!"))
        }

        // Insert the setoran payment
        val setoran = Setoran(
            nasabahNama = nama,
            jumlahSetoran = jumlahSetoran
        )
        dao.insertSetoran(setoran)

        // Decrement tenor by 1 month and decrement remaining debt by payment amount
        val sisaTenorBaru = (nasabah.sisaTenor - 1).coerceAtLeast(0)
        val sisaHutangBaru = (nasabah.sisaHutang - jumlahSetoran).coerceAtLeast(0.0)

        val nasabahTerupdate = nasabah.copy(
            sisaTenor = sisaTenorBaru,
            sisaHutang = if (sisaTenorBaru == 0) 0.0 else sisaHutangBaru
        )
        dao.updateNasabah(nasabahTerupdate)
        return Result.success(Unit)
    }

    suspend fun deleteNasabah(nasabah: Nasabah) {
        dao.deleteNasabah(nasabah)
    }

    /*
     * Calculates monthly installment in Rupiah based on loan principal distributed.
     * Aligned exactly with the Google Apps Script specification.
     */
    fun hitungAngsuran(plafon: Double): Double {
        return when (plafon.toLong()) {
            1000000L -> 110000.0
            1500000L -> 170000.0
            2000000L -> 220000.0
            2500000L -> 270000.0
            3000000L -> 320000.0
            3500000L -> 370000.0
            4000000L -> 420000.0
            4500000L -> 470000.0
            5000000L -> 530000.0
            else -> plafon * 0.11 // default fallback
        }
    }
}
