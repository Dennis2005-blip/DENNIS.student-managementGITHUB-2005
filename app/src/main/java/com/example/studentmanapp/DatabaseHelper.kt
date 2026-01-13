package com.example.studentmanapp

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_VERSION = 1
        private const val DATABASE_NAME = "StudentDatabase"
        private const val TABLE_STUDENTS = "students"

        private const val KEY_ID = "id"
        private const val KEY_NAME = "name"
        private const val KEY_REG_NO = "registrationNumber"
        private const val KEY_COURSE = "course"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createTable = ("CREATE TABLE " + TABLE_STUDENTS + "("
                + KEY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + KEY_NAME + " TEXT,"
                + KEY_REG_NO + " TEXT,"
                + KEY_COURSE + " TEXT" + ")")
        db.execSQL(createTable)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_STUDENTS")
        onCreate(db)
    }

    // Function to add a student to the database
    fun addStudent(student: Student): Long {
        val db = this.writableDatabase
        val contentValues = ContentValues().apply {
            put(KEY_NAME, student.name)
            put(KEY_REG_NO, student.registrationNumber)
            put(KEY_COURSE, student.course)
        }
        val success = db.insert(TABLE_STUDENTS, null, contentValues)
        db.close()
        return success
    }

    // Function to view all students from the database
    fun getAllStudents(): List<Student> {
        val studentList = mutableListOf<Student>()
        val selectQuery = "SELECT  * FROM $TABLE_STUDENTS"
        val db = this.readableDatabase
        var cursor: Cursor? = null
        try {
            cursor = db.rawQuery(selectQuery, null)
            if (cursor.moveToFirst()) {
                do {
                    val student = Student(
                        id = cursor.getLong(cursor.getColumnIndexOrThrow(KEY_ID)),
                        name = cursor.getString(cursor.getColumnIndexOrThrow(KEY_NAME)),
                        registrationNumber = cursor.getString(cursor.getColumnIndexOrThrow(KEY_REG_NO)),
                        course = cursor.getString(cursor.getColumnIndexOrThrow(KEY_COURSE))
                    )
                    studentList.add(student)
                } while (cursor.moveToNext())
            }
        } finally {
            cursor?.close()
            db.close()
        }
        return studentList
    }

    // Function to update a student's details
    fun updateStudent(student: Student): Int {
        val db = this.writableDatabase
        val contentValues = ContentValues().apply {
            put(KEY_NAME, student.name)
            put(KEY_REG_NO, student.registrationNumber)
            put(KEY_COURSE, student.course)
        }
        val success = db.update(
            TABLE_STUDENTS,
            contentValues,
            "$KEY_ID = ?",
            arrayOf(student.id.toString())
        )
        db.close()
        return success
    }

    // Function to delete a student from the database
    fun deleteStudent(student: Student): Int {
        val db = this.writableDatabase
        val success = db.delete(
            TABLE_STUDENTS,
            "$KEY_ID = ?",
            arrayOf(student.id.toString())
        )
        db.close()
        return success
    }
}
