package com.musictu.app

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenu
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.musictu.ffmode.Environment
import com.musictu.ffmode.FFLowLatencyInjector
import com.musictu.ffmode.FFProSensitivityManager
import com.musictu.ffmode.FFWeaponBasedProfile
import com.musictu.ffmode.IdcSensitivityStrategy
import com.musictu.ffmode.MovementSink
import com.musictu.ffmode.PointerSensitivityStrategy

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val injector = FFLowLatencyInjector(movementSink = MovementSink { })
        val manager = FFProSensitivityManager(
            environment = object : Environment {
                override fun hasRootAccess(): Boolean = false
                override fun isAndroidOOrAbove(): Boolean = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
            },
            idcStrategy = IdcSensitivityStrategy { true },
            pointerStrategy = PointerSensitivityStrategy { true },
        )
        val weapons = FFWeaponBasedProfile()

        setContent {
            MaterialTheme {
                FFModeDemoScreen(manager, injector, weapons)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FFModeDemoScreen(
    manager: FFProSensitivityManager,
    injector: FFLowLatencyInjector,
    weapons: FFWeaponBasedProfile,
) {
    var xValue by remember { mutableStateOf(1.0f) }
    var yValue by remember { mutableStateOf(1.0f) }
    var applyMessage by remember { mutableStateOf("Ajusta y aplica sensibilidad") }

    val weaponList = remember { weapons.listWeapons().sorted() }
    var expanded by remember { mutableStateOf(false) }
    var selectedWeapon by remember { mutableStateOf(weaponList.firstOrNull() ?: "") }

    var lastFlush by remember { mutableStateOf("Sin flush todavía") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Modo Free Fire - Demo", style = MaterialTheme.typography.headlineSmall)

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Sensibilidad X: %.2f".format(xValue))
                Slider(
                    value = xValue,
                    onValueChange = { xValue = it },
                    valueRange = FFProSensitivityManager.MIN_SENSITIVITY..FFProSensitivityManager.MAX_SENSITIVITY,
                )
                Text("Sensibilidad Y: %.2f".format(yValue))
                Slider(
                    value = yValue,
                    onValueChange = { yValue = it },
                    valueRange = FFProSensitivityManager.MIN_SENSITIVITY..FFProSensitivityManager.MAX_SENSITIVITY,
                )

                Button(onClick = {
                    val result = manager.applySensitivity(xValue, yValue)
                    applyMessage = "Resultado: $result"
                }) {
                    Text("Aplicar sensibilidad")
                }
                Text(applyMessage)
            }
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Perfiles por arma")

                ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
                    OutlinedTextField(
                        value = selectedWeapon,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Arma") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth(),
                    )

                    ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        weaponList.forEach { weapon ->
                            DropdownMenuItem(
                                text = { Text(weapon) },
                                onClick = {
                                    selectedWeapon = weapon
                                    expanded = false
                                },
                            )
                        }
                    }
                }

                Button(onClick = {
                    val result = weapons.applyWeaponProfile(selectedWeapon, manager)
                    applyMessage = "Perfil $selectedWeapon => $result"
                }) {
                    Text("Aplicar perfil")
                }
            }
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Inyector 40ms (simulación)")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Button(onClick = { injector.onMouseMoved(4, 2) }) { Text("+ Movimiento A") }
                    Button(onClick = { injector.onMouseMoved(-1, 3) }) { Text("+ Movimiento B") }
                }
                Button(onClick = {
                    val delta = injector.flushTick()
                    lastFlush = delta?.let { "Flush: x=${it.x}, y=${it.y}" } ?: "Sin movimientos pendientes"
                }) {
                    Text("Simular flush")
                }
                Text(lastFlush)
            }
        }
    }
}
