/*
 * Copyright 2012-2026 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package dev.megascus.samples.jsf.petclinic.system;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.context.Initialized;
import jakarta.enterprise.event.Observes;
import javax.sql.DataSource;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.sql.Connection;
import java.sql.Statement;
import java.util.logging.Logger;

/**
 * Database initialization on application startup.
 * Executes SQL scripts from resources to set up schema and data.
 */
@ApplicationScoped
public class DatabaseInitializer {

	private static final Logger logger = Logger.getLogger(DatabaseInitializer.class.getName());

	@Resource(lookup = "java:jboss/datasources/PetclinicDS")
	private DataSource dataSource;

	public void onStartup(@Observes @Initialized(ApplicationScoped.class) Object init) {
		initialize();
	}

	private void initialize() {
		logger.info("Initializing database...");
		try {
			executeSqlScript("/db/h2/schema.sql");
			executeSqlScript("/db/h2/data.sql");
			logger.info("Database initialized successfully");
		} catch (Exception e) {
			logger.severe("Failed to initialize database: " + e.getMessage());
			throw new RuntimeException("Database initialization failed", e);
		}
	}

	private void executeSqlScript(String scriptPath) throws Exception {
		logger.info("Executing SQL script: " + scriptPath);

		try (InputStream is = getClass().getResourceAsStream(scriptPath)) {
			if (is == null) {
				throw new RuntimeException("SQL script not found: " + scriptPath);
			}

			try (BufferedReader reader = new BufferedReader(new InputStreamReader(is));
				 Connection conn = dataSource.getConnection();
				 Statement stmt = conn.createStatement()) {

				StringBuilder sql = new StringBuilder();
				String line;
				while ((line = reader.readLine()) != null) {
					line = line.trim();
					// Skip comments and empty lines
					if (line.isEmpty() || line.startsWith("--")) {
						continue;
					}
					sql.append(line).append(" ");
					// Execute statement when semicolon is found
					if (line.endsWith(";")) {
						String sqlStatement = sql.toString().trim();
						if (!sqlStatement.isEmpty()) {
							stmt.execute(sqlStatement);
						}
						sql.setLength(0);
					}
				}
			}
		}
	}

}
