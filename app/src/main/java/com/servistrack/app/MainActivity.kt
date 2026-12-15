package com.servistrack.app

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Alignment
import kotlinx.coroutines.launch
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.servistrack.app.data.local.database.ServisTrackDatabase
import com.servistrack.app.data.local.entity.Pengguna
import com.servistrack.app.data.repository.PenggunaRepository
import com.servistrack.app.data.repository.PesananRepository
import com.servistrack.app.data.repository.LayananServisRepository
import com.servistrack.app.data.repository.AkunRepository
import com.servistrack.app.data.repository.ChatRepository
import com.servistrack.app.data.repository.TempatServisRepository
import com.servistrack.app.data.repository.AlamatRepository
import com.servistrack.app.ui.auth.AuthViewModel
import com.servistrack.app.ui.auth.GoogleSignInHelper
import com.servistrack.app.ui.auth.GoogleSignInCallback
import com.servistrack.app.ui.auth.FacebookLoginHelper
import com.servistrack.app.ui.auth.FacebookLoginCallback
import com.servistrack.app.ui.auth.FacebookProfile
import com.servistrack.app.ui.auth.LoginScreen
import com.servistrack.app.ui.home.ChatRoomScreen
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import com.servistrack.app.ui.auth.RegisterCustomerScreen
import com.servistrack.app.ui.auth.RegisterScreen
import com.servistrack.app.ui.auth.RegisterTechnicianScreen
import com.servistrack.app.ui.auth.SplashScreen
import com.servistrack.app.ui.home.AjukanServisScreen
import com.servistrack.app.ui.home.AjukanServisViewModel
import com.servistrack.app.ui.home.CustomerDashboardScreen
import com.servistrack.app.ui.home.CustomerViewModel
import com.servistrack.app.ui.home.TechnicianDashboardScreen
import com.servistrack.app.ui.home.TechnicianViewModel
import com.servistrack.app.ui.home.PesananDetailScreen
import com.servistrack.app.domain.model.ServisStatus
import com.servistrack.app.ui.theme.ServisTrackTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private lateinit var googleSignInHelper: GoogleSignInHelper
    private lateinit var facebookLoginHelper: FacebookLoginHelper
    private lateinit var authViewModel: AuthViewModel

    // Launcher untuk Google Sign-In
    private val googleSignInLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        googleSignInHelper.handleSignInResult(
            GoogleSignInHelper.REQUEST_CODE_GOOGLE_SIGN_IN,
            result.resultCode,
            result.data
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )

        val db = ServisTrackDatabase.getInstance(this)
        val userRepo = PenggunaRepository(db.penggunaDao())
        authViewModel =
            ViewModelProvider(this, AuthViewModel.Factory(userRepo))[AuthViewModel::class.java]

        val pesananRepository = PesananRepository(db)
        val tempatServisRepository = TempatServisRepository(db.tempatServisDao())
        val layananServisRepository = LayananServisRepository(db.layananServisDao())
        val alamatRepository = AlamatRepository(db.alamatDao())
        val chatRepository = ChatRepository(db.chatDao(), db.penggunaDao())
        val akunRepository = AkunRepository(db)

        googleSignInHelper = GoogleSignInHelper(this)
        facebookLoginHelper = FacebookLoginHelper(this)

        setContent {
            ServisTrackTheme {
                val navController = rememberNavController()
                NavHost(navController, startDestination = "splash") {
                    composable("splash") {
                        SplashScreen(onNavigate = { navController.navigate("login") })
                    }
                    composable("login") {
                        LoginScreen(
                            navController = navController,
                            onRegister = { navController.navigate("register") },
                            onGoogleSignIn = { handleGoogleSignIn() },
                            onFacebookLogin = { handleFacebookLogin() },
                            viewModel = authViewModel
                        )
                    }
                    composable("register") {
                        RegisterScreen(
                            onRegisterCustomer = {
                                navController.navigate("register/customer")
                            },
                            onRegisterTechnician = {
                                navController.navigate("register/technician")
                            },
                            onBackToLogin = { navController.popBackStack() }
                        )
                    }
                    composable("register/customer") {
                        RegisterCustomerScreen(
                            onRegister = { nama, email, nomorTelepon, nomorWhatsApp, alamat, provinsi, kab, kec, password, fotoProfil, onFinished ->
                                this@MainActivity.lifecycleScope.launch {
                                    try {
                                        val userId = authViewModel.registerCustomer(
                                            nama, email, nomorTelepon, nomorWhatsApp,
                                            alamat, provinsi, kab, kec, password, fotoProfil
                                        )
                                        alamatRepository.simpan(
                                            com.servistrack.app.data.local.entity.Alamat(
                                                penggunaId = userId,
                                                jalan = alamat.orEmpty(),
                                                provinsi = provinsi,
                                                kota = kab,
                                                kecamatan = kec,
                                                utama = true
                                            )
                                        )
                                        navController.navigate("home/pelanggan/$userId") {
                                            popUpTo("splash") { inclusive = true }
                                        }
                                    } catch (e: Exception) {
                                        android.widget.Toast.makeText(
                                            this@MainActivity,
                                            "Gagal mendaftar: ${e.message ?: "email mungkin sudah terdaftar"}",
                                            android.widget.Toast.LENGTH_LONG
                                        ).show()
                                    } finally {
                                        onFinished()
                                    }
                                }
                            },
                            onBackToLogin = { navController.popBackStack() }
                        )
                    }
                    composable("register/technician") {
                        RegisterTechnicianScreen(
                            onRegister = { nama, email, nomorTelepon, nomorWhatsApp,
                                           password, alamatToko, provinsi, kab, kec,
                                           kategoriKeahlian, pengalamanKerja,
                                           sertifikatKeahlian, areaJangkauan, deskripsiToko, fotoProfil ->
                                this@MainActivity.lifecycleScope.launch {
                                    try {
                                        val userId = authViewModel.registerTechnician(
                                            nama, email, nomorTelepon, nomorWhatsApp,
                                            alamatToko, provinsi, kab, kec, kategoriKeahlian,
                                            pengalamanKerja, sertifikatKeahlian,
                                            areaJangkauan, deskripsiToko, password, fotoProfil
                                        )
                                        // Kategori yang dipilih saat daftar langsung menjadi layanan servis.
                                        layananServisRepository.sinkronDariKategori(
                                            userId,
                                            kategoriKeahlian
                                        )
                                        navController.navigate("home/teknisi/$userId") {
                                            popUpTo("splash") { inclusive = true }
                                        }
                                    } catch (e: Exception) {
                                        // Error akan ditangani oleh viewModel atau tampilkan snackbar
                                    }
                                }
                            },
                            onBackToLogin = { navController.popBackStack() }
                        )
                    }
                    composable(
                        "home/{role}/{penggunaId}",
                        arguments = listOf(
                            navArgument("role") { type = NavType.StringType },
                            navArgument("penggunaId") { type = NavType.LongType }
                        )
                    ) { backStackEntry ->
                        val role = backStackEntry.arguments?.getString("role") ?: "pelanggan"
                        val penggunaId = backStackEntry.arguments?.getLong("penggunaId") ?: 0L

                        if (role == "pelanggan") {
                            val customerViewModel = remember(penggunaId) {
                                CustomerViewModel(
                                    userRepo,
                                    pesananRepository,
                                    tempatServisRepository,
                                    alamatRepository,
                                    chatRepository,
                                    layananServisRepository,
                                    penggunaId
                                )
                            }
                            CustomerDashboardScreen(
                                viewModel = customerViewModel,
                                onAjukanServis = { teknisiId ->
                                    if (penggunaId == 0L) {
                                        navController.navigate("login")
                                    } else {
                                        navController.navigate("ajukan-servis/$penggunaId/$teknisiId")
                                    }
                                },
                                onPesananClick = { pesananId ->
                                    navController.navigate("detail/$pesananId")
                                },
                                onChatPeer = { lawanId ->
                                    navController.navigate("chat/$lawanId/$penggunaId")
                                },
                                onLogout = {
                                    authViewModel.clearResult()
                                    navController.navigate("login") {
                                        popUpTo("splash") { inclusive = true }
                                    }
                                }
                            )
                        } else {
                            val technicianViewModel = remember(penggunaId) {
                                TechnicianViewModel(
                                    pesananRepository,
                                    userRepo,
                                    layananServisRepository,
                                    chatRepository,
                                    akunRepository,
                                    penggunaId
                                )
                            }
                            TechnicianDashboardScreen(
                                viewModel = technicianViewModel,
                                onPesananClick = { pesananId ->
                                    navController.navigate("detail/$pesananId")
                                },
                                onChatPeer = { lawanId ->
                                    navController.navigate("chat/$lawanId/$penggunaId")
                                },
                                onLogout = {
                                    authViewModel.clearResult()
                                    navController.navigate("login") {
                                        popUpTo("splash") { inclusive = true }
                                    }
                                }
                            )
                        }
                    }
                    composable(
                        "ajukan-servis/{penggunaId}/{teknisiId}",
                        arguments = listOf(
                            navArgument("penggunaId") { type = NavType.LongType },
                            navArgument("teknisiId") { type = NavType.LongType }
                        )
                    ) { backStackEntry ->
                        val penggunaId = backStackEntry.arguments?.getLong("penggunaId") ?: 0L
                        val teknisiId = backStackEntry.arguments?.getLong("teknisiId") ?: 0L

                        val ajukanViewModel = remember(penggunaId, teknisiId) {
                            AjukanServisViewModel(
                                userRepo,
                                tempatServisRepository,
                                pesananRepository,
                                penggunaId,
                                teknisiId
                            )
                        }

                        AjukanServisScreen(
                            viewModel = ajukanViewModel,
                            onBack = { navController.popBackStack() },
                            onSuccess = {
                                navController.popBackStack()
                                // Refresh dashboard
                            }
                        )
                    }
                    composable(
                        "detail/{pesananId}",
                        arguments = listOf(navArgument("pesananId") { type = NavType.LongType })
                    ) { backStackEntry ->
                        val pesananId = backStackEntry.arguments?.getLong("pesananId") ?: 0L

                        val detailState by pesananRepository.observeDetail(pesananId)
                            .collectAsState(initial = null)
                        val detail = detailState

                        if (detail != null) {
                            PesananDetailScreen(
                                detail = detail,
                                riwayatStatus = detail.riwayatStatus,
                                onBack = { navController.popBackStack() },
                                onBatalkan = {
                                    lifecycleScope.launch {
                                        pesananRepository.ubahStatus(
                                            pesananId,
                                            ServisStatus.DIBATALKAN,
                                            "Dibatalkan oleh pelanggan",
                                            "Pelanggan"
                                        )
                                    }
                                },
                                onPesanLagi = {
                                    navController.navigate("ajukan-servis/${detail.pengguna.id}")
                                },
                                onHubungiTeknisi = {
                                    lifecycleScope.launch {
                                        val teknisiId = detail.pesanan.teknisiId
                                            ?: userRepo.getFirstTeknisi()?.id
                                        if (teknisiId == null) {
                                            android.widget.Toast.makeText(
                                                this@MainActivity,
                                                "Teknisi belum ditentukan",
                                                android.widget.Toast.LENGTH_SHORT
                                            ).show()
                                        } else {
                                            navController.navigate("chat/$teknisiId/${detail.pengguna.id}")
                                        }
                                    }
                                },
                                onKirimRating = { rating ->
                                    lifecycleScope.launch {
                                        try {
                                            val teknisiId = detail.pesanan.teknisiId
                                                ?: userRepo.getFirstTeknisi()?.id
                                            if (teknisiId == null) {
                                                android.widget.Toast.makeText(
                                                    this@MainActivity,
                                                    "Belum ada teknisi untuk dinilai",
                                                    android.widget.Toast.LENGTH_SHORT
                                                ).show()
                                            } else {
                                                pesananRepository.kirimUlasan(
                                                    pesananId,
                                                    teknisiId,
                                                    detail.pengguna.id,
                                                    rating = rating
                                                )
                                                android.widget.Toast.makeText(
                                                    this@MainActivity,
                                                    "Nilai $rating bintang terkirim",
                                                    android.widget.Toast.LENGTH_SHORT
                                                ).show()
                                            }
                                        } catch (e: Exception) {
                                            android.widget.Toast.makeText(
                                                this@MainActivity,
                                                "Gagal mengirim nilai: ${e.message}",
                                                android.widget.Toast.LENGTH_LONG
                                            ).show()
                                        }
                                    }
                                },
                                onKirimKomentar = { komentar ->
                                    lifecycleScope.launch {
                                        try {
                                            val teknisiId = detail.pesanan.teknisiId
                                                ?: userRepo.getFirstTeknisi()?.id
                                            if (teknisiId == null) {
                                                android.widget.Toast.makeText(
                                                    this@MainActivity,
                                                    "Belum ada teknisi untuk dikomentari",
                                                    android.widget.Toast.LENGTH_SHORT
                                                ).show()
                                            } else {
                                                pesananRepository.kirimUlasan(
                                                    pesananId,
                                                    teknisiId,
                                                    detail.pengguna.id,
                                                    komentar = komentar
                                                )
                                                android.widget.Toast.makeText(
                                                    this@MainActivity,
                                                    "Komentar terkirim",
                                                    android.widget.Toast.LENGTH_SHORT
                                                ).show()
                                            }
                                        } catch (e: Exception) {
                                            android.widget.Toast.makeText(
                                                this@MainActivity,
                                                "Gagal mengirim komentar: ${e.message}",
                                                android.widget.Toast.LENGTH_LONG
                                            ).show()
                                        }
                                    }
                                }
                            )
                        } else {
                            Text(
                                text = "Pesanan tidak ditemukan",
                                modifier = Modifier.fillMaxSize().padding(16.dp)
                            )
                        }
                    }
                    composable(
                        "chat/{peerId}/{currentUserId}",
                        arguments = listOf(
                            navArgument("peerId") { type = NavType.LongType },
                            navArgument("currentUserId") { type = NavType.LongType }
                        )
                    ) { backStackEntry ->
                        val peerId = backStackEntry.arguments?.getLong("peerId") ?: 0L
                        val currentUserId = backStackEntry.arguments?.getLong("currentUserId") ?: 0L
                        ChatRoomScreen(
                            chatRepository = chatRepository,
                            penggunaRepository = userRepo,
                            currentUserId = currentUserId,
                            peerId = peerId,
                            onBack = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        // Facebook login result di-handle oleh callbackManager
        facebookLoginHelper.handleActivityResult(requestCode, resultCode, data)
        // Google Sign-In result di-handle oleh googleSignInLauncher
    }

    /**
     * Handle Google Sign-In flow
     */
    private fun handleGoogleSignIn() {
        googleSignInHelper.signIn(object : GoogleSignInCallback {
            override fun onGoogleSignInSuccess(account: GoogleSignInAccount) {
                runOnUiThread {
                    processSocialLogin(
                        email = account.email ?: "",
                        name = account.displayName ?: "",
                        pictureUrl = account.photoUrl?.toString() ?: "",
                        provider = "google"
                    )
                }
            }

            override fun onGoogleSignInError(exception: Exception) {
                runOnUiThread {
                    authViewModel.setLoginError("Google Sign-In gagal: ${exception.message}")
                }
            }
        })
    }

    /**
     * Handle Facebook Login flow
     */
    private fun handleFacebookLogin() {
        facebookLoginHelper.login(object : FacebookLoginCallback {
            override fun onFacebookLoginSuccess(profile: FacebookProfile) {
                runOnUiThread {
                    processSocialLogin(
                        email = profile.email,
                        name = profile.name,
                        pictureUrl = profile.pictureUrl,
                        provider = "facebook"
                    )
                }
            }

            override fun onFacebookLoginError(exception: Exception) {
                runOnUiThread {
                    authViewModel.setLoginError("Facebook Login gagal: ${exception.message}")
                }
            }
        })
    }

    /**
     * Proses login sosial: cek database, login atau register otomatis
     */
    private fun processSocialLogin(
        email: String,
        name: String,
        pictureUrl: String,
        provider: String
    ) {
        lifecycleScope.launch {
            authViewModel.setLoginError("")

            val existingUser = authViewModel.repository.cariBerdasarkanEmail(email)

            if (existingUser != null) {
                val role = when (existingUser.role) {
                    com.servistrack.app.domain.model.Role.PELANGGAN -> "pelanggan"
                    com.servistrack.app.domain.model.Role.ADMIN -> "teknisi"
                }
                authViewModel.setLoginSuccess(existingUser)
                // Navigasi harus di UI thread
                runOnUiThread {
                    // Note: navController tidak accessible di sini karena di luar composable
                    // Kita handle navigasi lewat LoginScreen yang observe loginResult
                }
            } else {
                val randomPassword = java.util.UUID.randomUUID().toString()
                val userId = authViewModel.register(name, email, randomPassword, "pelanggan")

                if (userId > 0) {
                    val newUserCreated = authViewModel.repository.detail(userId)
                    if (newUserCreated != null) {
                        authViewModel.setLoginSuccess(newUserCreated)
                        runOnUiThread {
                            // Navigasi handle di LoginScreen
                        }
                    }
                } else {
                    authViewModel.setLoginError("Gagal membuat akun dari $provider")
                }
            }
        }
    }
}
