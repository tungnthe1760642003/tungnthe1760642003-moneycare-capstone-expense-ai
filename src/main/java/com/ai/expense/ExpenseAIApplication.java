package com.ai.expense;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;

import java.util.TimeZone;

@SpringBootApplication
@EnableFeignClients
@ComponentScan(
    basePackages = {"com.ai.expense", "com.ai.shared.client"},
    excludeFilters = @ComponentScan.Filter(
        type = FilterType.REGEX,
        pattern = "com\\.ai\\.shared\\.config\\..*"
    )
)
public class ExpenseAIApplication {

	public static void main(String[] args) {
		SpringApplication.run(ExpenseAIApplication.class, args);
        System.out.println("✅ Timezone set to: " + TimeZone.getDefault().getID());
        System.out.println("✅ Now using OffsetDateTime with Vietnam timezone!");
	}

}
