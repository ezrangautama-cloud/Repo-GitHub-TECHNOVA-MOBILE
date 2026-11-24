package com.technova.mobile

import java.io.Serializable

data class Product(
    val id: String,
    val title: String,
    val categoryBadge: String,
    val description: String,
    val price: String,
    val imageRes: Int,
    val detailedCategory: String = "Electronics & Hardware",
    val syllabusTag: String = "HARDWARE LAB SYLLABUS #01",
    val edition: String = "Edisi Praktikum 2026",
    val feature1Title: String = "E-Book & Modul Praktikum PDF",
    val feature1Desc: String = "120+ halaman ringkas, terstruktur, siap cetak",
    val feature2Title: String = "Skematik Rangkaian & File Simulasi",
    val feature2Desc: String = "Kompatibel untuk Proteus dan Tinkercad Circuit",
    val feature3Title: String = "Lembar Kerja & Latihan Kasus Riil",
    val feature3Desc: String = "Problem solving langsung pada skenario teknik industri"
) : Serializable
