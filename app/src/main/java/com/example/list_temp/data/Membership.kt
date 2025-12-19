package com.example.list_temp.data

import java.util.Date
import java.util.UUID

data class Membership(
    val id : UUID = UUID.randomUUID(),
    var name : String = "",
    var dateStart: Date = Date(2020-10-10),
    var dateEnd: Date = Date(2020-10-10),

    var clientID: UUID ?= null
)
