package com.codehck.BooksWave;

import com.codehck.BooksWave.PluginSystem.Inplim.FeeCalculationLoader;
import com.codehck.BooksWave.PluginSystem.Inplim.PluginLoader;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing(auditorAwareRef = "httpSessionAuditorAware")
public class BooksWaveApplication {

	public static void main(String[] args) {
		PluginLoader.loadPlugins();
		FeeCalculationLoader.LoadCalculator();
        SpringApplication.run(BooksWaveApplication.class, args);
	}
}
/*
            throw new IllegalStateException("[Critical Business Error] FEE Calculation Failed, Invalid Transaction State. Exiting to Prevent Business Logic Violations.\n"+dto.toString());
            Added from Transaction Service to stop system from generating invalid Transactions with fee records.
 */