package com.example.bt5;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.example.bt5.entity.Concert;
import com.example.bt5.entity.FanAccount;
import com.example.bt5.entity.TicketCategory;
import com.example.bt5.repository.ConcertRepository;
import com.example.bt5.repository.FanAccountRepository;
import com.example.bt5.repository.TicketCategoryRepository;

@SpringBootApplication
@EnableFeignClients
public class Bt5Application {
    public static void main(String[] args) {
        SpringApplication.run(Bt5Application.class, args);
    }

    @Bean
    CommandLineRunner seedData(FanAccountRepository fanAccountRepository,
                               TicketCategoryRepository ticketCategoryRepository,
                               ConcertRepository concertRepository,
                               PasswordEncoder passwordEncoder) {
        return args -> {
            if (fanAccountRepository.count() == 0) {
                fanAccountRepository.save(FanAccount.builder()
                        .email("fan1@example.com")
                        .password(passwordEncoder.encode("123456"))
                        .fullName("Lê Minh Fan")
                        .role("ROLE_FAN")
                        .build());
            }
            if (concertRepository.count() == 0) {
                Concert concert1 = concertRepository.save(Concert.builder()
                        .name("Summer Live 2026")
                        .showDate(LocalDate.now().plusDays(20))
                        .location("Hà Nội")
                        .build());
                Concert concert2 = concertRepository.save(Concert.builder()
                        .name("Acoustic Night")
                        .showDate(LocalDate.now().plusDays(45))
                        .location("TP. Hồ Chí Minh")
                        .build());

                ticketCategoryRepository.saveAll(List.of(
                        TicketCategory.builder().concert(concert1).name("VVIP").price(BigDecimal.valueOf(5000000)).remainingQuantity(10).build(),
                        TicketCategory.builder().concert(concert1).name("VIP").price(BigDecimal.valueOf(3000000)).remainingQuantity(20).build(),
                        TicketCategory.builder().concert(concert1).name("GA").price(BigDecimal.valueOf(1200000)).remainingQuantity(100).build(),
                        TicketCategory.builder().concert(concert2).name("VIP").price(BigDecimal.valueOf(2200000)).remainingQuantity(15).build(),
                        TicketCategory.builder().concert(concert2).name("GA").price(BigDecimal.valueOf(900000)).remainingQuantity(80).build()
                ));
            }
        };
    }
}
