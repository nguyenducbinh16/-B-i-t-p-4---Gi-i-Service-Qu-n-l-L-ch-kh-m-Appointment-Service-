package com.medical.appointment.service;

import com.medical.appointment.dto.DoctorDTO;
import com.medical.appointment.dto.PatientDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

@Service
public class ServiceClient {

    private static final Logger logger = LoggerFactory.getLogger(ServiceClient.class);

    @Autowired
    private RestTemplate restTemplate;

    /**
     * Kiểm tra bệnh nhân có tồn tại không
     * Sử dụng RestTemplate với LoadBalanced để gọi qua Eureka
     */
    public PatientDTO checkPatientExists(Long patientId) {
        try {
            // Sử dụng tên service thay vì URL cứng
            String url = "http://PATIENT-SERVICE/api/v1/patients/" + patientId;
            logger.info("🔍 Kiểm tra bệnh nhân: {}", url);

            PatientDTO patient = restTemplate.getForObject(url, PatientDTO.class);

            if (patient != null) {
                logger.info("✅ Bệnh nhân tồn tại: {} - {}", patient.getId(), patient.getFullName());
                return patient;
            } else {
                throw new RuntimeException("Không tìm thấy bệnh nhân với ID: " + patientId);
            }

        } catch (RestClientException e) {
            logger.error("❌ Lỗi khi kiểm tra bệnh nhân: {}", e.getMessage());
            throw new RuntimeException("Không thể kết nối đến Patient Service: " + e.getMessage());
        }
    }

    /**
     * Kiểm tra bác sĩ có tồn tại không
     * Sử dụng RestTemplate với LoadBalanced để gọi qua Eureka
     */
    public DoctorDTO checkDoctorExists(Long doctorId) {
        try {
            // Sử dụng tên service thay vì URL cứng
            String url = "http://DOCTOR-SERVICE/api/v1/doctors/" + doctorId;
            logger.info("🔍 Kiểm tra bác sĩ: {}", url);

            DoctorDTO doctor = restTemplate.getForObject(url, DoctorDTO.class);

            if (doctor != null) {
                logger.info("✅ Bác sĩ tồn tại: {} - {}", doctor.getId(), doctor.getName());

                // Kiểm tra bác sĩ có đang làm việc không
                if (doctor.getStatus() != null && !doctor.getStatus()) {
                    throw new RuntimeException("Bác sĩ hiện đang nghỉ phép: " + doctor.getName());
                }

                return doctor;
            } else {
                throw new RuntimeException("Không tìm thấy bác sĩ với ID: " + doctorId);
            }

        } catch (RestClientException e) {
            logger.error("❌ Lỗi khi kiểm tra bác sĩ: {}", e.getMessage());
            throw new RuntimeException("Không thể kết nối đến Doctor Service: " + e.getMessage());
        }
    }
}