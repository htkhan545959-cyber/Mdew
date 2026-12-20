package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class SsCategory(
    val id: String,
    val labelBn: String,
    val labelEn: String
) {
    PIPES("pipes", "এস এস পাইপ", "SS Pipes"),
    SHEETS("sheets", "শিট ও প্লেট", "Sheets & Plates"),
    RODS("rods", "রড ও বার", "Rods & Bars"),
    SS_GATES("ss_gates", "এস এস গেইট", "SS Gates"),
    RAILINGS("railings", "রেলিং ও গ্রিল", "Railings & Grills"),
    THAI_GLASS("thai_glass", "থাই গ্লাস", "Thai Glass"),
    ALUMINIUM("aluminium", "এলুমিনিয়াম", "Aluminium"),
    HARDWARE("hardware", "এস এস হার্ডওয়্যার", "SS Hardware"),
    FITTINGS("fittings", "ফিটিংস ও জয়েন্ট", "Fittings"),
    ACCESSORIES("accessories", "এক্সেসরিজ ও সিঙ্ক", "Accessories");

    companion object {
        fun fromId(id: String): SsCategory =
            entries.firstOrNull { it.id == id } ?: PIPES
    }
}

enum class SsGrade(
    val code: String,
    val densityGcm3: Double,
    val descriptionBn: String
) {
    SS_201("SS 201", 7.85, "সাশ্রয়ী ও ইনডোর কাজের জন্য"),
    SS_304("SS 304", 7.93, "মরিচা প্রতিরোধী, বেস্ট কোয়ালিটি"),
    SS_316("SS 316", 8.00, "মেরিন ও কেমিক্যাল গ্রেড");

    companion object {
        fun fromCode(code: String): SsGrade =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: SS_304
    }
}

enum class GalleryCategory(val labelBn: String) {
    ALL("সব ছবি"),
    THAI_GLASS("থাই গ্লাস"),
    SS_GATE("এস এস গেইট"),
    HARDWARE("এস এস হার্ডওয়্যার"),
    ALUMINIUM_RAIL("এলুমিনিয়াম ও রেলিং")
}

data class GalleryPhotoItem(
    val id: String,
    val titleBn: String,
    val subtitleBn: String,
    val specBadge: String,
    val priceHintBn: String,
    val category: GalleryCategory,
    val imageKey: String,
    val relatedCategoryId: String
)

enum class CalculatorShape(val labelBn: String) {
    ROUND_PIPE("রাউন্ড পাইপ"),
    SQUARE_PIPE("স্কয়ার পাইপ"),
    SHEET("শিট / প্লেট"),
    SOLID_ROD("সলিড রড")
}

@Entity(tableName = "ss_products")
data class SsProductEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nameBn: String,
    val nameEn: String,
    val categoryId: String,
    val grade: String,
    val sizeSpec: String,
    val thicknessMm: Double,
    val lengthFt: Double,
    val finish: String,
    val unit: String,
    val weightKg: Double,
    val priceBdt: Int,
    val stockStatus: String,
    val usageBn: String,
    val imageKey: String,
    val isPopular: Boolean = false,
    val isFavorite: Boolean = false,
    val isCustom: Boolean = false,
    val calcShape: String = CalculatorShape.ROUND_PIPE.name,
    val calcDimA: Double = 25.4,
    val calcDimB: Double = 0.0
)

@Entity(tableName = "cart_items")
data class CartItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val productId: Int? = null,
    val nameBn: String,
    val grade: String,
    val specLine: String,
    val unit: String,
    val unitWeightKg: Double,
    val unitPriceBdt: Int,
    val quantity: Int = 1,
    val imageKey: String = "pipes",
    val addedAt: Long = System.currentTimeMillis()
)
