package com.example.androidmusic.models

import android.net.Uri

data class Track(
    val id: Int,
    val title: String,
    val artist: String,
    val audioRes: Int,
    val coverResId: Int,
)
