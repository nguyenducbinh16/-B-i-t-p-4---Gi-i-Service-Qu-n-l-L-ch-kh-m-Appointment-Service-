package com.medical.appointment.controller;

import com.medical.appointment.dto.AppointmentRequestDTO;
import com.medical.appointment.dto.AppointmentResponseDTO;
import com.medical.appointment.service.AppointmentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/appointments")
public class AppointmentController {

    private static final Logger logger = LoggerFactory.getLogger(AppointmentController.class);

    @Autowired
    private AppointmentService appointmentService;

    @Value("${server.port}")
    private String serverPort;

    /**
     * POST: Tạo lịch khám mới (Yêu cầu bài tập)
     * Kiểm tra Patient và Doctor tồn tại thông qua Eureka
     */
    @PostMapping
    public ResponseEntity<AppointmentResponseDTO> createAppointment(
            @RequestBody AppointmentRequestDTO requestDTO) {

        logger.info("📝 [PORT: {}] POST /api/v1/appointments - Tạo lịch khám mới", serverPort);
        logger.info("   Patient ID: {}, Doctor ID: {}",
                requestDTO.getPatientId(), requestDTO.getDoctorId());

        AppointmentResponseDTO createdAppointment = appointmentService.createAppointment(requestDTO);

        return ResponseEntity.status(HttpStatus.CREATED).body(createdAppointment);
    }

    /**
     * GET: Lấy tất cả lịch khám
     */
    @GetMapping
    public ResponseEntity<List<AppointmentResponseDTO>> getAllAppointments() {
        logger.info("📋 [PORT: {}] GET /api/v1/appointments - Lấy tất cả lịch khám", serverPort);
        List<AppointmentResponseDTO> appointments = appointmentService.getAllAppointments();
        return ResponseEntity.ok(appointments);
    }

    /**
     * GET: Lấy lịch khám theo ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<AppointmentResponseDTO> getAppointmentById(@PathVariable Long id) {
        logger.info("🔍 [PORT: {}] GET /api/v1/appointments/{} - Lấy lịch khám theo ID", serverPort, id);
        AppointmentResponseDTO appointment = appointmentService.getAppointmentById(id);
        return ResponseEntity.ok(appointment);
    }

    /**
     * GET: Lấy lịch khám theo bệnh nhân
     */
    @GetMapping("/patient/{patientId}")
    public ResponseEntity<List<AppointmentResponseDTO>> getAppointmentsByPatient(
            @PathVariable Long patientId) {
        logger.info("🔍 [PORT: {}] GET /api/v1/appointments/patient/{} - Lấy lịch khám của bệnh nhân",
                serverPort, patientId);
        List<AppointmentResponseDTO> appointments = appointmentService.getAppointmentsByPatient(patientId);
        return ResponseEntity.ok(appointments);
    }

    /**
     * GET: Lấy lịch khám theo bác sĩ
     */
    @GetMapping("/doctor/{doctorId}")
    public ResponseEntity<List<AppointmentResponseDTO>> getAppointmentsByDoctor(
            @PathVariable Long doctorId) {
        logger.info("🔍 [PORT: {}] GET /api/v1/appointments/doctor/{} - Lấy lịch khám của bác sĩ",
                serverPort, doctorId);
        List<AppointmentResponseDTO> appointments = appointmentService.getAppointmentsByDoctor(doctorId);
        return ResponseEntity.ok(appointments);
    }

    /**
     * PUT: Cập nhật trạng thái lịch khám
     */
    @PutMapping("/{id}/status")
    public ResponseEntity<AppointmentResponseDTO> updateAppointmentStatus(
            @PathVariable Long id,
            @RequestParam String status) {
        logger.info("✏️ [PORT: {}] PUT /api/v1/appointments/{}/status?status={} - Cập nhật trạng thái",
                serverPort, id, status);
        AppointmentResponseDTO updatedAppointment =
                appointmentService.updateAppointmentStatus(id, status);
        return ResponseEntity.ok(updatedAppointment);
    }
}