package com.mogeni.tania.data.model

import android.net.Uri

data class Video(
    val id: Long,
    val title: String,
    val duration: Long,
    val contentUri: Uri,
    val thumbnailUri: Uri?
)
