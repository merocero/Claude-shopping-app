package com.example.shoppingassistant.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.collectAsState
import kotlinx.coroutines.flow.StateFlow

/**
 * Manjši alias za branje [StateFlow] v Compose, brez dodatne odvisnosti
 * od `lifecycle-runtime-compose`. Razložen ime je oddvojen, da je v
 * screenih jasno, kaj se dogaja.
 */
@Composable
fun <T> StateFlow<T>.collectAsStateLifecycle(initial: T): State<T> = collectAsState(initial = initial)

@Composable
fun <T> StateFlow<T>.collectAsStateLifecycle(): State<T> = collectAsState()
