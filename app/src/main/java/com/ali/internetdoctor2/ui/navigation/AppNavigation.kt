composable(
    "advanced",
    enterTransition = { slideInHorizontally { it } },
    exitTransition = { slideOutHorizontally { -it } }
) {
    AdvancedScreen(viewModel = viewModel, navController = navController)
}
