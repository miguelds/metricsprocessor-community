package net.migueldiez.sensestack.metricsprocessor;

import net.migueldiez.sensestack.metricsprocessor.MetricsprocessorApplication;
import org.springframework.boot.SpringApplication;

public class TestMetricsprocessorApplication {

	public static void main(String[] args) {
		SpringApplication.from(MetricsprocessorApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
