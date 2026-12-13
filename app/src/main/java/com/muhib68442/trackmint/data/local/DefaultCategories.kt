package com.muhib68442.trackmint.data.local

import com.muhib68442.trackmint.data.local.entity.CategoryEntity

/** Categories seeded on first launch and restored after clearing all data. */
internal object DefaultCategories {

    val all: List<CategoryEntity> = listOf(
        CategoryEntity(name = "Food", type = 0, colorHex = "#E67E22", iconKey = "restaurant", isDefault = true),
        CategoryEntity(name = "Transport", type = 0, colorHex = "#3498DB", iconKey = "directions_car", isDefault = true),
        CategoryEntity(name = "Shopping", type = 0, colorHex = "#9B59B6", iconKey = "shopping_bag", isDefault = true),
        CategoryEntity(name = "Bills", type = 0, colorHex = "#E74C3C", iconKey = "receipt", isDefault = true),
        CategoryEntity(name = "Health", type = 0, colorHex = "#1ABC9C", iconKey = "health_and_safety", isDefault = true),
        CategoryEntity(name = "Entertainment", type = 0, colorHex = "#F1C40F", iconKey = "movie", isDefault = true),
        CategoryEntity(name = "Other", type = 0, colorHex = "#7F8C8D", iconKey = "category", isDefault = true),
        CategoryEntity(name = "Income", type = 1, colorHex = "#2ECC71", iconKey = "payments", isDefault = true),
    ).mapIndexed { index, category -> category.copy(sortOrder = index) }
}
