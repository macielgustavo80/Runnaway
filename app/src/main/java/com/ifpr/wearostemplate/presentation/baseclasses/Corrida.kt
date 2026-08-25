package com.ifpr.wearostemplate.presentation.baseclasses

data class Corrida(
    val distancia: Double = 0.0,
    val tempo: Long = 0L,
    val ritmo: String = "",
    val data: String = "",
    val passos: Int = 0,
    val criadoEm: Long = 0L
)
