package com.example.zoomagazin

data class Client(
    val id: Long = 0,
    val firstName: String,
    val lastName: String,
    val patronymic: String?,
    val phoneNumber: String,
    val address: String?
)