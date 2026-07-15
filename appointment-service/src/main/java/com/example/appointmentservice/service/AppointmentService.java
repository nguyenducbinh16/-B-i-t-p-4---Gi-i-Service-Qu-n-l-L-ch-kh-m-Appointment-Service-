package com.medical.appointment.service;

import com.medical.appointment.dto.AppointmentRequestDTO;
import com.medical.appointment.dto.AppointmentResponseDTO;
import com.medical.appointment.dto.DoctorDTO;
import com.medical.appointment.dto.PatientDTO;
import com.medical.appointment.model.Appointment;
import com.medical.appointment.repository.AppointmentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AppointmentService {

    private static final Logger logger = LoggerFactory.getLogger(AppointmentService.class);

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private ServiceClient serviceClient;

    /**
     * Tạo lịch khám mới - CÓ KIỂM TRA PATIENT VÀ DOCTOR
     */
    public AppointmentResponseDTO createAppointment(AppointmentRequestDTO requestDTO) {
        logger.info("📝 Tạo lịch khám mới");
        logger.info("   Patient ID: {}, Doctor ID: {}", requestDTO.getPatientId(), requestDTO.getDoctorId());

        // ===== BƯỚC 1: Kiểm tra bệnh nhân tồn tại =====
        PatientDTO patient = serviceClient.checkPatientExists(requestDTO.getPatientId());
        logger.info("✅ Kiểm tra bệnh nhân thành công: {}", patient.getFullName());

        // ===== BƯỚC 2: Kiểm tra bác sĩ tồn tại =====
        DoctorDTO doctor = serviceClient.checkDoctorExists(requestDTO.getDoctorId());
        logger.info("✅ Kiểm tra bác sĩ thành công: {}", doctor.getName());

        // ===== BƯỚC 3: Kiểm tra lịch khám trùng =====
        boolean exists = appointmentRepository.existsByDoctorIdAndAppointmentDate(
                requestDTO.getDoctorId(), requestDTO.getAppointmentDate());

        if (exists) {
            throw new RuntimeException("Bác sĩ đã có lịch hẹn vào thời gian này!");
        }

        // ===== BƯỚC 4: Lưu lịch khám =====
        Appointment appointment = new Appointment(
                requestDTO.getPatientId(),
                requestDTO.getDoctorId(),
                requestDTO.getAppointmentDate(),
                requestDTO.getReason()
        );

        Appointment savedAppointment = appointmentRepository.save(appointment);
        logger.info("✅ Đã tạo lịch khám với ID: {}", savedAppointment.getId());

        return AppointmentResponseDTO.fromEntity(savedAppointment);
    }

    /**
     * Lấy tất cả lịch khám
     */
    public List<AppointmentResponseDTO> getAllAppointments() {
        logger.info("📋 Lấy tất cả lịch khám");
        List<Appointment> appointments = appointmentRepository.findAll();
        return appointments.stream()
                .map(AppointmentResponseDTO::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Lấy lịch khám theo ID
     */
    public AppointmentResponseDTO getAppointmentById(Long id) {
        logger.info("🔍 Lấy lịch khám với ID: {}", id);
        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy lịch khám với ID: " + id));
        return AppointmentResponseDTO.fromEntity(appointment);
    }

    /**
     * Lấy lịch khám theo bệnh nhân
     */
    public List<AppointmentResponseDTO> getAppointmentsByPatient(Long patientId) {
        logger.info("🔍 Lấy lịch khám của bệnh nhân ID: {}", patientId);
        List<Appointment> appointments = appointmentRepository.findByPatientId(patientId);
        return appointments.stream()
                .map(AppointmentResponseDTO::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Lấy lịch khám theo bác sĩ
     */
    public List<AppointmentResponseDTO> getAppointmentsByDoctor(Long doctorId) {
        logger.info("🔍 Lấy lịch khám của bác sĩ ID: {}", doctorId);
        List<Appointment> appointments = appointmentRepository.findByDoctorId(doctorId);
        return appointments.stream()
                .map(AppointmentResponseDTO::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Cập nhật trạng thái lịch khám
     */
    public AppointmentResponseDTO updateAppointmentStatus(Long id, String status) {
        logger.info("✏️ Cập nhật trạng thái lịch khám ID: {} -> {}", id, status);

        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy lịch khám với ID: " + id));

        // Kiểm tra trạng thái hợp lệ
        if (!isValidStatus(status)) {
            throw new RuntimeException("Trạng thái không hợp lệ: " + status +
                    ". Các trạng thái hợp lệ: PENDING, CONFIRMED, CANCELLED, COMPLETED");
        }

        appointment.setStatus(status);
        appointment.setUpdatedAt(LocalDateTime.now());

        Appointment updatedAppointment = appointmentRepository.save(appointment);
        logger.info("✅ Đã cập nhật trạng thái lịch khám ID: {}", updatedAppointment.getId());

        return AppointmentResponseDTO.fromEntity(updatedAppointment);
    }

    /**
     * Kiểm tra trạng thái hợp lệ
     */
    private boolean isValidStatus(String status) {
        return status != null &&
                (status.equals("PENDING") ||
                        status.equals("CONFIRMED") ||
                        status.equals("CANCELLED") ||
                        status.equals("COMPLETED"));
    }
}