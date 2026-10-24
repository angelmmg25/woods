package com.example.woods.ui.navigation

import android.net.Uri

object Routes {
    const val HOME = "home"
    const val CONSTRUCTION = "construction"
    const val PERSONAL = "personal"
    const val FURNITURE = "furniture"
    const val CATALOG = "catalog?category={category}&section={section}"
    const val OPTIONS = "materials/{projectId}"
    const val DETAIL = "solution/{solutionId}"
    fun catalog(category: String = "", section: String = "construction") =
        "catalog?category=${Uri.encode(category)}&section=${Uri.encode(section)}"
    fun options(id: String) = "materials/${Uri.encode(id)}"
    fun detail(id: String) = "solution/${Uri.encode(id)}"
}
