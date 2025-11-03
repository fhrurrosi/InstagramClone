package com.fhrurrosi.posttest5.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "posts")
data class Post(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val username: String,
    val imageUri: String,
    val caption: String,
    val timestamp: Long = System.currentTimeMillis()
)