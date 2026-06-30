package com.demo.huynhtanphat_k234111414_m01

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.util.Log

/**
 * DatabaseHelper - SQLiteOpenHelper for the Mobile Commerce app.
 *
 * Database: mobile_commerce.db
 *
 * Every primary key uses INTEGER PRIMARY KEY AUTOINCREMENT.
 * Users is shared by CUSTOMER and ADMIN roles.
 */
class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DB_NAME, null, DB_VERSION) {

    companion object {
        const val DB_NAME = "mobile_commerce.db"
        const val DB_VERSION = 1

        // --- Users ---
        const val TABLE_USERS = "Users"
        const val COL_USER_ID = "UserID"
        const val COL_FULL_NAME = "FullName"
        const val COL_EMAIL = "Email"
        const val COL_PASSWORD = "Password"
        const val COL_ROLE = "Role"
        const val COL_FAILED_ATTEMPTS = "FailedAttempts"
        const val COL_IS_LOCKED = "IsLocked"
        const val COL_TIER = "Tier"
        const val COL_CREATED_AT = "CreatedAt"

        // --- Category ---
        const val TABLE_CATEGORY = "Category"
        const val COL_CATEGORY_ID = "CategoryID"
        const val COL_CATEGORY_NAME = "CategoryName"
        const val COL_CATEGORY_DESC = "Description"

        // --- Product ---
        const val TABLE_PRODUCT = "Product"
        const val COL_PRODUCT_ID = "ProductID"
        const val COL_PRODUCT_NAME = "ProductName"
        const val COL_PRODUCT_DESC = "Description"
        const val COL_UNIT_PRICE = "UnitPrice"
        const val COL_IMAGE_LINK = "ImageLink"
        const val COL_STOCK_QUANTITY = "StockQuantity"
        const val COL_AVG_RATING = "AverageRating"

        // --- Cart ---
        const val TABLE_CART = "Cart"
        const val COL_CART_ID = "CartID"
        const val COL_QUANTITY = "Quantity"
        const val COL_ADDED_AT = "AddedAt"

        // --- Orders ---
        const val TABLE_ORDERS = "Orders"
        const val COL_ORDER_ID = "OrderID"
        const val COL_ORDER_DATE = "OrderDate"
        const val COL_STATUS = "Status"
        const val COL_TOTAL_AMOUNT = "TotalAmount"

        // --- OrderDetail ---
        const val TABLE_ORDER_DETAIL = "OrderDetail"
        const val COL_ORDER_DETAIL_ID = "OrderDetailID"
        const val COL_LINE_TOTAL = "LineTotal"

        // --- ProductRating ---
        const val TABLE_PRODUCT_RATING = "ProductRating"
        const val COL_RATING_ID = "RatingID"
        const val COL_RATING = "Rating"
        const val COL_COMMENT = "Comment"
        const val COL_CREATED = "CreatedAt"

        private const val TAG = "DatabaseHelper"
    }

