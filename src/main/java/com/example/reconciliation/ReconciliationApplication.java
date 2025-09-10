package com.example.reconciliation;

import com.example.reconciliation.engine.ReconciliationEngine;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class ReconciliationApplication implements CommandLineRunner {

	private static final Logger logger = LoggerFactory.getLogger(ReconciliationApplication.class);

	@Autowired
	private ReconciliationEngine reconciliationEngine;

	public static void main(String[] args) {
		System.setProperty("spring.profiles.active", "default");
		SpringApplication.run(ReconciliationApplication.class, args);
	}

	@Override
	public void run(String... args) throws Exception {
		if (args.length != 3) {
			logger.error("Usage: java -jar reconciliation-engine.jar <file1_path> <file2_path> <output_directory>");
			logger.error("Example: java -jar reconciliation-engine.jar data/file1.csv data/file2.csv output/");
			System.exit(1);
		}

		String file1Path = args[0];
		String file2Path = args[1];
		String outputDirectory = args[2];

		try {
			reconciliationEngine.executeReconciliation(file1Path, file2Path, outputDirectory);
			System.exit(0);
		} catch (Exception e) {
			logger.error("Application failed: {}", e.getMessage());
			System.exit(1);
		}
	}
}