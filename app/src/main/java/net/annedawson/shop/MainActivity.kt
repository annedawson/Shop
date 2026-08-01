package net.annedawson.shop

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import net.annedawson.shop.ui.screens.ShoppingListScreen
import net.annedawson.shop.ui.theme.ShopTheme
import net.annedawson.shop.ui.viewmodels.ShoppingViewModel
import net.annedawson.shop.ui.viewmodels.ShoppingViewModelFactory

class MainActivity : ComponentActivity() {
    private val viewModel: ShoppingViewModel by viewModels {
        ShoppingViewModelFactory((application as ShopApplication).repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ShopTheme {
                ShoppingListScreen(viewModel = viewModel)
            }
        }
    }
}
