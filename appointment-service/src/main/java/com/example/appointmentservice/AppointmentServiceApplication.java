package com.medical.appointment;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableDiscoveryClient  // 👈 THÊM ANNOTATION NÀY
public class AppointmentServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(AppointmentServiceApplication.class, args);

        System.out.println("========================================");
        System.out.println("📋 APPOINTMENT SERVICE");
        System.out.println("✅ Đã khởi động thành công!");
        System.out.println("📌 Port: 8083");
        System.out.println("========================================");
        System.out.println("📋 API Endpoints:");
        System.out.println("  ✅ POST   /api/v1/appointments");
        System.out.println("  ✅ GET    /api/v1/appointments");
        System.out.println("  ✅ GET    /api/v1/appointments/{id}");
        System.out.println("  ✅ GET    /api/v1/appointments/patient/{patientId}");
        System.out.println("  ✅ GET    /api/v1/appointments/doctor/{doctorId}");
        System.out.println("  ✅ PUT    /api/v1/appointments/{id}/status");
        System.out.println("========================================");
    }
}