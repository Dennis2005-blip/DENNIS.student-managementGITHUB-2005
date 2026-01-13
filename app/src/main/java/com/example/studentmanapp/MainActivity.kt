package com.example.studentmanapp

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MainActivity : AppCompatActivity() {

    private lateinit var etName: EditText
    private lateinit var etRegNo: EditText
    private lateinit var etCourse: EditText
    private lateinit var btnAdd: Button
    private lateinit var btnUpdate: Button
    private lateinit var btnDelete: Button
    private lateinit var btnView: Button
    private lateinit var recyclerView: RecyclerView

    private lateinit var databaseHelper: DatabaseHelper
    private lateinit var studentAdapter: StudentAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        initViews()
        databaseHelper = DatabaseHelper(this)
        setupRecyclerView()

        btnAdd.setOnClickListener {
            addStudent()
        }

        btnUpdate.setOnClickListener {
            updateStudent()
        }

        btnDelete.setOnClickListener {
            deleteStudent()
        }

        btnView.setOnClickListener {
            viewStudents()
        }
    }

    private fun initViews() {
        etName = findViewById(R.id.etName)
        etRegNo = findViewById(R.id.etRegNo)
        etCourse = findViewById(R.id.etCourse)
        btnAdd = findViewById(R.id.btnAdd)
        btnUpdate = findViewById(R.id.btnUpdate)
        btnDelete = findViewById(R.id.btnDelete)
        btnView = findViewById(R.id.btnView)
        recyclerView = findViewById(R.id.recyclerView)
    }

    private fun setupRecyclerView() {
        recyclerView.layoutManager = LinearLayoutManager(this)
        studentAdapter = StudentAdapter(emptyList())
        recyclerView.adapter = studentAdapter
    }

    private fun addStudent() {
        val name = etName.text.toString()
        val regNo = etRegNo.text.toString()
        val course = etCourse.text.toString()

        if (name.isNotEmpty() && regNo.isNotEmpty() && course.isNotEmpty()) {
            val student = Student(name = name, registrationNumber = regNo, course = course)
            val status = databaseHelper.addStudent(student)
            if (status > -1) {
                Toast.makeText(this, "Student Added", Toast.LENGTH_SHORT).show()
                clearTextFields()
                viewStudents()
            } else {
                Toast.makeText(this, "Failed to add student", Toast.LENGTH_SHORT).show()
            }
        } else {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
        }
    }

    private fun updateStudent() {
        val name = etName.text.toString()
        val regNo = etRegNo.text.toString()
        val course = etCourse.text.toString()

        if (name.isNotEmpty() && regNo.isNotEmpty() && course.isNotEmpty()) {
            // For simplicity, we assume the user has selected a student whose details are in the EditTexts
            // and we use the registration number to find the student to update.
            val students = databaseHelper.getAllStudents()
            val studentToUpdate = students.find { it.registrationNumber == regNo }

            if (studentToUpdate != null) {
                val updatedStudent = studentToUpdate.copy(name = name, course = course)
                val status = databaseHelper.updateStudent(updatedStudent)
                if (status > 0) {
                    Toast.makeText(this, "Student Updated", Toast.LENGTH_SHORT).show()
                    clearTextFields()
                    viewStudents()
                } else {
                    Toast.makeText(this, "Failed to update student", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(this, "No student found with this registration number", Toast.LENGTH_SHORT).show()
            }
        } else {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
        }
    }

    private fun deleteStudent() {
        val regNo = etRegNo.text.toString()
        if (regNo.isNotEmpty()) {
            val students = databaseHelper.getAllStudents()
            val studentToDelete = students.find { it.registrationNumber == regNo }

            if (studentToDelete != null) {
                val status = databaseHelper.deleteStudent(studentToDelete)
                if (status > 0) {
                    Toast.makeText(this, "Student Deleted", Toast.LENGTH_SHORT).show()
                    clearTextFields()
                    viewStudents()
                } else {
                    Toast.makeText(this, "Failed to delete student", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(this, "No student found with this registration number", Toast.LENGTH_SHORT).show()
            }
        } else {
            Toast.makeText(this, "Please enter registration number to delete", Toast.LENGTH_SHORT).show()
        }
    }

    private fun viewStudents() {
        val studentList = databaseHelper.getAllStudents()
        studentAdapter.updateData(studentList)
    }

    private fun clearTextFields() {
        etName.text.clear()
        etRegNo.text.clear()
        etCourse.text.clear()
    }
}
