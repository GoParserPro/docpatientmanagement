package com.example.data

import kotlinx.coroutines.flow.Flow

class MedicalRepository(private val dao: MedicalDao) {

    // --- Patient ---
    suspend fun insertPatient(patient: Patient): Long = dao.insertPatient(patient)
    suspend fun getPatientByEmailSync(email: String): Patient? = dao.getPatientByEmailSync(email)
    fun getPatientById(id: Int): Flow<Patient?> = dao.getPatientById(id)
    suspend fun getPatientByIdSync(id: Int): Patient? = dao.getPatientByIdSync(id)

    // --- Doctor ---
    val allDoctors: Flow<List<Doctor>> = dao.getAllDoctors()
    suspend fun insertDoctor(doctor: Doctor): Long = dao.insertDoctor(doctor)
    suspend fun getDoctorByEmailSync(email: String): Doctor? = dao.getDoctorByEmailSync(email)
    suspend fun getDoctorByIdSync(id: Int): Doctor? = dao.getDoctorByIdSync(id)

    // --- Appointment ---
    suspend fun insertAppointment(appointment: Appointment): Long = dao.insertAppointment(appointment)
    suspend fun updateAppointment(appointment: Appointment) = dao.updateAppointment(appointment)
    fun getAppointmentsForPatient(patientId: Int): Flow<List<Appointment>> = dao.getAppointmentsForPatient(patientId)
    fun getAppointmentsForDoctor(doctorId: Int): Flow<List<Appointment>> = dao.getAppointmentsForDoctor(doctorId)
    suspend fun getAppointmentByIdSync(id: Int): Appointment? = dao.getAppointmentByIdSync(id)
    fun getAppointmentsForDoctorAndStatus(doctorId: Int, status: String): Flow<List<Appointment>> = 
        dao.getAppointmentsForDoctorAndStatus(doctorId, status)

    // --- Treatment Records ---
    suspend fun insertTreatmentRecord(record: TreatmentRecord): Long = dao.insertTreatmentRecord(record)
    fun getTreatmentRecordsForPatient(patientId: Int): Flow<List<TreatmentRecord>> = dao.getTreatmentRecordsForPatient(patientId)
    fun getTreatmentRecordsForDoctor(doctorId: Int): Flow<List<TreatmentRecord>> = dao.getTreatmentRecordsForDoctor(doctorId)
    fun getAllTreatmentRecords(): Flow<List<TreatmentRecord>> = dao.getAllTreatmentRecords()

    // --- Bill ---
    suspend fun insertBill(bill: Bill): Long = dao.insertBill(bill)
    suspend fun updateBill(bill: Bill) = dao.updateBill(bill)
    fun getBillsForPatient(patientId: Int): Flow<List<Bill>> = dao.getBillsForPatient(patientId)
    fun getBillForAppointment(appointmentId: Int): Flow<Bill?> = dao.getBillForAppointment(appointmentId)
    suspend fun getBillForAppointmentSync(appointmentId: Int): Bill? = dao.getBillForAppointmentSync(appointmentId)
}
