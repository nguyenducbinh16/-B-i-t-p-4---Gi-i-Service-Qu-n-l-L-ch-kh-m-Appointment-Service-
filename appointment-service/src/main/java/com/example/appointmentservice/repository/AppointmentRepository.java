package com.medical.appointment.repository;

import com.medical.appointment.model.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    // Tìm lịch khám theo bệnh nhân
    List<Appointment> findByPatientId(Long patientId);

    // Tìm lịch khám theo bác sĩ
    List<Appointment> findByDoctorId(Long doctorId);

    // Tìm lịch khám theo trạng thái
    List<Appointment> findByStatus(String status);

    // Tìm lịch khám theo bác sĩ và ngày
    List<Appointment> findByDoctorIdAndAppointmentDateBetween(
            Long doctorId, LocalDateTime start, LocalDateTime end);

    // Tìm lịch khám theo bệnh nhân và trạng thái
    List<Appointment> findByPatientIdAndStatus(Long patientId, String status);

    // Kiểm tra lịch khám trùng
    boolean existsByDoctorIdAndAppointmentDate(Long doctorId, LocalDateTime appointmentDate);
}