package com.example.kotlinml.helper

import java.io.File
import java.io.Serializable

data class CapturedImageData(
    val cacheImagePath: String,
    val cacheImageFile: File,
    val storageImagePath: String,
    val storageImageFile: File,
    val config: Config,
) : Serializable {

    data class Config(
        val quality: Int,
        val maxSizeInKb: Double,
        val resize: Size,
    ) : Serializable {

        data class Size(
            val width: Int,
            val height: Int,
        ) : Serializable
    }
}