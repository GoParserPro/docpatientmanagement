package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface MedicalDao {

    // --- Patient Queries ---
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPatient(patient: Patient): Long

    @Query("SELECT * FROM patients WHERE email = :email LIMIT 1")
    suspend fun getPatientByEmailSync(email: String): Patient?

    @Query("SELECT * FROM patients WHERE id = :id LIMIT 1")
    fun getPatientById(id: Int): Flow<Patient?>

    @Query("SELECT * FROM patients WHERE id = :id LIMIT 1")
    suspend fun getPatientByIdSync(id: Int): Patient?


    // --- Doctor Queries ---
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDoctor(doctor: Doctor): Long

    @Query("SELECT * FROM doctors WHERE email = :email LIMIT 1")
    suspend fun getDoctorByEmailSync(email: String): Doctor?

    @Query("SELECT * FROM doctors ORDER BY name ASC")
    fun getAllDoctors(): Flow<List<Doctor>>

    @Query("SELECT * FROM doctors WHERE id = :id LIMIT 1")
    suspend fun getDoctorByIdSync(id: Int): Doctor?


    // --- Appointment Queries ---
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAppointment(appointment: Appointment): Long

    @Update
    suspend fun updateAppointment(appointment: Appointment)

    @Query("SELECT * FROM appointments WHERE patientId = :patientId ORDER BY dateCreated DESC")
    fun getAppointmentsForPatient(patientId: Int): Flow<List<Appointment>>

    @Query("SELECT * FROM appointments WHERE doctorId = :doctorId ORDER BY dateCreated DESC")
    fun getAppointmentsForDoctor(doctorId: Int): Flow<List<Appointment>>

    @Query("SELECT * FROM appointments WHERE id = :id LIMIT 1")
    suspend fun getAppointmentByIdSync(id: Int): Appointment?

    @Query("SELECT * FROM appointments WHERE doctorId = :doctorId AND status = :status ORDER BY dateCreated DESC")
    fun getAppointmentsForDoctorAndStatus(doctorId: Int, status: String): Flow<List<Appointment>>


    // --- Treatment Records Queries ---
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTreatmentRecord(record: TreatmentRecord): Long

    @Query("SELECT * FROM treatment_records WHERE patientId = :patientId ORDER BY treatmentDate DESC")
    fun getTreatmentRecordsForPatient(patientId: Int): Flow<List<TreatmentRecord>>

    @Query("SELECT * FROM treatment_records WHERE doctorId = :doctorId ORDER BY treatmentDate DESC")
    fun getTreatmentRecordsForDoctor(doctorId: Int): Flow<List<TreatmentRecord>>

    @Query("SELECT * FROM treatment_records ORDER BY treatmentDate DESC")
    fun getAllTreatmentRecords(): Flow<List<TreatmentRecord>>


    // --- Bill Queries ---
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBill(bill: Bill): Long

    @Update
    suspend fun updateBill(bill: Bill)

    @Query("SELECT * FROM bills WHERE patientId = :patientId ORDER BY id DESC")
    fun getBillsForPatient(patientId: Int): Flow<List<Bill>>

    @Query("SELECT * FROM bills WHERE appointmentId = :appointmentId LIMIT 1")
    fun getBillForAppointment(appointmentId: Int): Flow<Bill?>

    @Query("SELECT * FROM bills WHERE appointmentId = :appointmentId LIMIT 1")
    suspend fun getBillForAppointmentSync(appointmentId: Int): Bill?
}
