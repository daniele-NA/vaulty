package com.crescenzi.client

import android.content.ComponentName
import android.content.Intent
import android.content.ServiceConnection
import android.os.Bundle
import android.os.IBinder
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.crescenzi.system.User
import com.crescenzi.system.Vaulty


class MainActivity : ComponentActivity() {

    private var aidl: Vaulty? = null

    private val recipientPackage = "com.crescenzi.server"

    private val serviceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, bnd: IBinder?) {
            aidl = Vaulty.Stub.asInterface(bnd)
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            aidl = null
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                VaultyScreen(aidl)
            }
        }

        val intent = Intent("$recipientPackage.MyService")
        intent.setPackage(recipientPackage)
        bindService(intent, serviceConnection, BIND_AUTO_CREATE)
    }

    override fun onDestroy() {
        unbindService(serviceConnection)
        super.onDestroy()
    }
}

@Composable
fun VaultyScreen(aidl: Vaulty?) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var authenticated by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf(false) }

    var amount by remember { mutableStateOf("") }
    var result by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        if (!authenticated) {
            Text("Login", style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(16.dp))

            OutlinedTextField(
                value = username,
                onValueChange = { username = it },
                label = { Text("Username") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Password") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(16.dp))

            Button(onClick = {
                val user = User().apply {
                    name = username
                    this.password = password
                }
                val ok = aidl?.authenticate(user) ?: false
                if (ok) {
                    authenticated = true
                    authError = false
                } else {
                    authError = true
                }
            }) {
                Text("Accedi")
            }

            if (authError) {
                Spacer(Modifier.height(8.dp))
                Text("Credenziali errate", color = MaterialTheme.colorScheme.error)
            }
        } else {
            Text("Convertitore valuta", style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(16.dp))

            OutlinedTextField(
                value = amount,
                onValueChange = { amount = it },
                label = { Text("Importo") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(16.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Button(
                    onClick = {
                        val n = amount.toFloatOrNull() ?: return@Button
                        val converted = aidl?.convertEuroToDollar(n) ?: return@Button
                        result = "%.2f EUR = %.2f USD".format(n, converted)
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("EUR -> USD")
                }

                Button(
                    onClick = {
                        val n = amount.toFloatOrNull() ?: return@Button
                        val converted = aidl?.convertDollarToEuro(n) ?: return@Button
                        result = "%.2f USD = %.2f EUR".format(n, converted)
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("USD -> EUR")
                }
            }

            if (result.isNotEmpty()) {
                Spacer(Modifier.height(16.dp))
                Text(result, style = MaterialTheme.typography.bodyLarge)
            }
        }
    }
}