    override fun onCreate(db: SQLiteDatabase) {
        createTables(db)
        seedData(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // For exam: drop and recreate on version bump.
        db.execSQL("DROP TABLE IF EXISTS $TABLE_PRODUCT_RATING")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_ORDER_DETAIL")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_ORDERS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_CART")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_PRODUCT")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_CATEGORY")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_USERS")
        onCreate(db)
    }

    // ============================================================
    // QUESTION 1 - CREATE TABLES
    // ============================================================
    fun createTables(db: SQLiteDatabase) {
        val createUsers = """
            CREATE TABLE $TABLE_USERS (
                $COL_USER_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_FULL_NAME TEXT NOT NULL,
                $COL_EMAIL TEXT NOT NULL UNIQUE,
                $COL_PASSWORD TEXT NOT NULL,
                $COL_ROLE TEXT NOT NULL CHECK($COL_ROLE IN ('CUSTOMER','ADMIN')),
                $COL_FAILED_ATTEMPTS INTEGER NOT NULL DEFAULT 0,
                $COL_IS_LOCKED INTEGER NOT NULL DEFAULT 0,
                $COL_TIER TEXT NOT NULL DEFAULT 'Bronze',
                $COL_CREATED_AT TEXT DEFAULT CURRENT_TIMESTAMP
            )
        """.trimIndent()

        val createCategory = """
            CREATE TABLE $TABLE_CATEGORY (
                $COL_CATEGORY_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_CATEGORY_NAME TEXT NOT NULL,
                $COL_CATEGORY_DESC TEXT
            )
        """.trimIndent()

        val createProduct = """
            CREATE TABLE $TABLE_PRODUCT (
                $COL_PRODUCT_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_CATEGORY_ID INTEGER NOT NULL,
                $COL_PRODUCT_NAME TEXT NOT NULL,
                $COL_PRODUCT_DESC TEXT,
                $COL_UNIT_PRICE REAL NOT NULL,
                $COL_IMAGE_LINK TEXT,
                $COL_STOCK_QUANTITY INTEGER NOT NULL DEFAULT 0,
                $COL_AVG_RATING REAL NOT NULL DEFAULT 0,
                FOREIGN KEY($COL_CATEGORY_ID) REFERENCES $TABLE_CATEGORY($COL_CATEGORY_ID)
            )
        """.trimIndent()

        val createCart = """
            CREATE TABLE $TABLE_CART (
                $COL_CART_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_USER_ID INTEGER NOT NULL,
                $COL_PRODUCT_ID INTEGER NOT NULL,
                $COL_QUANTITY INTEGER NOT NULL DEFAULT 1,
                $COL_ADDED_AT TEXT DEFAULT CURRENT_TIMESTAMP,
                UNIQUE($COL_USER_ID, $COL_PRODUCT_ID),
                FOREIGN KEY($COL_USER_ID) REFERENCES $TABLE_USERS($COL_USER_ID),
                FOREIGN KEY($COL_PRODUCT_ID) REFERENCES $TABLE_PRODUCT($COL_PRODUCT_ID)
            )
        """.trimIndent()

        val createOrders = """
            CREATE TABLE $TABLE_ORDERS (
                $COL_ORDER_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_USER_ID INTEGER NOT NULL,
                $COL_ORDER_DATE TEXT DEFAULT CURRENT_TIMESTAMP,
                $COL_STATUS TEXT NOT NULL CHECK($COL_STATUS IN ('PENDING','DELIVERING','COMPLETED','CANCELLED')),
                $COL_TOTAL_AMOUNT REAL NOT NULL DEFAULT 0,
                FOREIGN KEY($COL_USER_ID) REFERENCES $TABLE_USERS($COL_USER_ID)
            )
        """.trimIndent()

        val createOrderDetail = """
            CREATE TABLE $TABLE_ORDER_DETAIL (
                $COL_ORDER_DETAIL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_ORDER_ID INTEGER NOT NULL,
                $COL_PRODUCT_ID INTEGER NOT NULL,
                $COL_QUANTITY INTEGER NOT NULL,
                $COL_UNIT_PRICE REAL NOT NULL,
                $COL_LINE_TOTAL REAL NOT NULL,
                FOREIGN KEY($COL_ORDER_ID) REFERENCES $TABLE_ORDERS($COL_ORDER_ID),
                FOREIGN KEY($COL_PRODUCT_ID) REFERENCES $TABLE_PRODUCT($COL_PRODUCT_ID)
            )
        """.trimIndent()

        val createRating = """
            CREATE TABLE $TABLE_PRODUCT_RATING (
                $COL_RATING_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_USER_ID INTEGER NOT NULL,
                $COL_PRODUCT_ID INTEGER NOT NULL,
                $COL_RATING INTEGER NOT NULL CHECK($COL_RATING BETWEEN 1 AND 5),
                $COL_COMMENT TEXT,
                $COL_CREATED TEXT DEFAULT CURRENT_TIMESTAMP,
                FOREIGN KEY($COL_USER_ID) REFERENCES $TABLE_USERS($COL_USER_ID),
                FOREIGN KEY($COL_PRODUCT_ID) REFERENCES $TABLE_PRODUCT($COL_PRODUCT_ID)
            )
        """.trimIndent()

        db.execSQL(createUsers)
        db.execSQL(createCategory)
        db.execSQL(createProduct)
        db.execSQL(createCart)
        db.execSQL(createOrders)
        db.execSQL(createOrderDetail)
        db.execSQL(createRating)

        Log.i(TAG, "All tables created.")
    }

    // ============================================================
    // QUESTION 1 - SEED DATA
    // ============================================================
    fun seedData(db: SQLiteDatabase) {
        // Users
        insertUser(db, "Admin User", "admin@gmail.com", "123456", "ADMIN")
        insertUser(db, "Customer One", "customer1@gmail.com", "123456", "CUSTOMER")
        insertUser(db, "Customer Two", "customer2@gmail.com", "123456", "CUSTOMER")
        insertUser(db, "Customer Three", "customer3@gmail.com", "123456", "CUSTOMER")

        // Categories
        insertCategory(db, "Electronics", "Phones, laptops, gadgets")
        insertCategory(db, "Fashion", "Clothing and accessories")
        insertCategory(db, "Home", "Home and kitchen items")
        insertCategory(db, "Books", "Books and magazines")
        insertCategory(db, "Sports", "Sports equipment and outdoor")

        // Products (12+)
        insertProduct(db, 1, "iPhone 15", "Apple smartphone", 999.0, 50)
        insertProduct(db, 1, "Samsung Galaxy S24", "Android smartphone", 850.0, 60)
        insertProduct(db, 1, "MacBook Air M2", "Apple laptop", 1299.0, 20)
        insertProduct(db, 1, "Wireless Headphones", "Bluetooth headphones", 79.0, 100)

        insertProduct(db, 2, "Men T-Shirt", "Cotton t-shirt", 19.0, 200)
        insertProduct(db, 2, "Women Dress", "Summer dress", 35.0, 150)
        insertProduct(db, 2, "Running Shoes", "Sport sneakers", 65.0, 120)

        insertProduct(db, 3, "Coffee Maker", "Automatic coffee maker", 89.0, 40)
        insertProduct(db, 3, "Blender", "Kitchen blender", 49.0, 70)

        insertProduct(db, 4, "Kotlin Programming", "Learn Kotlin", 29.0, 80)
        insertProduct(db, 4, "Android Development", "Android guide", 35.0, 60)

        insertProduct(db, 5, "Yoga Mat", "Premium yoga mat", 25.0, 90)
        insertProduct(db, 5, "Dumbbells Set", "Adjustable dumbbells", 120.0, 30)

        // Sample completed orders for reporting (5+ completed, 2+ delivering)
        // We'll create orders for customer1 (id=2) and customer2 (id=3)
        seedCompletedOrders(db)

        // Ratings/comments (5+)
        seedRatings(db)

        Log.i(TAG, "Seed data inserted.")
    }

    private fun insertUser(db: SQLiteDatabase, name: String, email: String, pwd: String, role: String) {
        val cv = ContentValues().apply {
            put(COL_FULL_NAME, name)
            put(COL_EMAIL, email)
            put(COL_PASSWORD, pwd)
            put(COL_ROLE, role)
            put(COL_FAILED_ATTEMPTS, 0)
            put(COL_IS_LOCKED, 0)
            put(COL_TIER, "Bronze")
        }
        db.insert(TABLE_USERS, null, cv)
    }

    private fun insertCategory(db: SQLiteDatabase, name: String, desc: String) {
        val cv = ContentValues().apply {
            put(COL_CATEGORY_NAME, name)
            put(COL_CATEGORY_DESC, desc)
        }
        db.insert(TABLE_CATEGORY, null, cv)
    }

    private fun insertProduct(db: SQLiteDatabase, catId: Int, name: String, desc: String, price: Double, stock: Int) {
        val cv = ContentValues().apply {
            put(COL_CATEGORY_ID, catId)
            put(COL_PRODUCT_NAME, name)
            put(COL_PRODUCT_DESC, desc)
            put(COL_UNIT_PRICE, price)
            put(COL_STOCK_QUANTITY, stock)
            put(COL_AVG_RATING, 0.0)
        }
        db.insert(TABLE_PRODUCT, null, cv)
    }

    private fun seedCompletedOrders(db: SQLiteDatabase) {
        // Customer1 (id=2): orders with mixed products
        createOrder(db, userId = 2, status = "COMPLETED", items = listOf(
            "iPhone 15" to 1,
            "Wireless Headphones" to 2
        ))
        createOrder(db, userId = 2, status = "COMPLETED", items = listOf(
            "MacBook Air M2" to 1,
            "Coffee Maker" to 1
        ))
        createOrder(db, userId = 2, status = "COMPLETED", items = listOf(
            "Kotlin Programming" to 3,
            "Android Development" to 2
        ))

        // Customer2 (id=3)
        createOrder(db, userId = 3, status = "COMPLETED", items = listOf(
            "Samsung Galaxy S24" to 1,
            "Running Shoes" to 2
        ))
        createOrder(db, userId = 3, status = "COMPLETED", items = listOf(
            "Women Dress" to 4,
            "Men T-Shirt" to 6
        ))
        // Delivering orders
        createOrder(db, userId = 2, status = "DELIVERING", items = listOf(
            "Yoga Mat" to 2,
            "Dumbbells Set" to 1
        ))
        createOrder(db, userId = 3, status = "DELIVERING", items = listOf(
            "Blender" to 1,
            "Men T-Shirt" to 3
        ))
        // One pending for variety
        createOrder(db, userId = 3, status = "PENDING", items = listOf(
            "iPhone 15" to 1
        ))
    }

    private fun createOrder(db: SQLiteDatabase, userId: Int, status: String, items: List<Pair<String, Int>>) {
        val cv = ContentValues().apply {
            put(COL_USER_ID, userId)
            put(COL_STATUS, status)
            put(COL_TOTAL_AMOUNT, 0.0)
        }
        val orderId = db.insert(TABLE_ORDERS, null, cv)
        var total = 0.0
        for ((name, qty) in items) {
            val price = lookupPrice(db, name) ?: continue
            val productId = lookupProductId(db, name) ?: continue
            val line = price * qty
            total += line
            val cv2 = ContentValues().apply {
                put(COL_ORDER_ID, orderId)
                put(COL_PRODUCT_ID, productId)
                put(COL_QUANTITY, qty)
                put(COL_UNIT_PRICE, price)
                put(COL_LINE_TOTAL, line)
            }
            db.insert(TABLE_ORDER_DETAIL, null, cv2)
        }
        val updateCv = ContentValues().apply { put(COL_TOTAL_AMOUNT, total) }
        db.update(TABLE_ORDERS, updateCv, "$COL_ORDER_ID=?", arrayOf(orderId.toString()))
    }

    private fun lookupPrice(db: SQLiteDatabase, name: String): Double? {
        val c: Cursor = db.rawQuery("SELECT $COL_UNIT_PRICE FROM $TABLE_PRODUCT WHERE $COL_PRODUCT_NAME=?", arrayOf(name))
        var p: Double? = null
        if (c.moveToFirst()) p = c.getDouble(0)
        c.close()
        return p
    }

    private fun lookupProductId(db: SQLiteDatabase, name: String): Int? {
        val c: Cursor = db.rawQuery("SELECT $COL_PRODUCT_ID FROM $TABLE_PRODUCT WHERE $COL_PRODUCT_NAME=?", arrayOf(name))
        var id: Int? = null
        if (c.moveToFirst()) id = c.getInt(0)
        c.close()
        return id
    }

    private fun seedRatings(db: SQLiteDatabase) {
        insertRatingRaw(db, userId = 2, productName = "iPhone 15", rating = 5, comment = "Excellent phone great camera battery life")
        insertRatingRaw(db, userId = 3, productName = "iPhone 15", rating = 4, comment = "Very good phone nice design")
        insertRatingRaw(db, userId = 2, productName = "MacBook Air M2", rating = 5, comment = "Best laptop for programming fast and lightweight")
        insertRatingRaw(db, userId = 3, productName = "Running Shoes", rating = 4, comment = "Comfortable shoes for running and training")
        insertRatingRaw(db, userId = 2, productName = "Kotlin Programming", rating = 5, comment = "Great book for learning programming language")
        insertRatingRaw(db, userId = 3, productName = "Samsung Galaxy S24", rating = 4, comment = "Good android phone with nice display")
        insertRatingRaw(db, userId = 2, productName = "Wireless Headphones", rating = 3, comment = "Decent headphones good for music")
    }

    private fun insertRatingRaw(db: SQLiteDatabase, userId: Int, productName: String, rating: Int, comment: String) {
        val pid = lookupProductId(db, productName) ?: return
        val cv = ContentValues().apply {
            put(COL_USER_ID, userId)
            put(COL_PRODUCT_ID, pid)
            put(COL_RATING, rating)
            put(COL_COMMENT, comment)
        }
        db.insert(TABLE_PRODUCT_RATING, null, cv)
        // Recalculate avg for this product
        recalculateProductAverageRating(db, pid)
    }

    // ============================================================
    // QUESTION 2 - LOGIN
    // ============================================================
    data class LoginResult(
        val success: Boolean,
        val message: String,
        val userId: Int = -1,
        val fullName: String = "",
        val email: String = "",
        val role: String = ""
    )

    fun loginUser(email: String, password: String): LoginResult {
        val db = writableDatabase
        // Query user by email
        val cursor: Cursor = db.rawQuery(
            "SELECT $COL_USER_ID, $COL_FULL_NAME, $COL_EMAIL, $COL_PASSWORD, $COL_ROLE, $COL_FAILED_ATTEMPTS, $COL_IS_LOCKED FROM $TABLE_USERS WHERE $COL_EMAIL=?",
            arrayOf(email)
        )

        if (!cursor.moveToFirst()) {
            cursor.close()
            return LoginResult(false, "Account does not exist.")
        }

        val userId = cursor.getInt(0)
        val fullName = cursor.getString(1)
        val userEmail = cursor.getString(2)
        val dbPassword = cursor.getString(3)
        val role = cursor.getString(4)
        val failedAttempts = cursor.getInt(5)
        val isLocked = cursor.getInt(6)
        cursor.close()

        if (isLocked == 1) {
            return LoginResult(false, "This account is locked due to too many failed attempts.", userId, fullName, userEmail, role)
        }

        if (dbPassword == password) {
            // Reset failed attempts
            val resetCv = ContentValues().apply { put(COL_FAILED_ATTEMPTS, 0) }
            db.update(TABLE_USERS, resetCv, "$COL_USER_ID=?", arrayOf(userId.toString()))
            return LoginResult(true, "Login successful.", userId, fullName, userEmail, role)
        }

        // Wrong password: increment failed attempts, lock if >= 3
        val newFailed = failedAttempts + 1
        val lockIt = if (newFailed >= 3) 1 else 0
        val cv = ContentValues().apply {
            put(COL_FAILED_ATTEMPTS, newFailed)
            put(COL_IS_LOCKED, lockIt)
        }
        db.update(TABLE_USERS, cv, "$COL_USER_ID=?", arrayOf(userId.toString()))

        val remaining = (3 - newFailed).coerceAtLeast(0)
        val msg = if (lockIt == 1) {
            "Account locked due to too many failed attempts."
        } else {
            "Wrong password. Attempts remaining: $remaining"
        }
        return LoginResult(false, msg, userId, fullName, userEmail, role)
    }

    // ============================================================
    // QUESTION 3 - SEARCH PRODUCTS
    // ============================================================
    fun searchProducts(keyword: String, minPrice: Double, maxPrice: Double): Cursor {
        val db = readableDatabase
        val like = "%${keyword.trim()}%"
        // Use query with selectionArgs - LIKE for name + BETWEEN for price
        return db.query(
            TABLE_PRODUCT,
            null,
            "$COL_PRODUCT_NAME LIKE ? AND $COL_UNIT_PRICE >= ? AND $COL_UNIT_PRICE <= ?",
            arrayOf(like, minPrice.toString(), maxPrice.toString()),
            null, null,
            "$COL_PRODUCT_NAME ASC"
        )
    }

    fun getAllProducts(): Cursor {
        val db = readableDatabase
        return db.rawQuery("SELECT * FROM $TABLE_PRODUCT ORDER BY $COL_PRODUCT_NAME ASC", null)
    }

    fun getProductById(productId: Int): Cursor {
        val db = readableDatabase
        return db.rawQuery("SELECT * FROM $TABLE_PRODUCT WHERE $COL_PRODUCT_ID=?", arrayOf(productId.toString()))
    }

    // ============================================================
    // QUESTION 3 - ADD TO CART
    // ============================================================
    fun addToCart(userId: Int, productId: Int, quantity: Int): Boolean {
        val db = writableDatabase
        // Check existing cart row
        val c: Cursor = db.rawQuery(
            "SELECT $COL_CART_ID, $COL_QUANTITY FROM $TABLE_CART WHERE $COL_USER_ID=? AND $COL_PRODUCT_ID=?",
            arrayOf(userId.toString(), productId.toString())
        )
        if (c.moveToFirst()) {
            val currentQty = c.getInt(1)
            val newQty = currentQty + quantity
            val cv = ContentValues().apply { put(COL_QUANTITY, newQty) }
            db.update(TABLE_CART, cv, "$COL_USER_ID=? AND $COL_PRODUCT_ID=?", arrayOf(userId.toString(), productId.toString()))
            c.close()
            return true
        } else {
            c.close()
            val cv = ContentValues().apply {
                put(COL_USER_ID, userId)
                put(COL_PRODUCT_ID, productId)
                put(COL_QUANTITY, quantity)
            }
            db.insert(TABLE_CART, null, cv)
            return true
        }
    }

    fun getCartItems(userId: Int): Cursor {
        val db = readableDatabase
        val sql = """
            SELECT c.$COL_CART_ID, c.$COL_PRODUCT_ID, c.$COL_QUANTITY,
                   p.$COL_PRODUCT_NAME, p.$COL_UNIT_PRICE,
                   (c.$COL_QUANTITY * p.$COL_UNIT_PRICE) AS LineTotal
            FROM $TABLE_CART c
            JOIN $TABLE_PRODUCT p ON c.$COL_PRODUCT_ID = p.$COL_PRODUCT_ID
            WHERE c.$COL_USER_ID = ?
            ORDER BY c.$COL_ADDED_AT DESC
        """.trimIndent()
        return db.rawQuery(sql, arrayOf(userId.toString()))
    }

    fun getCartTotal(userId: Int): Double {
        val c = getCartItems(userId)
        var total = 0.0
        if (c.moveToFirst()) {
            do {
                total += c.getDouble(c.getColumnIndexOrThrow("LineTotal"))
            } while (c.moveToNext())
        }
        c.close()
        return total
    }

    // ============================================================
    // QUESTION 4 - CHECKOUT
    // ============================================================
    /**
     * Performs checkout for a user:
     *  - Creates new order with status PENDING
     *  - Inserts OrderDetail rows
     *  - Calculates TotalAmount and updates Orders
     *  - Clears Cart for user
     *  Returns the new orderId, or -1 on failure.
     */
    fun checkout(userId: Int): Long {
        val db = writableDatabase
        // 1. Read all cart items
        val cartCursor = getCartItems(userId)
        if (!cartCursor.moveToFirst()) {
            cartCursor.close()
            return -1L
        }
        // 2. Insert Orders row
        val orderCv = ContentValues().apply {
            put(COL_USER_ID, userId)
            put(COL_STATUS, "PENDING")
            put(COL_TOTAL_AMOUNT, 0.0)
        }
        val orderId = db.insert(TABLE_ORDERS, null, orderCv)

        // 3. Insert OrderDetail rows + calculate total
        var total = 0.0
        do {
            val productId = cartCursor.getInt(cartCursor.getColumnIndexOrThrow(COL_PRODUCT_ID))
            val qty = cartCursor.getInt(cartCursor.getColumnIndexOrThrow(COL_QUANTITY))
            val unitPrice = cartCursor.getDouble(cartCursor.getColumnIndexOrThrow(COL_UNIT_PRICE))
            val lineTotal = qty * unitPrice
            total += lineTotal

            val detailCv = ContentValues().apply {
                put(COL_ORDER_ID, orderId)
                put(COL_PRODUCT_ID, productId)
                put(COL_QUANTITY, qty)
                put(COL_UNIT_PRICE, unitPrice)
                put(COL_LINE_TOTAL, lineTotal)
            }
            db.insert(TABLE_ORDER_DETAIL, null, detailCv)
        } while (cartCursor.moveToNext())
        cartCursor.close()

        // 4. Update Orders.TotalAmount
        val updateCv = ContentValues().apply { put(COL_TOTAL_AMOUNT, total) }
        db.update(TABLE_ORDERS, updateCv, "$COL_ORDER_ID=?", arrayOf(orderId.toString()))

        // 5. Clear Cart for this user
        db.delete(TABLE_CART, "$COL_USER_ID=?", arrayOf(userId.toString()))

        return orderId
    }

    fun getUserById(userId: Int): Cursor {
        val db = readableDatabase
        return db.rawQuery("SELECT * FROM $TABLE_USERS WHERE $COL_USER_ID=?", arrayOf(userId.toString()))
    }

    // ============================================================
    // QUESTION 5 - INSERT RATING/COMMENT
    // ============================================================
    fun insertRatingAndComment(userId: Int, productId: Int, rating: Int, comment: String): Long {
        val db = writableDatabase
        val cv = ContentValues().apply {
            put(COL_USER_ID, userId)
            put(COL_PRODUCT_ID, productId)
            put(COL_RATING, rating)
            put(COL_COMMENT, comment)
        }
        val id = db.insert(TABLE_PRODUCT_RATING, null, cv)
        recalculateProductAverageRating(db, productId)
        return id
    }

    fun recalculateProductAverageRating(productId: Int) {
        recalculateProductAverageRating(writableDatabase, productId)
    }

    private fun recalculateProductAverageRating(db: SQLiteDatabase, productId: Int) {
        // Average = SELECT AVG(Rating) FROM ProductRating WHERE ProductID = ?
        val sql = "UPDATE $TABLE_PRODUCT SET $COL_AVG_RATING = (" +
                "SELECT AVG($COL_RATING) FROM $TABLE_PRODUCT_RATING WHERE $COL_PRODUCT_ID = ?" +
                ") WHERE $COL_PRODUCT_ID = ?"
        val stmt = db.compileStatement(sql)
        stmt.bindLong(1, productId.toLong())
        stmt.bindLong(2, productId.toLong())
        stmt.executeUpdateDelete()
        stmt.close()
    }

    fun getProductRatings(productId: Int): Cursor {
        val db = readableDatabase
        val sql = """
            SELECT r.$COL_RATING_ID, r.$COL_USER_ID, u.$COL_FULL_NAME, r.$COL_RATING, r.$COL_COMMENT, r.$COL_CREATED
            FROM $TABLE_PRODUCT_RATING r
            JOIN $TABLE_USERS u ON r.$COL_USER_ID = u.$COL_USER_ID
            WHERE r.$COL_PRODUCT_ID = ?
            ORDER BY r.$COL_CREATED DESC
        """.trimIndent()
        return db.rawQuery(sql, arrayOf(productId.toString()))
    }

    // ============================================================
    // QUESTION 6 - CUSTOMER PROFILE STATS
    // ============================================================
    data class CustomerStats(
        val totalOrders: Int,
        val deliveringOrders: Int,
        val completedOrders: Int,
        val totalSpent: Double
    )

    fun getCustomerProfileStats(userId: Int): CustomerStats {
        val db = readableDatabase
        var total = 0
        var delivering = 0
        var spent = 0.0

        // Total orders
        db.rawQuery("SELECT COUNT(*) FROM $TABLE_ORDERS WHERE $COL_USER_ID=?", arrayOf(userId.toString())).use {
            if (it.moveToFirst()) total = it.getInt(0)
        }
        // Delivering orders
        db.rawQuery(
            "SELECT COUNT(*) FROM $TABLE_ORDERS WHERE $COL_USER_ID=? AND $COL_STATUS='DELIVERING'",
            arrayOf(userId.toString())
        ).use {
            if (it.moveToFirst()) delivering = it.getInt(0)
        }
        // Total spent on COMPLETED orders
        db.rawQuery(
            "SELECT IFNULL(SUM($COL_TOTAL_AMOUNT),0) FROM $TABLE_ORDERS WHERE $COL_USER_ID=? AND $COL_STATUS='COMPLETED'",
            arrayOf(userId.toString())
        ).use {
            if (it.moveToFirst()) spent = it.getDouble(0)
        }
        // Completed count
        var completed = 0
        db.rawQuery(
            "SELECT COUNT(*) FROM $TABLE_ORDERS WHERE $COL_USER_ID=? AND $COL_STATUS='COMPLETED'",
            arrayOf(userId.toString())
        ).use {
            if (it.moveToFirst()) completed = it.getInt(0)
        }
        return CustomerStats(total, delivering, completed, spent)
    }

    fun getCustomerComments(userId: Int): List<String> {
        val db = readableDatabase
        val list = mutableListOf<String>()
        db.rawQuery(
            "SELECT $COL_COMMENT FROM $TABLE_PRODUCT_RATING WHERE $COL_USER_ID=? AND $COL_COMMENT IS NOT NULL",
            arrayOf(userId.toString())
        ).use {
            while (it.moveToNext()) {
                val s = it.getString(0)
                if (!s.isNullOrBlank()) list.add(s)
            }
        }
        return list
    }

    // ============================================================
    // QUESTION 7 - ADMIN ORDERS PAGINATION
    // ============================================================
    fun getAdminOrders(page: Int, pageSize: Int): Cursor {
        val db = readableDatabase
        val offset = page * pageSize
        val sql = """
            SELECT o.$COL_ORDER_ID, u.$COL_FULL_NAME, u.$COL_EMAIL, o.$COL_ORDER_DATE,
                   o.$COL_STATUS, o.$COL_TOTAL_AMOUNT
            FROM $TABLE_ORDERS o
            JOIN $TABLE_USERS u ON o.$COL_USER_ID = u.$COL_USER_ID
            ORDER BY o.$COL_ORDER_DATE DESC
            LIMIT ? OFFSET ?
        """.trimIndent()
        return db.rawQuery(sql, arrayOf(pageSize.toString(), offset.toString()))
    }

    fun getTotalOrdersCount(): Int {
        val db = readableDatabase
        var count = 0
        db.rawQuery("SELECT COUNT(*) FROM $TABLE_ORDERS", null).use {
            if (it.moveToFirst()) count = it.getInt(0)
        }
        return count
    }

    // ============================================================
    // QUESTION 8 - REVENUE BY CATEGORY
    // ============================================================
    data class CategoryRevenue(val categoryName: String, val totalProductsSold: Int, val totalRevenue: Double)

    fun getRevenueByCategory(): List<CategoryRevenue> {
        val db = readableDatabase
        val list = mutableListOf<CategoryRevenue>()
        val sql = """
            SELECT c.$COL_CATEGORY_NAME AS CategoryName,
                   IFNULL(SUM(od.$COL_QUANTITY), 0) AS TotalProductsSold,
                   IFNULL(SUM(od.$COL_LINE_TOTAL), 0) AS TotalGeneratedRevenue
            FROM $TABLE_CATEGORY c
            JOIN $TABLE_PRODUCT p ON c.$COL_CATEGORY_ID = p.$COL_CATEGORY_ID
            JOIN $TABLE_ORDER_DETAIL od ON p.$COL_PRODUCT_ID = od.$COL_PRODUCT_ID
            JOIN $TABLE_ORDERS o ON od.$COL_ORDER_ID = o.$COL_ORDER_ID
            WHERE o.$COL_STATUS = 'COMPLETED'
            GROUP BY c.$COL_CATEGORY_ID, c.$COL_CATEGORY_NAME
            ORDER BY TotalGeneratedRevenue DESC
        """.trimIndent()
        db.rawQuery(sql, null).use {
            while (it.moveToNext()) {
                list.add(
                    CategoryRevenue(
                        categoryName = it.getString(0),
                        totalProductsSold = it.getInt(1),
                        totalRevenue = it.getDouble(2)
                    )
                )
            }
        }
        return list
    }

    // ============================================================
    // QUESTION 9 - TOP 10 BEST SELLING PRODUCTS
    // ============================================================
    data class TopProduct(val productId: Int, val productName: String, val totalQuantitySold: Int)

    fun getTop10BestSellingProducts(): List<TopProduct> {
        val db = readableDatabase
        val list = mutableListOf<TopProduct>()
        val sql = """
            SELECT p.$COL_PRODUCT_ID, p.$COL_PRODUCT_NAME,
                   SUM(od.$COL_QUANTITY) AS TotalQuantitySold
            FROM $TABLE_PRODUCT p
            JOIN $TABLE_ORDER_DETAIL od ON p.$COL_PRODUCT_ID = od.$COL_PRODUCT_ID
            JOIN $TABLE_ORDERS o ON od.$COL_ORDER_ID = o.$COL_ORDER_ID
            WHERE o.$COL_STATUS = 'COMPLETED'
            GROUP BY p.$COL_PRODUCT_ID, p.$COL_PRODUCT_NAME
            ORDER BY TotalQuantitySold DESC
            LIMIT 10
        """.trimIndent()
        db.rawQuery(sql, null).use {
            while (it.moveToNext()) {
                list.add(TopProduct(it.getInt(0), it.getString(1), it.getInt(2)))
            }
        }
        return list
    }

    // ============================================================
    // QUESTION 10 - UPDATE CUSTOMER TIERS
    // ============================================================
    fun updateCustomerTiers() {
        val db = writableDatabase
        val sql = """
            UPDATE $TABLE_USERS
            SET $COL_TIER =
                CASE
                    WHEN (
                        SELECT IFNULL(SUM($COL_TOTAL_AMOUNT), 0)
                        FROM $TABLE_ORDERS
                        WHERE $TABLE_ORDERS.$COL_USER_ID = $TABLE_USERS.$COL_USER_ID
                        AND $TABLE_ORDERS.$COL_STATUS = 'COMPLETED'
                    ) >= 1000 THEN 'Gold'
                    WHEN (
                        SELECT IFNULL(SUM($COL_TOTAL_AMOUNT), 0)
                        FROM $TABLE_ORDERS
                        WHERE $TABLE_ORDERS.$COL_USER_ID = $TABLE_USERS.$COL_USER_ID
                        AND $TABLE_ORDERS.$COL_STATUS = 'COMPLETED'
                    ) >= 500 THEN 'Silver'
                    ELSE 'Bronze'
                END
            WHERE $COL_ROLE = 'CUSTOMER'
        """.trimIndent()
        db.execSQL(sql)
    }

    data class CustomerTierInfo(val userId: Int, val fullName: String, val email: String, val totalSpent: Double, val tier: String)

    fun getCustomerSegmentation(): List<CustomerTierInfo> {
        val db = readableDatabase
        val list = mutableListOf<CustomerTierInfo>()
        val sql = """
            SELECT u.$COL_USER_ID, u.$COL_FULL_NAME, u.$COL_EMAIL,
                   IFNULL((SELECT SUM($COL_TOTAL_AMOUNT) FROM $TABLE_ORDERS WHERE $COL_USER_ID = u.$COL_USER_ID AND $COL_STATUS='COMPLETED'), 0) AS TotalSpent,
                   u.$COL_TIER
            FROM $TABLE_USERS u
            WHERE u.$COL_ROLE = 'CUSTOMER'
            ORDER BY TotalSpent DESC
        """.trimIndent()
        db.rawQuery(sql, null).use {
            while (it.moveToNext()) {
                list.add(
                    CustomerTierInfo(
                        userId = it.getInt(0),
                        fullName = it.getString(1),
                        email = it.getString(2),
                        totalSpent = it.getDouble(3),
                        tier = it.getString(4)
                    )
                )
            }
        }
        return list
    }
}