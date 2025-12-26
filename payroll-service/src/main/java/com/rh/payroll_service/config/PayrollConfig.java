package com.rh.payroll_service.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;

@Configuration
@ConfigurationProperties(prefix = "app.payroll")
@Data
public class PayrollConfig {
    
    private BigDecimal taxRate = new BigDecimal("0.20"); // 20% IR
    private BigDecimal socialCharges = new BigDecimal("0.15"); // 15% charges sociales
    private BigDecimal cnssRate = new BigDecimal("0.0448"); // 4.48% CNSS
    private BigDecimal amoRate = new BigDecimal("0.0226"); // 2.26% AMO
    private BigDecimal irBareme1 = new BigDecimal("30000"); // Barème IR
    private BigDecimal irBareme2 = new BigDecimal("50000");
    private BigDecimal irBareme3 = new BigDecimal("60000");
    private BigDecimal irBareme4 = new BigDecimal("80000");
    private BigDecimal irBareme5 = new BigDecimal("180000");
    private BigDecimal irTaux1 = new BigDecimal("0.00"); // 0%
    private BigDecimal irTaux2 = new BigDecimal("0.10"); // 10%
    private BigDecimal irTaux3 = new BigDecimal("0.20"); // 20%
    private BigDecimal irTaux4 = new BigDecimal("0.30"); // 30%
    private BigDecimal irTaux5 = new BigDecimal("0.34"); // 34%
    private BigDecimal irTaux6 = new BigDecimal("0.38"); // 38%
}
