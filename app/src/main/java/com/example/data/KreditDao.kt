package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface KreditDao {
    @Query("SELECT * FROM nasabah ORDER BY tanggalDaftar DESC")
    fun getAllNasabah(): Flow<List<Nasabah>>

    @Query("SELECT * FROM nasabah WHERE nama = :nama LIMIT 1")
    suspend fun getNasabahByName(nama: String): Nasabah?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNasabah(nasabah: Nasabah)

    @Update
    suspend fun updateNasabah(nasabah: Nasabah)

    @Delete
    suspend fun deleteNasabah(nasabah: Nasabah)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSetoran(setoran: Setoran)

    @Query("SELECT * FROM setoran ORDER BY tanggalBayar DESC")
    fun getAllSetoran(): Flow<List<Setoran>>
}
