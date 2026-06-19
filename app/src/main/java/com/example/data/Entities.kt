package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "patients")
data class Patient(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val email: String,
    val phone: String,
    val age: Int,
    val gender: String,
    val bloodGroup: String
)

@Entity(tableName = "doctors")
data class Doctor(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val specialization: String,
    val experience: String,
    val phone: String,
    val email: String
)

@Entity(tableName = "appointments")
data class Appointment(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val patientId: Int,
    val patientName: String,
    val doctorId: Int,
    val doctorName: String,
    val dateTime: String,
    val symptoms: String,
    val status: String = "Pending", // "Pending", "Approved", "Rejected", "Completed"
    val dateCreated: Long = System.currentTimeMillis()
)

@Entity(tableName = "treatment_records")
data class TreatmentRecord(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val appointmentId: Int,
    val patientId: Int,
    val patientName: String,
    val doctorId: Int,
    val doctorName: String,
    val disease: String,
    val prescription: String,
    val progress: String,
    val treatmentDate: Long = System.currentTimeMillis()
)

@Entity(tableName = "bills")
data class Bill(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val appointmentId: Int,
    val patientId: Int,
    val patientName: String,
    val doctorId: Int,
    val doctorName: String,
    val consultationFee: Double = 0.0,
    val medicineFee: Double = 0.0,
    val otherCharges: Double = 0.0,
    val totalAmount: Double = 0.0,
    val isPaid: Boolean = false,
    val paymentDate: String = ""
)
