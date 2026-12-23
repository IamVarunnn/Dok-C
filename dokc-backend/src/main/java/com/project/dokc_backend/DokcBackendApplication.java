package com.project.dokc_backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class DokcBackendApplication {

	public static void main(String[] args) {

		System.out.println(
				"JVM Timezone: " +
						java.util.TimeZone.getDefault().getID()
		);

		SpringApplication.run(DokcBackendApplication.class, args);
	}

}
