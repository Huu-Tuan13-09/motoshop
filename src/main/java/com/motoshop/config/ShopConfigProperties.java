package com.motoshop.config;

import com.motoshop.pattern.creational.singleton.ShopConfig;
import jakarta.annotation.PostConstruct;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Nap cau hinh tu application.properties (prefix motoshop.config) vao Singleton ShopConfig.
 */
@Component
@ConfigurationProperties(prefix = "motoshop.config")
public class ShopConfigProperties {

    private BigDecimal vatRate;
    private BigDecimal depositPercent;
    private BigDecimal defaultInterestRate;
    private Map<String, BigDecimal> registrationFeeByProvince = new LinkedHashMap<>();

    @PostConstruct
    public void syncToSingleton() {
        ShopConfig.getInstance().configure(
                vatRate,
                depositPercent,
                defaultInterestRate,
                registrationFeeByProvince
        );
    }

    public BigDecimal getVatRate() {
        return vatRate;
    }

    public void setVatRate(BigDecimal vatRate) {
        this.vatRate = vatRate;
    }

    public BigDecimal getDepositPercent() {
        return depositPercent;
    }

    public void setDepositPercent(BigDecimal depositPercent) {
        this.depositPercent = depositPercent;
    }

    public BigDecimal getDefaultInterestRate() {
        return defaultInterestRate;
    }

    public void setDefaultInterestRate(BigDecimal defaultInterestRate) {
        this.defaultInterestRate = defaultInterestRate;
    }

    public Map<String, BigDecimal> getRegistrationFeeByProvince() {
        return registrationFeeByProvince;
    }

    public void setRegistrationFeeByProvince(Map<String, BigDecimal> registrationFeeByProvince) {
        this.registrationFeeByProvince = registrationFeeByProvince;
    }
}
