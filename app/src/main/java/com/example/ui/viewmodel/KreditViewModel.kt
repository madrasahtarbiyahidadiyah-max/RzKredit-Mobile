package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.KreditDatabase
import com.example.data.KreditRepository
import com.example.data.Nasabah
import com.example.data.Setoran
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class KreditViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: KreditRepository

    // Theme switching (Default is Dark theme to match RZ-POS black cosmic vibe)
    private val _isDarkMode = MutableStateFlow(true)
    val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

    // Portal admin authentication state
    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    private val _loginError = MutableStateFlow<String?>(null)
    val loginError: StateFlow<String?> = _loginError.asStateFlow()

    // Interactive form input holding states
    val registerNama = MutableStateFlow("")
    val registerPlafon = MutableStateFlow(1000000.0)
    val registerTenor = MutableStateFlow(12)

    val inputSetorNama = MutableStateFlow("")
    val inputSetorJumlah = MutableStateFlow(0.0)

    // Main DB flows
    val allNasabah: StateFlow<List<Nasabah>>
    val allSetoran: StateFlow<List<Setoran>>

    // Live derived dashboard status aggregates
    val totalDebitur: StateFlow<Int>
    val totalPiutangDebited: StateFlow<Double> // Total original receivable: sum of (installment * tenor)
    val totalUangMasuk: StateFlow<Double>      // Real cash payments collected
    val totalOutstandingSaldo: StateFlow<Double> // net receivable remaining: totalDebited - totalUangMasuk

    init {
        val database = KreditDatabase.getDatabase(application)
        repository = KreditRepository(database.kreditDao())

        allNasabah = repository.allNasabah
            .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

        allSetoran = repository.allSetoran
            .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

        // Calculate aggregates reactively from data flows
        totalDebitur = allNasabah
            .map { list -> list.count { it.sisaTenor > 0 } }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

        totalPiutangDebited = allNasabah
            .map { list ->
                list.sumOf { repository.hitungAngsuran(it.plafon) * it.tenor }
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

        totalUangMasuk = allSetoran
            .map { list -> list.sumOf { it.jumlahSetoran } }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

        totalOutstandingSaldo = allNasabah
            .map { list -> list.sumOf { it.sisaHutang } }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

        // Seed demo data if database is completely empty
        viewModelScope.launch {
            allNasabah.first { true } // wait for first flow result
            if (allNasabah.value.isEmpty()) {
                seedDemoData()
            }
        }
    }

    fun toggleTema() {
        _isDarkMode.value = !_isDarkMode.value
    }

    fun login(username: String, sandi: String) {
        if (username.lowercase() == "rzkarim" && sandi == "rzkarim") {
            _isLoggedIn.value = true
            _loginError.value = null
        } else {
            _isLoggedIn.value = false
            _loginError.value = "Username atau Sandi Salah! (Gunakan 'rzkarim' / 'rzkarim')"
        }
    }

    fun logout() {
        _isLoggedIn.value = false
    }

    fun resetLoginError() {
        _loginError.value = null
    }

    // Handles borrower automatic registration
    fun simpanKontrakBaru(onDone: (Result<Unit>) -> Unit) {
        viewModelScope.launch {
            val res = repository.registerNasabah(
                nama = registerNama.value,
                plafon = registerPlafon.value,
                tenor = registerTenor.value
            )
            if (res.isSuccess) {
                registerNama.value = ""
                // keep other selections at default
            }
            onDone(res)
        }
    }

    // Handles monthly cash transaction payment
    fun simpanSetoranSelesai(onDone: (Result<Unit>) -> Unit) {
        viewModelScope.launch {
            val res = repository.simpanSetoran(
                nama = inputSetorNama.value,
                jumlahSetoran = inputSetorJumlah.value
            )
            if (res.isSuccess) {
                inputSetorNama.value = ""
                inputSetorJumlah.value = 0.0
            }
            onDone(res)
        }
    }

    // Deletes borrower entity records
    fun hapusNasabah(nasabah: Nasabah) {
        viewModelScope.launch {
            repository.deleteNasabah(nasabah)
        }
    }

    // Helper calculate installment
    fun getInstallmentForPlafon(plafon: Double): Double {
        return repository.hitungAngsuran(plafon)
    }

    // Automatic seeding of typical Indonesian loan records
    private suspend fun seedDemoData() {
        // Debitur 1: Lutfia Karim
        repository.registerNasabah("Lutfia Karim", 1500000.0, 12)
        // Simulate monthly paid installments
        repository.simpanSetoran("Lutfia Karim", 170000.0)
        repository.simpanSetoran("Lutfia Karim", 170000.0)

        // Debitur 2: Ahmad Syafi'i
        repository.registerNasabah("Ahmad Syafi'i", 3000000.0, 24)

        // Debitur 3: Diana Lestari
        repository.registerNasabah("Diana Lestari", 5000000.0, 12)
        repository.simpanSetoran("Diana Lestari", 530000.0)

        // Debitur 4: rzkarim himself
        repository.registerNasabah("rzkarim", 1000000.0, 12)
    }
}
