package br.com.fiap.martinhilst.pontogs

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.com.fiap.martinhilst.pontogs.service.MercadoBitcoinServiceFactory
import br.com.fiap.martinhilst.pontogs.ui.theme.KotlinandroidcryptomonitorTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            KotlinandroidcryptomonitorTheme {
                // A surface container using the 'background' color from the theme
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    CryptoMonitorApp()
                }
            }
        }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun CryptoMonitorApp() {
        var lastValue by remember { mutableStateOf("R$ 0,00") }
        var date by remember { mutableStateOf("dd/mm/yyyy hh:mm:ss") }

        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(stringResource(id = R.string.app_title)) },
                )
            }
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = stringResource(id = R.string.label_rate),
                    fontSize = 20.sp
                )
                Text(
                    text = lastValue,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(text = date)
                Button(
                    onClick = {
                        makeRestCall { newLastValue, newDate ->
                            lastValue = newLastValue
                            date = newDate
                        }
                    },
                    modifier = Modifier.padding(top = 16.dp)
                ) {
                    Text(text = stringResource(id = R.string.label_refresh), color = Color.White)
                }
            }
        }
    }

    private fun makeRestCall(updateUI: (String, String) -> Unit) {
        CoroutineScope(Dispatchers.Main).launch {
            try {
                val service = MercadoBitcoinServiceFactory().create()
                val response = service.getTicker()

                if (response.isSuccessful) {
                    val tickerResponse = response.body()

                    val newLastValue = tickerResponse?.ticker?.last?.toDoubleOrNull()?.let {
                        val numberFormat = NumberFormat.getCurrencyInstance(Locale("pt", "BR"))
                        numberFormat.format(it)
                    } ?: "R$ 0,00"

                    val newDate = tickerResponse?.ticker?.date?.let {
                        val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault())
                        sdf.format(Date(it * 1000L))
                    } ?: "dd/mm/yyyy hh:mm:ss"

                    updateUI(newLastValue, newDate)

                } else {
                    // Trate o erro de resposta não bem-sucedida
                    val errorMessage = when (response.code()) {
                        400 -> "Bad Request"
                        401 -> "Unauthorized"
                        403 -> "Forbidden"
                        404 -> "Not Found"
                        else -> "Unknown error"
                    }
                    Toast.makeText(this@MainActivity, errorMessage, Toast.LENGTH_LONG).show()
                }

            } catch (e: Exception) {
                // Trate o erro de falha na chamada
                Toast.makeText(this@MainActivity, "Falha na chamada: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }


    @Preview(showBackground = true)
    @Composable
    fun DefaultPreview() {
        KotlinandroidcryptomonitorTheme {
            CryptoMonitorApp()
        }
    }
}