package mx.com.virtualhand.LibriX

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import mx.com.virtualhand.LibriX.data.*
import mx.com.virtualhand.LibriX.domain.*
import mx.com.virtualhand.LibriX.ui.libros.LibrosScreen
import mx.com.virtualhand.LibriX.ui.screens.*
import mx.com.virtualhand.LibriX.ui.theme.InvexTheme
import mx.com.virtualhand.LibriX.ui.viewmodels.*

class MainActivity : ComponentActivity() {

    private lateinit var googleLoginCallback: (GoogleSignInAccount?) -> Unit

    private val googleLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
        val account = try { task.result } catch (e: Exception) { null }
        googleLoginCallback(account)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Repositorios y casos de uso usando Firebase
        val authUseCase = AuthUseCase(AuthRepository(FirebaseAuth.getInstance()))
        val productRepo = LibroRepository(FirebaseFirestore.getInstance())
        val productUseCase = LibroUseCase(productRepo)
        val movementRepo = PrestamoRepository(FirebaseFirestore.getInstance())
        val movementUseCase = PrestamoUseCase(movementRepo)
        val categoryRepo = GeneroRepository(FirebaseFirestore.getInstance())
        val reportRepo = ReportRepository(FirebaseFirestore.getInstance())

        setContent {

            // ViewModels
            val loginViewModel: LoginViewModel = viewModel(
                factory = LoginViewModelFactory(authUseCase)
            )

            val productViewModel: LibroViewModel = viewModel(
                factory = LibroViewModelFactory(productUseCase)
            )

            val movementsViewModel: MovementViewModel = viewModel(
                factory = MovementViewModelFactory(movementRepo)
            )

            val categoryViewModel: GeneroViewModel = viewModel(
                factory = GeneroViewModelFactory(categoryRepo)
            )

            val reportViewModel: ReportViewModel = viewModel(
                factory = ReportViewModelFactory(reportRepo)
            )

            // Estado de navegación
            val uiState by loginViewModel.uiState.collectAsState()
            var currentScreen by remember { mutableStateOf("dashboard") }

            InvexTheme {
                when {
                    // Usuario NO logueado
                    !uiState.isLoggedIn -> {
                        LoginScreen(
                            state = uiState,
                            onGoogleLogin = { startGoogleLogin(loginViewModel) }
                        )
                    }

                    // Dashboard
                    currentScreen == "dashboard" -> {
                        MainScreen(
                            loginViewModel = loginViewModel,
                            onNavigateToProducts = { currentScreen = "products" },
                            onNavigateToMovements = { currentScreen = "movements" },
                            onNavigateToReports = { currentScreen = "reports" }, // <-- agregado
                            onNavigateToCategories = { currentScreen = "categories" },
                        )
                    }

                    // Pantalla de productos
                    currentScreen == "products" -> {
                        LibrosScreen(
                            libroVM = productViewModel,   // 🔥 nombre correcto
                            onBack = { currentScreen = "dashboard" }
                        )
                    }


                    // Pantalla de movimientos
                    currentScreen == "movements" -> {
                        PrestamosScreen(
                            onBack = { currentScreen = "dashboard" },
                            movementViewModel = movementsViewModel,
                            libroViewModel = productViewModel
                        )
                    }

                    // Pantalla de categorías
                    currentScreen == "categories" -> {
                        CategoriesScreen(
                            categoryVM = categoryViewModel,
                            productVM = productViewModel,
                            onBack = { currentScreen = "dashboard" }
                        )
                    }

                    // Pantalla de reportes
                    currentScreen == "reports" -> {
                        ReportScreen(
                            viewModel = reportViewModel,
                            onBack = { currentScreen = "dashboard" }
                        )
                    }
                }
            }
        }
    }

    private fun startGoogleLogin(viewModel: LoginViewModel) {
        googleLoginCallback = { account ->
            if (account != null) viewModel.loginWithGoogle(account)
        }

        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(getString(R.string.default_web_client_id))
            .requestEmail()
            .build()

        val googleClient = GoogleSignIn.getClient(this, gso)
        googleLauncher.launch(googleClient.signInIntent)
    }
}