package com.example.list_temp.data

import java.util.UUID

data class Membership(
    val id : UUID = UUID.randomUUID(),
    var name : String = "",
    var clientID: UUID ?= null
)
