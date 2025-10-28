package com.example.myapplication.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NamedNavArgument
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.myapplication.breeds.breedlist.BreedListScreen
import com.example.myapplication.breeds.breeddetails.BreedDetailsScreen
import com.example.myapplication.breeds.breeddetails.BreedDetailsViewModel
import com.example.myapplication.breeds.breedlist.BreedListViewModel

const val BREED_ID_ARG = "breedId"

private fun NavController.navigateToDetails(breedId: String) {
    this.navigate("details/$breedId")
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "list"
    ) {
        breedList(
            route = "list",
            navController = navController
        )

        breedDetails(
            route = "details/{$BREED_ID_ARG}",
            arguments = listOf(
                navArgument(BREED_ID_ARG) {
                    type = NavType.StringType
                    nullable = false
                }
            ),
            navController = navController
        )
    }
}

private fun NavGraphBuilder.breedList(
    route: String,
    navController: NavController
) = composable(route = route) {
    val viewModel = hiltViewModel<BreedListViewModel>()
    BreedListScreen(
        viewModel = viewModel,
        onBreedClick = { breedId ->
            navController.navigateToDetails(breedId)
        }
    )
}

private fun NavGraphBuilder.breedDetails(
    route: String,
    arguments: List<NamedNavArgument>,
    navController: NavController
) = composable(route = route, arguments = arguments) { backStackEntry ->
    val viewModel = hiltViewModel<BreedDetailsViewModel>()
    BreedDetailsScreen(
        navController = navController,
        viewModel = viewModel
    )
}
