package com.example.lab1app

import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.text.KeyboardOptions
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import java.io.BufferedReader
import java.io.InputStreamReader
import kotlin.math.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                AppNavigation()
            }
        }
    }
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "menu") {
        composable("menu") { MainMenu(navController) }
        composable("lab1") { MathCalculatorScreen(navController) }
        }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainMenu(navController: NavHostController) {
    Scaffold(
        topBar = { TopAppBar(title = { Text("Лабораторні роботи") }) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Button(
                onClick = { navController.navigate("lab1") },
                modifier = Modifier.fillMaxWidth().height(60.dp)
            ) {
                Text("Задача 1: Математичний калькулятор")
            }

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedButton(
                onClick = { /* Дія для наступної лаби */ },
                modifier = Modifier.fillMaxWidth().height(60.dp),
                enabled = false // Поки не реалізовано
            ) {
                Text("Задача 2: (В розробці)")
            }
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MathCalculatorScreen(navController: NavHostController) {
    val context = LocalContext.current


    var a by remember { mutableStateOf("") }
    var b by remember { mutableStateOf("") }
    var c by remember { mutableStateOf("") }
    var x by remember { mutableStateOf("") }
    var r by remember { mutableStateOf("") }
    var n by remember { mutableStateOf("") }
    var p by remember { mutableStateOf("") }

    var resY1 by remember { mutableStateOf("Y1 = ...") }
    var resY by remember { mutableStateOf("y = ...") }
    var resF by remember { mutableStateOf("f = ...") }

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            try {
                val inputStream = context.contentResolver.openInputStream(it)
                val reader = BufferedReader(InputStreamReader(inputStream))
                val content = reader.use { r -> r.readText() }
                val values = content.split(Regex("[,\\s]+")).map { v -> v.trim() }

                if (values.size >= 7) {
                    a = values[0]; b = values[1]; c = values[2]
                    x = values[3]; r = values[4]; n = values[5]; p = values[6]
                    Toast.makeText(context, "Дані зчитано!", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Помилка файлу", Toast.LENGTH_SHORT).show()
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Калькулятор") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Назад")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = { filePickerLauncher.launch("text/plain") },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
            ) {
                Text("Зчитати дані з файлу")
            }

            val inputs = listOf("a" to a, "b" to b, "c" to c, "x" to x, "r" to r, "n" to n, "p" to p)
            val setters = listOf(
                { v: String -> a = v }, { v: String -> b = v }, { v: String -> c = v },
                { v: String -> x = v }, { v: String -> r = v }, { v: String -> n = v }, { v: String -> p = v }
            )

            inputs.forEachIndexed { index, pair ->
                OutlinedTextField(
                    value = pair.second,
                    onValueChange = setters[index],
                    label = { Text("Параметр ${pair.first}") },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
            }

            Button(
                onClick = {
                    try {
                        val vA = a.toDouble(); val vB = b.toDouble(); val vC = c.toDouble()
                        val vX = x.toDouble(); val vR = r.toDouble()
                        val vN = n.toInt(); val vP = p.toInt()

                        resY1 = "Y1 = %.4f".format(sin(vA/vB) + sin(vA/vB).pow(2) + cos(vX.pow(2)) + cos(sqrt(vX)))
                        resY = if (vR > 0) "y = %.4f".format((PI*vR.pow(2))/(2*PI*vR+21*vR))
                        else if (vR < 0) "y = %.4f".format((vC.pow(2)+vB.pow(2))/(PI*vR.pow(2)))
                        else "r=0!"

                        val div = (vA + vB) * vN * vP
                        resF = if (div != 0.0) "f = %.4f".format((vA.pow(vN) + vB * vP) / div) else "Ділення на 0"
                    } catch (e: Exception) {
                        Toast.makeText(context, "Помилка вводу", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Розрахувати")
            }

            Card(modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(resY1); Text(resY); Text(resF)
                }
            }
        }
    }
}