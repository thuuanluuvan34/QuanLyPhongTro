
package com.example.quanlyphongtro

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class RoomDbHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "room_management.db"
        private const val DATABASE_VERSION = 4

        const val TABLE_ROOMS = "rooms"
        const val TABLE_TENANTS = "tenants"
        const val TABLE_ELECTRIC = "electric_records"
        const val TABLE_BILLS = "bills"
        const val TABLE_PAYMENTS = "bill_payments"
        const val TABLE_CONTRACTS = "contracts"
        const val TABLE_MAINTENANCE = "maintenance_costs"
        const val TABLE_DAMAGES = "damages_losses"
        const val TABLE_TENANT_REPORTS = "tenant_reports"
        const val TABLE_FUTURE_RESERVES = "future_reserves"
        const val TABLE_TENANT_ELECTRIC_REPORTS = "tenant_electric_reports"

        const val COL_ID = "id"
        const val COL_OWNER = "owner"

        const val COL_ROOM_NUMBER = "room_number"
        const val COL_ROOM_PRICE = "price"
        const val COL_ROOM_AREA = "area"
        const val COL_ROOM_STATUS = "status"
        const val COL_ROOM_DESC = "description"

        const val COL_TENANT_ROOM_ID = "room_id"
        const val COL_TENANT_NAME = "full_name"
        const val COL_TENANT_PHONE = "phone"
        const val COL_TENANT_IDCARD = "id_card"
        const val COL_TENANT_GENDER = "gender"
        const val COL_TENANT_START_DATE = "start_date"

        const val COL_ELEC_ROOM_ID = "room_id"
        const val COL_ELEC_MONTH = "month"
        const val COL_ELEC_OLD = "old_index"
        const val COL_ELEC_NEW = "new_index"
        const val COL_ELEC_CONSUMPTION = "consumption"
        const val COL_ELEC_PRICE = "price_per_kwh"
        const val COL_ELEC_TOTAL = "total_cost"

        const val COL_BILL_ROOM_ID = "room_id"
        const val COL_BILL_MONTH = "month"
        const val COL_BILL_RENT = "room_rent"
        const val COL_BILL_ELECTRIC = "electric_cost"
        const val COL_BILL_WATER = "water_cost"
        const val COL_BILL_OTHER = "other_cost"
        const val COL_BILL_TOTAL = "total_amount"
        const val COL_BILL_STATUS = "status"

        const val COL_PAY_BILL_ID = "bill_id"
        const val COL_PAY_DATE = "payment_date"
        const val COL_PAY_AMOUNT = "amount_paid"
        const val COL_PAY_METHOD = "payment_method"
        const val COL_PAY_NOTES = "notes"

        const val COL_CONTRACT_ROOM_ID = "room_id"
        const val COL_CONTRACT_TENANT_ID = "tenant_id"
        const val COL_CONTRACT_NUMBER = "contract_number"
        const val COL_CONTRACT_START = "start_date"
        const val COL_CONTRACT_END = "end_date"
        const val COL_CONTRACT_DEPOSIT = "deposit"
        const val COL_CONTRACT_TERMS = "terms"
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE $TABLE_ROOMS (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_OWNER TEXT,
                $COL_ROOM_NUMBER TEXT,
                $COL_ROOM_PRICE REAL,
                $COL_ROOM_AREA REAL,
                $COL_ROOM_STATUS TEXT,
                $COL_ROOM_DESC TEXT
            )
        """)

        db.execSQL("""
            CREATE TABLE $TABLE_TENANTS (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_OWNER TEXT,
                $COL_TENANT_ROOM_ID INTEGER,
                $COL_TENANT_NAME TEXT,
                $COL_TENANT_PHONE TEXT,
                $COL_TENANT_IDCARD TEXT,
                $COL_TENANT_GENDER TEXT,
                $COL_TENANT_START_DATE TEXT
            )
        """)

        db.execSQL("""
            CREATE TABLE $TABLE_ELECTRIC (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_OWNER TEXT,
                $COL_ELEC_ROOM_ID INTEGER,
                $COL_ELEC_MONTH TEXT,
                $COL_ELEC_OLD INTEGER,
                $COL_ELEC_NEW INTEGER,
                $COL_ELEC_CONSUMPTION INTEGER,
                $COL_ELEC_PRICE REAL,
                $COL_ELEC_TOTAL REAL
            )
        """)

        db.execSQL("""
            CREATE TABLE $TABLE_BILLS (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_OWNER TEXT,
                $COL_BILL_ROOM_ID INTEGER,
                $COL_BILL_MONTH TEXT,
                $COL_BILL_RENT REAL,
                $COL_BILL_ELECTRIC REAL,
                $COL_BILL_WATER REAL,
                $COL_BILL_OTHER REAL,
                $COL_BILL_TOTAL REAL,
                $COL_BILL_STATUS TEXT
            )
        """)

        db.execSQL("""
            CREATE TABLE $TABLE_PAYMENTS (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_PAY_BILL_ID INTEGER,
                $COL_PAY_DATE TEXT,
                $COL_PAY_AMOUNT REAL,
                $COL_PAY_METHOD TEXT,
                $COL_PAY_NOTES TEXT
            )
        """)

        db.execSQL("""
            CREATE TABLE $TABLE_CONTRACTS (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_OWNER TEXT,
                $COL_CONTRACT_ROOM_ID INTEGER,
                $COL_CONTRACT_TENANT_ID INTEGER,
                $COL_CONTRACT_NUMBER TEXT,
                $COL_CONTRACT_START TEXT,
                $COL_CONTRACT_END TEXT,
                $COL_CONTRACT_DEPOSIT REAL,
                $COL_CONTRACT_TERMS TEXT
            )
        """)

        db.execSQL("""
            CREATE TABLE $TABLE_MAINTENANCE (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_OWNER TEXT,
                room_id INTEGER,
                month TEXT,
                title TEXT,
                cost REAL,
                date TEXT
            )
        """)

        db.execSQL("""
            CREATE TABLE $TABLE_DAMAGES (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_OWNER TEXT,
                room_id INTEGER,
                month TEXT,
                item_name TEXT,
                damage_cost REAL,
                note TEXT,
                date TEXT
            )
        """)

        db.execSQL("""
            CREATE TABLE $TABLE_TENANT_REPORTS (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_OWNER TEXT,
                room_number TEXT,
                tenant_name TEXT,
                report_type TEXT,
                description TEXT,
                image_uri TEXT,
                date TEXT,
                status TEXT
            )
        """)

        db.execSQL("""
            CREATE TABLE $TABLE_FUTURE_RESERVES (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_OWNER TEXT,
                category_name TEXT,
                estimated_cost REAL,
                target_date TEXT,
                monthly_allocation REAL,
                notes TEXT
            )
        """)
        createTenantElectricReportsTable(db)

        db.execSQL("INSERT INTO $TABLE_TENANT_REPORTS (owner, room_number, tenant_name, report_type, description, image_uri, date, status) VALUES ('admin', 'P.101', 'Nguyễn Văn An', 'Hỏng vòi nước', 'Vòi nước nhà tắm bị rò rỉ nước liên tục.', 'sample_image', '2024-01-10', 'Pending')")
        db.execSQL("INSERT INTO $TABLE_TENANT_REPORTS (owner, room_number, tenant_name, report_type, description, image_uri, date, status) VALUES ('admin', 'P.102', 'Trần Thị Bích', 'Bóng đèn chập chờn', 'Bóng đèn phòng khách nhấp nháy khi bật.', 'sample_image', '2024-01-12', 'Pending')")
        db.execSQL("INSERT INTO $TABLE_TENANT_REPORTS (owner, room_number, tenant_name, report_type, description, image_uri, date, status) VALUES ('admin', 'P.103', 'Lê Hoàng Cường', 'Kẹt ổ khóa', 'Ổ khóa cửa phòng khó mở từ bên ngoài.', 'sample_image', '2024-01-15', 'Pending')")

        db.execSQL("INSERT INTO $TABLE_TENANT_ELECTRIC_REPORTS (owner, room_number, tenant_name, month, old_index, new_index, consumption, image_uri, date, status) VALUES ('admin', 'P.101', 'Nguyễn Văn An', '2024-01', 100, 145, 45, 'sample_image', '2024-01-05', 'Pending')")
        db.execSQL("INSERT INTO $TABLE_TENANT_ELECTRIC_REPORTS (owner, room_number, tenant_name, month, old_index, new_index, consumption, image_uri, date, status) VALUES ('admin', 'P.102', 'Trần Thị Bích', '2024-01', 150, 205, 55, 'sample_image', '2024-01-05', 'Pending')")
        db.execSQL("INSERT INTO $TABLE_TENANT_ELECTRIC_REPORTS (owner, room_number, tenant_name, month, old_index, new_index, consumption, image_uri, date, status) VALUES ('admin', 'P.103', 'Lê Hoàng Cường', '2024-01', 210, 270, 60, 'sample_image', '2024-01-05', 'Pending')")
    }

    private fun createTenantElectricReportsTable(db: SQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS $TABLE_TENANT_ELECTRIC_REPORTS (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                owner TEXT NOT NULL,
                room_number TEXT NOT NULL,
                tenant_name TEXT NOT NULL,
                month TEXT NOT NULL,
                old_index INTEGER NOT NULL,
                new_index INTEGER NOT NULL,
                consumption INTEGER NOT NULL,
                image_uri TEXT NOT NULL,
                date TEXT NOT NULL,
                status TEXT NOT NULL DEFAULT 'Pending'
            )
        """.trimIndent())
    }

    private fun createFutureReservesTable(db: SQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS $TABLE_FUTURE_RESERVES (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_OWNER TEXT,
                category_name TEXT,
                estimated_cost REAL,
                target_date TEXT,
                monthly_allocation REAL,
                notes TEXT
            )
        """.trimIndent())
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // Create missing tables without deleting existing user data.
        if (oldVersion < 3) {
            createTenantElectricReportsTable(db)
        }
        if (oldVersion < 4) {
            createFutureReservesTable(db)
            createTenantElectricReportsTable(db)
        }
    }

    fun addRoom(owner: String, number: String, price: Double, area: Double, status: String, desc: String): Boolean {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_OWNER, owner)
            put(COL_ROOM_NUMBER, number)
            put(COL_ROOM_PRICE, price)
            put(COL_ROOM_AREA, area)
            put(COL_ROOM_STATUS, status)
            put(COL_ROOM_DESC, desc)
        }
        val id = db.insert(TABLE_ROOMS, null, values)
        db.close()
        return id != -1L
    }

    fun getRooms(owner: String): Cursor {
        val db = readableDatabase
        return db.rawQuery("SELECT * FROM $TABLE_ROOMS WHERE $COL_OWNER = ?", arrayOf(owner))
    }

    fun updateRoom(id: Long, number: String, price: Double, area: Double, status: String, desc: String): Boolean {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_ROOM_NUMBER, number)
            put(COL_ROOM_PRICE, price)
            put(COL_ROOM_AREA, area)
            put(COL_ROOM_STATUS, status)
            put(COL_ROOM_DESC, desc)
        }
        val rows = db.update(TABLE_ROOMS, values, "$COL_ID = ?", arrayOf(id.toString()))
        db.close()
        return rows > 0
    }

    fun deleteRoom(id: Long): Boolean {
        val db = writableDatabase
        val rows = db.delete(TABLE_ROOMS, "$COL_ID = ?", arrayOf(id.toString()))
        db.close()
        return rows > 0
    }

    fun addTenant(owner: String, roomId: Long, name: String, phone: String, idCard: String, gender: String, startDate: String): Boolean {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_OWNER, owner)
            put(COL_TENANT_ROOM_ID, roomId)
            put(COL_TENANT_NAME, name)
            put(COL_TENANT_PHONE, phone)
            put(COL_TENANT_IDCARD, idCard)
            put(COL_TENANT_GENDER, gender)
            put(COL_TENANT_START_DATE, startDate)
        }
        val id = db.insert(TABLE_TENANTS, null, values)
        db.close()
        return id != -1L
    }

    fun getTenants(owner: String): Cursor {
        val db = readableDatabase
        return db.rawQuery("SELECT * FROM $TABLE_TENANTS WHERE $COL_OWNER = ?", arrayOf(owner))
    }

    fun updateTenant(id: Long, roomId: Long, name: String, phone: String, idCard: String, gender: String, startDate: String): Boolean {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_TENANT_ROOM_ID, roomId)
            put(COL_TENANT_NAME, name)
            put(COL_TENANT_PHONE, phone)
            put(COL_TENANT_IDCARD, idCard)
            put(COL_TENANT_GENDER, gender)
            put(COL_TENANT_START_DATE, startDate)
        }
        val rows = db.update(TABLE_TENANTS, values, "$COL_ID = ?", arrayOf(id.toString()))
        db.close()
        return rows > 0
    }

    fun deleteTenant(id: Long): Boolean {
        val db = writableDatabase
        val rows = db.delete(TABLE_TENANTS, "$COL_ID = ?", arrayOf(id.toString()))
        db.close()
        return rows > 0
    }

    fun addElectricRecord(owner: String, roomId: Long, month: String, oldIdx: Int, newIdx: Int, pricePerKwh: Double): Boolean {
        if (oldIdx < 0 || newIdx < oldIdx || pricePerKwh < 0 || !pricePerKwh.isFinite() || !month.matches(Regex("[0-9]{4}-(0[1-9]|1[0-2])"))) return false
        val consumption = newIdx - oldIdx
        val totalCost = consumption * pricePerKwh
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_OWNER, owner)
            put(COL_ELEC_ROOM_ID, roomId)
            put(COL_ELEC_MONTH, month)
            put(COL_ELEC_OLD, oldIdx)
            put(COL_ELEC_NEW, newIdx)
            put(COL_ELEC_CONSUMPTION, consumption)
            put(COL_ELEC_PRICE, pricePerKwh)
            put(COL_ELEC_TOTAL, totalCost)
        }
        val id = db.insert(TABLE_ELECTRIC, null, values)
        db.close()
        return id != -1L
    }

    fun getElectricRecords(owner: String): Cursor {
        val db = readableDatabase
        return db.rawQuery("SELECT * FROM $TABLE_ELECTRIC WHERE $COL_OWNER = ?", arrayOf(owner))
    }

    fun deleteElectricRecord(id: Long): Boolean {
        val db = writableDatabase
        val rows = db.delete(TABLE_ELECTRIC, "$COL_ID = ?", arrayOf(id.toString()))
        db.close()
        return rows > 0
    }

    fun addBill(owner: String, roomId: Long, month: String, rent: Double, electric: Double, water: Double, other: Double, status: String): Boolean {
        if (!month.matches(Regex("[0-9]{4}-(0[1-9]|1[0-2])")) || listOf(rent, electric, water, other).any { !it.isFinite() || it < 0 }) return false
        readableDatabase.rawQuery("SELECT 1 FROM $TABLE_BILLS WHERE $COL_OWNER = ? AND $COL_BILL_ROOM_ID = ? AND $COL_BILL_MONTH = ? LIMIT 1", arrayOf(owner, roomId.toString(), month)).use {
            if (it.moveToFirst()) return false
        }
        val total = rent + electric + water + other
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_OWNER, owner)
            put(COL_BILL_ROOM_ID, roomId)
            put(COL_BILL_MONTH, month)
            put(COL_BILL_RENT, rent)
            put(COL_BILL_ELECTRIC, electric)
            put(COL_BILL_WATER, water)
            put(COL_BILL_OTHER, other)
            put(COL_BILL_TOTAL, total)
            put(COL_BILL_STATUS, status)
        }
        val id = db.insert(TABLE_BILLS, null, values)
        db.close()
        return id != -1L
    }

    fun getBills(owner: String): Cursor {
        val db = readableDatabase
        return db.rawQuery("SELECT * FROM $TABLE_BILLS WHERE $COL_OWNER = ?", arrayOf(owner))
    }

    fun updateBillStatus(id: Long, status: String): Boolean {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_BILL_STATUS, status)
        }
        val rows = db.update(TABLE_BILLS, values, "$COL_ID = ?", arrayOf(id.toString()))
        db.close()
        return rows > 0
    }

    fun deleteBill(id: Long): Boolean {
        val db = writableDatabase
        val rows = db.delete(TABLE_BILLS, "$COL_ID = ?", arrayOf(id.toString()))
        db.close()
        return rows > 0
    }

    fun addPayment(billId: Long, date: String, amount: Double, method: String, notes: String): Boolean {
        if (!amount.isFinite() || amount <= 0) return false
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_PAY_BILL_ID, billId)
            put(COL_PAY_DATE, date)
            put(COL_PAY_AMOUNT, amount)
            put(COL_PAY_METHOD, method)
            put(COL_PAY_NOTES, notes)
        }
        val id = db.insert(TABLE_PAYMENTS, null, values)
        if (id != -1L) {
            val total = db.rawQuery("SELECT $COL_BILL_TOTAL FROM $TABLE_BILLS WHERE $COL_ID = ?", arrayOf(billId.toString())).use { if (it.moveToFirst()) it.getDouble(0) else 0.0 }
            val paid = db.rawQuery("SELECT COALESCE(SUM($COL_PAY_AMOUNT),0) FROM $TABLE_PAYMENTS WHERE $COL_PAY_BILL_ID = ?", arrayOf(billId.toString())).use { if (it.moveToFirst()) it.getDouble(0) else 0.0 }
            updateBillStatus(billId, if (paid >= total) "Paid" else "Unpaid")
        }
        db.close()
        return id != -1L
    }

    fun getPayments(): Cursor {
        val db = readableDatabase
        return db.rawQuery("SELECT * FROM $TABLE_PAYMENTS", null)
    }

    fun addContract(owner: String, roomId: Long, tenantId: Long, contractNumber: String, startDate: String, endDate: String, deposit: Double, terms: String): Boolean {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_OWNER, owner)
            put(COL_CONTRACT_ROOM_ID, roomId)
            put(COL_CONTRACT_TENANT_ID, tenantId)
            put(COL_CONTRACT_NUMBER, contractNumber)
            put(COL_CONTRACT_START, startDate)
            put(COL_CONTRACT_END, endDate)
            put(COL_CONTRACT_DEPOSIT, deposit)
            put(COL_CONTRACT_TERMS, terms)
        }
        val id = db.insert(TABLE_CONTRACTS, null, values)
        db.close()
        return id != -1L
    }

    fun getContracts(owner: String): Cursor {
        val db = readableDatabase
        return db.rawQuery("SELECT * FROM $TABLE_CONTRACTS WHERE $COL_OWNER = ?", arrayOf(owner))
    }

    fun deleteContract(id: Long): Boolean {
        val db = writableDatabase
        val rows = db.delete(TABLE_CONTRACTS, "$COL_ID = ?", arrayOf(id.toString()))
        db.close()
        return rows > 0
    }

    fun getTotalRevenue(owner: String): Double {
        val db = readableDatabase
        var total = 0.0
        val cursor = db.rawQuery("SELECT SUM($COL_BILL_TOTAL) FROM $TABLE_BILLS WHERE $COL_OWNER = ? AND $COL_BILL_STATUS = 'Paid'", arrayOf(owner))
        if (cursor.moveToFirst()) {
            total = cursor.getDouble(0)
        }
        cursor.close()
        db.close()
        return total
    }

    fun getRoomCounts(owner: String): Pair<Int, Int> {
        val db = readableDatabase
        var total = 0
        var occupied = 0
        val cursor = db.rawQuery("SELECT $COL_ROOM_STATUS FROM $TABLE_ROOMS WHERE $COL_OWNER = ?", arrayOf(owner))
        while (cursor.moveToNext()) {
            total++
            if (cursor.getString(0) == "Occupied") {
                occupied++
            }
        }
        cursor.close()
        db.close()
        return Pair(total, occupied)
    }

    fun addMaintenance(owner: String, roomId: Long, month: String, title: String, cost: Double, date: String): Boolean {
        if (!cost.isFinite() || cost < 0) return false
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_OWNER, owner)
            put("room_id", roomId)
            put("month", month)
            put("title", title)
            put("cost", cost)
            put("date", date)
        }
        val id = db.insert(TABLE_MAINTENANCE, null, values)
        db.close()
        return id != -1L
    }

    fun getTotalMaintenanceCost(owner: String): Double {
        val db = readableDatabase
        var total = 0.0
        db.rawQuery("SELECT SUM(cost) FROM $TABLE_MAINTENANCE WHERE $COL_OWNER = ?", arrayOf(owner)).use {
            if (it.moveToFirst()) total = it.getDouble(0)
        }
        db.close()
        return total
    }

    fun addDamage(owner: String, roomId: Long, month: String, itemName: String, cost: Double, note: String, date: String): Boolean {
        if (!cost.isFinite() || cost < 0) return false
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_OWNER, owner)
            put("room_id", roomId)
            put("month", month)
            put("item_name", itemName)
            put("damage_cost", cost)
            put("note", note)
            put("date", date)
        }
        val id = db.insert(TABLE_DAMAGES, null, values)
        db.close()
        return id != -1L
    }

    fun getTotalDamageCost(owner: String): Double {
        val db = readableDatabase
        var total = 0.0
        db.rawQuery("SELECT SUM(damage_cost) FROM $TABLE_DAMAGES WHERE $COL_OWNER = ?", arrayOf(owner)).use {
            if (it.moveToFirst()) total = it.getDouble(0)
        }
        db.close()
        return total
    }

    fun seedSampleDataIfNeeded(owner: String) {
        val cursor = getRooms(owner)
        val roomCount = cursor.count
        cursor.close()

        if (roomCount < 10) {
            val roomIds = mutableListOf<Long>()
            val tenantIds = mutableListOf<Long>()

            // 1. Add 10 Rooms
            for (i in 1..10) {
                val roomNumber = "P.${100 + i}"
                val price = 1500000.0 + (i * 200000.0)
                val area = 20.0 + i
                val status = if (i % 2 == 0) "Occupied" else "Available"
                val desc = "Phòng trọ cao cấp thoáng mát số $i"

                val db = writableDatabase
                val values = ContentValues().apply {
                    put(COL_OWNER, owner)
                    put(COL_ROOM_NUMBER, roomNumber)
                    put(COL_ROOM_PRICE, price)
                    put(COL_ROOM_AREA, area)
                    put(COL_ROOM_STATUS, status)
                    put(COL_ROOM_DESC, desc)
                }
                val rId = db.insert(TABLE_ROOMS, null, values)
                if (rId != -1L) roomIds.add(rId)
                db.close()
            }

            // 2. Add 10 Tenants
            val names = listOf(
                "Nguyễn Văn An", "Trần Thị Bích", "Lê Hoàng Cường", "Phạm Thị Dung", "Hoàng Văn Em",
                "Vũ Thị Phương", "Đỗ Minh Giao", "Bùi Thị Hoa", "Ngô Văn Hùng", "Dương Thị Kim"
            )
            for (i in 0 until 10) {
                val roomId = if (roomIds.isNotEmpty()) roomIds[i % roomIds.size] else 1L
                val name = names[i]
                val phone = "09051234$i$i"
                val idCard = "03820300${1000 + i}"
                val gender = if (i % 2 == 0) "Nam" else "Nữ"
                val startDate = "2024-01-0${(i % 9) + 1}"

                val db = writableDatabase
                val values = ContentValues().apply {
                    put(COL_OWNER, owner)
                    put(COL_TENANT_ROOM_ID, roomId)
                    put(COL_TENANT_NAME, name)
                    put(COL_TENANT_PHONE, phone)
                    put(COL_TENANT_IDCARD, idCard)
                    put(COL_TENANT_GENDER, gender)
                    put(COL_TENANT_START_DATE, startDate)
                }
                val tId = db.insert(TABLE_TENANTS, null, values)
                if (tId != -1L) tenantIds.add(tId)
                db.close()
            }

            // 3. Add 10 Electric Records
            for (i in 0 until 10) {
                val roomId = if (roomIds.isNotEmpty()) roomIds[i % roomIds.size] else 1L
                val month = String.format("2024-%02d", (i % 12) + 1)
                val oldIdx = 100 + (i * 30)
                val newIdx = oldIdx + 45
                val pricePerKwh = 3500.0
                addElectricRecord(owner, roomId, month, oldIdx, newIdx, pricePerKwh)
            }

            // 4. Add 10 Bills
            for (i in 0 until 10) {
                val roomId = if (roomIds.isNotEmpty()) roomIds[i % roomIds.size] else 1L
                val month = String.format("2024-%02d", (i % 12) + 1)
                val rent = 2000000.0
                val electric = 157500.0
                val water = 80000.0
                val other = 50000.0
                val status = if (i % 3 == 0) "Paid" else "Unpaid"
                addBill(owner, roomId, month, rent, electric, water, other, status)
            }

            // 5. Add 10 Contracts
            for (i in 0 until 10) {
                val roomId = if (roomIds.isNotEmpty()) roomIds[i % roomIds.size] else 1L
                val tenantId = if (tenantIds.isNotEmpty()) tenantIds[i % tenantIds.size] else 1L
                val contractNumber = "HD-2024-${100 + i}"
                val start = "2024-01-01"
                val end = "2025-01-01"
                val deposit = 2000000.0
                val terms = "Cam kết ở tối thiểu 6 tháng, thanh toán tiền phòng trước ngày 5 hàng tháng."
                addContract(owner, roomId, tenantId, contractNumber, start, end, deposit, terms)
            }

            // 6. Add 10 Maintenance & Repair Costs
            for (i in 0 until 10) {
                val roomId = if (roomIds.isNotEmpty()) roomIds[i % roomIds.size] else 1L
                val month = String.format("2024-%02d", (i % 12) + 1)
                val titles = listOf("Sửa ống nước", "Bảo dưỡng điều hòa", "Sửa khóa cửa", "Thay bóng đèn", "Sơn lại tường", "Vệ sinh bồn nước", "Sửa công tắc điện", "Thông cống nghẹt", "Thay vòi hoa sen", "Kiểm tra hệ thống PCCC")
                val title = titles[i]
                val cost = 150000.0 + (i * 50000.0)
                addMaintenance(owner, roomId, month, title, cost, "2024-01-10")
            }

            // 7. Add 10 Equipment Damages / Losses
            for (i in 0 until 10) {
                val roomId = if (roomIds.isNotEmpty()) roomIds[i % roomIds.size] else 1L
                val month = String.format("2024-%02d", (i % 12) + 1)
                val items = listOf("Vỡ bồn rửa mặt", "Hỏng remote máy lạnh", "Cháy quạt trần", "Vỡ kính cửa sổ", "Hư ổ khóa", "Hỏng bình nóng lạnh", "Trầy xước tường", "Gãy ghế nhựa", "Hư vòi nước", "Mất thẻ giữ xe")
                val itemName = items[i]
                val cost = 200000.0 + (i * 75000.0)
                addDamage(owner, roomId, month, itemName, cost, "Hao hụt thiết bị / bồi thường hư hỏng", "2024-01-20")
            }

            // 8. Add Future Reserve Fund Items
            val reserves = listOf(
                Triple("Sơn sửa phòng sau khi chuyển đi", 5000000.0, 500000.0),
                Triple("Thay máy bơm / bình nóng lạnh", 3500000.0, 300000.0),
                Triple("Chống thấm tường và trần nhà", 8000000.0, 800000.0),
                Triple("Bảo trì định kỳ hệ thống điện nước", 2000000.0, 200000.0),
                Triple("Thay thế thiết bị hết tuổi thọ", 6000000.0, 500000.0)
            )
            for (res in reserves) {
                addFutureReserve(owner, res.first, res.second, "2024-12-31", res.third, "Quỹ dự phòng bắt buộc định kỳ")
            }
        }
    }

    data class BillInfo(
        val id: Long,
        val roomId: Long,
        val roomNumber: String,
        val tenantName: String,
        val month: String,
        val rent: Double,
        val electric: Double,
        val water: Double,
        val other: Double,
        val totalAmount: Double,
        val status: String
    )

    fun getBillsWithDetails(owner: String, onlyUnpaid: Boolean = false): List<BillInfo> {
        val list = mutableListOf<BillInfo>()
        val db = readableDatabase
        val query = """
            SELECT b.${COL_ID}, b.${COL_BILL_ROOM_ID}, 
                   COALESCE(r.${COL_ROOM_NUMBER}, 'N/A') as room_num,
                   COALESCE(t.${COL_TENANT_NAME}, 'Chưa có khách') as tenant_nm,
                   b.${COL_BILL_MONTH}, b.${COL_BILL_RENT}, b.${COL_BILL_ELECTRIC}, b.${COL_BILL_WATER}, b.${COL_BILL_OTHER}, b.${COL_BILL_TOTAL}, b.${COL_BILL_STATUS}
            FROM ${TABLE_BILLS} b
            LEFT JOIN ${TABLE_ROOMS} r ON b.${COL_BILL_ROOM_ID} = r.${COL_ID}
            LEFT JOIN ${TABLE_TENANTS} t ON r.${COL_ID} = t.${COL_TENANT_ROOM_ID}
            WHERE b.${COL_OWNER} = ?
            ${if (onlyUnpaid) "AND LOWER(b.${COL_BILL_STATUS}) = 'unpaid'" else ""}
            GROUP BY b.${COL_ID}
            ORDER BY b.${COL_BILL_MONTH} DESC, b.${COL_ID} DESC
        """.trimIndent()

        db.rawQuery(query, arrayOf(owner)).use { cursor ->
            while (cursor.moveToNext()) {
                val id = cursor.getLong(0)
                val roomId = cursor.getLong(1)
                val roomNum = cursor.getString(2)
                val tenantNm = cursor.getString(3)
                val month = cursor.getString(4)
                val rent = cursor.getDouble(5)
                val elec = cursor.getDouble(6)
                val water = cursor.getDouble(7)
                val other = cursor.getDouble(8)
                val total = cursor.getDouble(9)
                val status = cursor.getString(10)
                list.add(BillInfo(id, roomId, roomNum, tenantNm, month, rent, elec, water, other, total, status))
            }
        }
        db.close()
        return list
    }

    fun addTenantReport(owner: String, roomNumber: String, tenantName: String, reportType: String, description: String, imageUri: String, date: String): Boolean {
        if (imageUri.isBlank()) return false
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_OWNER, owner)
            put("room_number", roomNumber)
            put("tenant_name", tenantName)
            put("report_type", reportType)
            put("description", description)
            put("image_uri", imageUri)
            put("date", date)
            put("status", "Pending")
        }
        val id = db.insert(TABLE_TENANT_REPORTS, null, values)
        db.close()
        return id != -1L
    }

    fun getTenantReports(owner: String = "admin"): Cursor {
        val db = readableDatabase
        return db.rawQuery("SELECT * FROM $TABLE_TENANT_REPORTS", null)
    }

    fun addFutureReserve(owner: String, categoryName: String, estimatedCost: Double, targetDate: String, monthlyAllocation: Double, notes: String): Boolean {
        if (!estimatedCost.isFinite() || estimatedCost < 0 || !monthlyAllocation.isFinite() || monthlyAllocation < 0 || owner.isBlank() || categoryName.isBlank()) return false
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_OWNER, owner)
            put("category_name", categoryName)
            put("estimated_cost", estimatedCost)
            put("target_date", targetDate)
            put("monthly_allocation", monthlyAllocation)
            put("notes", notes)
        }
        val id = db.insert(TABLE_FUTURE_RESERVES, null, values)
        db.close()
        return id != -1L
    }

    fun getFutureReserves(owner: String): Cursor {
        val db = readableDatabase
        return db.rawQuery("SELECT * FROM $TABLE_FUTURE_RESERVES WHERE $COL_OWNER = ?", arrayOf(owner))
    }

    fun getTotalMonthlyReserve(owner: String): Double {
        val db = readableDatabase
        var total = 0.0
        db.rawQuery("SELECT SUM(monthly_allocation) FROM $TABLE_FUTURE_RESERVES WHERE $COL_OWNER = ?", arrayOf(owner)).use {
            if (it.moveToFirst()) total = it.getDouble(0)
        }
        db.close()
        return total
    }

    fun seedFutureReservesIfNeeded(owner: String) {
        val cursor = getFutureReserves(owner)
        val count = cursor.count
        cursor.close()

        if (count == 0) {
            val reserves = listOf(
                Triple("Sơn sửa phòng sau khi chuyển đi", 5000000.0, 500000.0),
                Triple("Thay máy bơm / bình nóng lạnh", 3500000.0, 300000.0),
                Triple("Chống thấm tường và trần nhà", 8000000.0, 800000.0),
                Triple("Bảo trì định kỳ hệ thống điện nước", 2000000.0, 200000.0),
                Triple("Thay thế thiết bị hết tuổi thọ", 6000000.0, 500000.0)
            )
            for (res in reserves) {
                addFutureReserve(owner, res.first, res.second, "2024-12-31", res.third, "Quỹ dự phòng bắt buộc định kỳ")
            }
        }
    }

    fun deleteFutureReserve(id: Long): Boolean {
        val db = writableDatabase
        val rows = db.delete(TABLE_FUTURE_RESERVES, "$COL_ID = ?", arrayOf(id.toString()))
        db.close()
        return rows > 0
    }

    fun calculateTieredElectricity(consumption: Int): Double {
        if (consumption <= 0) return 0.0
        var cost = 0.0
        var remaining = consumption

        // Tier 1: 0 - 50 kWh @ 1,806đ
        val t1 = minOf(remaining, 50)
        cost += t1 * 1806.0
        remaining -= t1

        // Tier 2: 51 - 100 kWh @ 1,866đ
        if (remaining > 0) {
            val t2 = minOf(remaining, 50)
            cost += t2 * 1866.0
            remaining -= t2
        }

        // Tier 3: 101 - 200 kWh @ 2,167đ
        if (remaining > 0) {
            val t3 = minOf(remaining, 100)
            cost += t3 * 2167.0
            remaining -= t3
        }

        // Tier 4: 201 - 300 kWh @ 2,729đ
        if (remaining > 0) {
            val t4 = minOf(remaining, 100)
            cost += t4 * 2729.0
            remaining -= t4
        }

        // Tier 5: 301 - 400 kWh @ 3,050đ
        if (remaining > 0) {
            val t5 = minOf(remaining, 100)
            cost += t5 * 3050.0
            remaining -= t5
        }

        // Tier 6: > 400 kWh @ 3,151đ
        if (remaining > 0) {
            cost += remaining * 3151.0
        }
        return cost
    }

    fun addTenantElectricReport(owner: String, roomNumber: String, tenantName: String, month: String, oldIdx: Int, newIdx: Int, imageUri: String, date: String): Boolean {
        if (owner.isBlank() || roomNumber.isBlank() || tenantName.isBlank() || imageUri.isBlank() || oldIdx < 0 || newIdx < oldIdx || !month.matches(Regex("[0-9]{4}-(0[1-9]|1[0-2])"))) return false
        val consumption = newIdx - oldIdx
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_OWNER, owner)
            put("room_number", roomNumber)
            put("tenant_name", tenantName)
            put("month", month)
            put("old_index", oldIdx)
            put("new_index", newIdx)
            put("consumption", consumption)
            put("image_uri", imageUri)
            put("date", date)
            put("status", "Pending")
        }
        val id = db.insert(TABLE_TENANT_ELECTRIC_REPORTS, null, values)
        db.close()
        return id != -1L
    }

    fun getTenantElectricReports(owner: String = "admin"): Cursor {
        val db = readableDatabase
        return db.rawQuery("SELECT * FROM $TABLE_TENANT_ELECTRIC_REPORTS WHERE $COL_OWNER = ? ORDER BY id DESC", arrayOf(owner))
    }

    fun hasTenantElectricReport(owner: String, roomNumber: String, month: String): Boolean {
        val db = readableDatabase
        var exists = false
        db.rawQuery(
            "SELECT 1 FROM $TABLE_TENANT_ELECTRIC_REPORTS WHERE $COL_OWNER = ? AND room_number = ? AND month = ? LIMIT 1",
            arrayOf(owner, roomNumber, month)
        ).use { cursor ->
            exists = cursor.moveToFirst()
        }
        db.close()
        return exists
    }

    // ---------------------------------------------------------------------
    // Helpers for auto-fill, charts and reminders
    // ---------------------------------------------------------------------

    /** Latest "new index" recorded for a room (used as the next "old index"). */
    fun getLastElectricIndex(owner: String, roomId: Long): Int? {
        var result: Int? = null
        val db = readableDatabase
        db.rawQuery(
            "SELECT $COL_ELEC_NEW FROM $TABLE_ELECTRIC WHERE $COL_OWNER = ? AND $COL_ELEC_ROOM_ID = ? " +
                "ORDER BY $COL_ELEC_MONTH DESC, $COL_ID DESC LIMIT 1",
            arrayOf(owner, roomId.toString())
        ).use { c -> if (c.moveToFirst()) result = c.getInt(0) }
        return result
    }

    /** Electricity cost already recorded for a room in a given month (YYYY-MM). */
    fun getElectricCost(owner: String, roomId: Long, month: String): Double? {
        var result: Double? = null
        val db = readableDatabase
        db.rawQuery(
            "SELECT SUM($COL_ELEC_TOTAL) FROM $TABLE_ELECTRIC WHERE $COL_OWNER = ? AND $COL_ELEC_ROOM_ID = ? AND $COL_ELEC_MONTH = ?",
            arrayOf(owner, roomId.toString(), month)
        ).use { c -> if (c.moveToFirst() && !c.isNull(0)) result = c.getDouble(0) }
        return result
    }

    fun getRoomPrice(roomId: Long): Double {
        var result = 0.0
        val db = readableDatabase
        db.rawQuery(
            "SELECT $COL_ROOM_PRICE FROM $TABLE_ROOMS WHERE $COL_ID = ?",
            arrayOf(roomId.toString())
        ).use { c -> if (c.moveToFirst()) result = c.getDouble(0) }
        return result
    }

    data class MonthlyRevenue(val month: String, val paid: Double, val unpaid: Double)

    /** Last [limit] months of billing, oldest first. */
    fun getMonthlyRevenue(owner: String, limit: Int = 6): List<MonthlyRevenue> {
        val list = mutableListOf<MonthlyRevenue>()
        val db = readableDatabase
        db.rawQuery(
            "SELECT $COL_BILL_MONTH, " +
                "SUM(CASE WHEN LOWER($COL_BILL_STATUS) = 'paid' THEN $COL_BILL_TOTAL ELSE 0 END), " +
                "SUM(CASE WHEN LOWER($COL_BILL_STATUS) = 'paid' THEN 0 ELSE $COL_BILL_TOTAL END) " +
                "FROM $TABLE_BILLS WHERE $COL_OWNER = ? GROUP BY $COL_BILL_MONTH " +
                "ORDER BY $COL_BILL_MONTH DESC LIMIT ?",
            arrayOf(owner, limit.toString())
        ).use { c ->
            while (c.moveToNext()) {
                list.add(MonthlyRevenue(c.getString(0) ?: "", c.getDouble(1), c.getDouble(2)))
            }
        }
        return list.reversed()
    }

    data class ExpiringContract(val number: String, val roomNumber: String, val endDate: String, val daysLeft: Int)

    /** Contracts that end within [withinDays] days (already-expired ones have a negative daysLeft). */
    fun getExpiringContracts(owner: String, withinDays: Int = 30): List<ExpiringContract> {
        val list = mutableListOf<ExpiringContract>()
        val fmt = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).apply { isLenient = false }
        val today = java.util.Calendar.getInstance().apply {
            set(java.util.Calendar.HOUR_OF_DAY, 0); set(java.util.Calendar.MINUTE, 0)
            set(java.util.Calendar.SECOND, 0); set(java.util.Calendar.MILLISECOND, 0)
        }.timeInMillis
        val db = readableDatabase
        db.rawQuery(
            "SELECT c.$COL_CONTRACT_NUMBER, COALESCE(r.$COL_ROOM_NUMBER, '?'), c.$COL_CONTRACT_END " +
                "FROM $TABLE_CONTRACTS c LEFT JOIN $TABLE_ROOMS r ON c.$COL_CONTRACT_ROOM_ID = r.$COL_ID " +
                "WHERE c.$COL_OWNER = ?",
            arrayOf(owner)
        ).use { c ->
            while (c.moveToNext()) {
                val end = c.getString(2) ?: continue
                val endMillis = try { fmt.parse(end.trim())?.time } catch (e: Exception) { null } ?: continue
                val days = ((endMillis - today) / 86_400_000L).toInt()
                if (days <= withinDays) {
                    list.add(ExpiringContract(c.getString(0) ?: "", c.getString(1) ?: "?", end, days))
                }
            }
        }
        return list.sortedBy { it.daysLeft }
    }
}
