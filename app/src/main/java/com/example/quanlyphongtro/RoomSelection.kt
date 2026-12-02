package com.example.quanlyphongtro

import android.app.Activity
import android.app.AlertDialog
import android.widget.Toast

object RoomSelection {
    fun choose(activity: Activity, db: RoomDbHelper, owner: String, callback: (Long) -> Unit) {
        val ids = mutableListOf<Long>()
        val labels = mutableListOf<String>()
        db.getRooms(owner).use { cursor ->
            while (cursor.moveToNext()) {
                ids.add(cursor.getLong(cursor.getColumnIndexOrThrow(RoomDbHelper.COL_ID)))
                labels.add(cursor.getString(cursor.getColumnIndexOrThrow(RoomDbHelper.COL_ROOM_NUMBER)))
            }
        }
        if (ids.isEmpty()) {
            Toast.makeText(activity, "Vui lòng tạo phòng trước", Toast.LENGTH_LONG).show()
            return
        }
        AlertDialog.Builder(activity).setTitle("Chọn phòng")
            .setItems(labels.toTypedArray()) { _, which -> callback(ids[which]) }
            .setNegativeButton("Hủy", null).show()
    }
}
