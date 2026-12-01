package com.chubb.claims.config;

import com.chubb.claims.api.dto.CreateClaimRequest;
import com.chubb.claims.domain.ClaimType;
import com.chubb.claims.repository.ClaimRepository;
import com.chubb.claims.service.ClaimService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.math.BigDecimal;
import java.time.LocalDate;

@Configuration
public class DemoDataInitializer {
    @Bean
    CommandLineRunner seedDemoClaims(ClaimRepository repository, ClaimService service) {
        return args -> {
            if (repository.count() == 0) {
                service.create(new CreateClaimRequest(1001L, ClaimType.MOTOR, "SG", "SGD",
                        LocalDate.now().minusDays(3), "Vehicle collision at a junction", new BigDecimal("8500.00")));
                service.create(new CreateClaimRequest(1002L, ClaimType.PROPERTY, "MY", "MYR",
                        LocalDate.now().minusDays(5), "Water damage to residential property", new BigDecimal("12000.00")));
                service.create(new CreateClaimRequest(1003L, ClaimType.MOTOR, "HK", "HKD",
                        LocalDate.now().minusDays(1), "Minor damage to rear bumper", new BigDecimal("3200.00")));
            }
        };
    }
}
