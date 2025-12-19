package com.example.list_temp.data

import java.util.UUID

data class Client(
    val id : UUID = UUID.randomUUID(),
    var name : String = ""
)
