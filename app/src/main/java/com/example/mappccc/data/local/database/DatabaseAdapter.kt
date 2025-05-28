package com.example.mappccc.data.local.database

import com.squareup.sqldelight.ColumnAdapter

private const val listOfStringsSeparator = ", "
val listOfStringsAdapter = object : ColumnAdapter<List<String>, String> {
    override fun decode(databaseValue: String): List<String> = if (databaseValue.isEmpty()) {
        listOf()
    } else {
        databaseValue.split(listOfStringsSeparator)
    }

    override fun encode(value: List<String>): String =
        value.joinToString(separator = listOfStringsSeparator)

}