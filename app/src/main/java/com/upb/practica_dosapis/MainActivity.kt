package com.upb.practica_dosapis

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.upb.practica_dosapis.ui.AnimalesScreen
import com.upb.practica_dosapis.ui.theme.PracticaDosApisTheme
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.upb.practica_dosapis.ui.FavoritosScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PracticaDosApisTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    // false = lista de animales; true = mis favoritos
                    var verFavoritos by rememberSaveable { mutableStateOf(false) }

                    if (verFavoritos) {
                        BackHandler { verFavoritos = false }           // botón "atrás"
                        FavoritosScreen(
                            onVolver = { verFavoritos = false },
                            modifier = Modifier.padding(innerPadding)
                        )
                    } else {
                        AnimalesScreen(
                            onVerFavoritos = { verFavoritos = true },
                            modifier = Modifier.padding(innerPadding)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    PracticaDosApisTheme {
        Greeting("Android")
    }
}