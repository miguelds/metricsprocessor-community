package net.migueldiez.sensestack.metricsprocessor;

import net.migueldiez.sensestack.metricsprocessor.MetricsprocessorApplication;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest(
		classes = MetricsprocessorApplication.class,
		webEnvironment = SpringBootTest.WebEnvironment.NONE
)
@ActiveProfiles("test")
@Import(TestcontainersConfiguration.class)
class MetricsprocessorApplicationTests {

	@Test
	void contextLoads() {
	}

}
