package com.personal.kidsfeestracker.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.personal.kidsfeestracker.ui.backup.DataBackupScreen
import com.personal.kidsfeestracker.ui.backup.DataBackupViewModel
import com.personal.kidsfeestracker.ui.di.kidsFeesViewModelFactory
import com.personal.kidsfeestracker.ui.fee.AddEditFeeScreen
import com.personal.kidsfeestracker.ui.fee.AddEditFeeViewModel
import com.personal.kidsfeestracker.ui.home.HomeScreen
import com.personal.kidsfeestracker.ui.home.HomeViewModel
import com.personal.kidsfeestracker.ui.kid.AddEditKidScreen
import com.personal.kidsfeestracker.ui.kid.AddEditKidViewModel
import com.personal.kidsfeestracker.ui.kid.KidDetailScreen
import com.personal.kidsfeestracker.ui.kid.KidDetailViewModel

@Composable
fun KidsFeesNavHost(modifier: Modifier = Modifier) {
    val factory = kidsFeesViewModelFactory()
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Routes.Home,
        modifier = modifier,
    ) {
        composable(Routes.Home) {
            val vm: HomeViewModel = viewModel(factory = factory)
            HomeScreen(
                viewModel = vm,
                onAddKid = { navController.navigate(Routes.AddKid) },
                onKidClick = { navController.navigate(Routes.kidDetail(it)) },
                onBackup = { navController.navigate(Routes.DataBackup) },
            )
        }
        composable(Routes.AddKid) {
            val vm: AddEditKidViewModel = viewModel(key = "add_kid", factory = factory)
            AddEditKidScreen(kidId = null, viewModel = vm, onNavigateBack = { navController.popBackStack() })
        }
        composable(
            route = Routes.EditKid,
            arguments = listOf(navArgument("kidId") { type = NavType.LongType }),
        ) { entry ->
            val kidId = entry.arguments?.getLong("kidId") ?: return@composable
            val vm: AddEditKidViewModel = viewModel(key = "edit_kid_$kidId", factory = factory)
            AddEditKidScreen(kidId = kidId, viewModel = vm, onNavigateBack = { navController.popBackStack() })
        }
        composable(
            route = Routes.KidDetail,
            arguments = listOf(navArgument("kidId") { type = NavType.LongType }),
        ) { entry ->
            val kidId = entry.arguments?.getLong("kidId") ?: return@composable
            val vm: KidDetailViewModel = viewModel(
                key = "kid_detail_$kidId",
                factory = object : androidx.lifecycle.ViewModelProvider.Factory {
                    @Suppress("UNCHECKED_CAST")
                    override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T =
                        factory.createKidDetailViewModel(kidId) as T
                },
            )
            KidDetailScreen(
                viewModel = vm,
                onNavigateBack = { navController.popBackStack() },
                onEditKid = { navController.navigate(Routes.editKid(kidId)) },
                onAddFee = { navController.navigate(Routes.addFee(kidId)) },
                onEditFee = { feeId -> navController.navigate(Routes.editFee(kidId, feeId)) },
                onDeleteFee = { vm.deleteFee(it) },
            )
        }
        composable(
            route = Routes.AddFee,
            arguments = listOf(navArgument("kidId") { type = NavType.LongType }),
        ) { entry ->
            val kidId = entry.arguments?.getLong("kidId") ?: return@composable
            val vm: AddEditFeeViewModel = viewModel(
                key = "add_fee_$kidId",
                factory = object : androidx.lifecycle.ViewModelProvider.Factory {
                    @Suppress("UNCHECKED_CAST")
                    override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T =
                        factory.createAddEditFeeViewModel(kidId, feeId = null) as T
                },
            )
            AddEditFeeScreen(viewModel = vm, isEdit = false, onNavigateBack = { navController.popBackStack() })
        }
        composable(
            route = Routes.EditFee,
            arguments = listOf(
                navArgument("kidId") { type = NavType.LongType },
                navArgument("feeId") { type = NavType.LongType },
            ),
        ) { entry ->
            val kidId = entry.arguments?.getLong("kidId") ?: return@composable
            val feeId = entry.arguments?.getLong("feeId") ?: return@composable
            val vm: AddEditFeeViewModel = viewModel(
                key = "edit_fee_${kidId}_$feeId",
                factory = object : androidx.lifecycle.ViewModelProvider.Factory {
                    @Suppress("UNCHECKED_CAST")
                    override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T =
                        factory.createAddEditFeeViewModel(kidId, feeId) as T
                },
            )
            AddEditFeeScreen(viewModel = vm, isEdit = true, onNavigateBack = { navController.popBackStack() })
        }
        composable(Routes.DataBackup) {
            val vm: DataBackupViewModel = viewModel(factory = factory)
            DataBackupScreen(viewModel = vm, onNavigateBack = { navController.popBackStack() })
        }
    }
}