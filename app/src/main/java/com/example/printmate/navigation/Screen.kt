package com.example.printmate.navigation

sealed class Screen(val route: String) {
    data object Login : Screen("login")
    data object Register : Screen("register")
    data object Home : Screen("home")
    data object Categories : Screen("categories")
    data object CategoryForm : Screen("category_form?id={id}") {
        fun createRoute(id: Int? = null): String =
            if (id != null && id > 0) "category_form?id=$id" else "category_form"
    }
    data object RawMaterials : Screen("raw_materials")
    data object RawMaterialForm : Screen("raw_material_form?id={id}") {
        fun createRoute(id: Int? = null): String =
            if (id != null && id > 0) "raw_material_form?id=$id" else "raw_material_form"
    }
    data object Products : Screen("products")
    data object ProductForm : Screen("product_form?id={id}") {
        fun createRoute(id: Int? = null): String =
            if (id != null && id > 0) "product_form?id=$id" else "product_form"
    }
    data object Customers : Screen("customers")
    data object CustomerForm : Screen("customer_form?id={id}") {
        fun createRoute(id: Int? = null): String =
            if (id != null && id > 0) "customer_form?id=$id" else "customer_form"
    }
    data object Orders : Screen("orders")
    data object OrderForm : Screen("order_form")
    data object OrderDetail : Screen("order_detail/{id}") {
        fun createRoute(id: Int): String = "order_detail/$id"
    }
}
