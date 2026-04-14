package com.example.inventoryapp.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val username: String,
    val password: String,
    val fullName: String = "",
    val mobileNumber: String = "",
    val email: String = "",
    val department: String = "",
    val userType: String = "USER" // "ADMIN" or "USER"
)