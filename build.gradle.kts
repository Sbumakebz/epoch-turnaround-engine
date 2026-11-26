plugins {
	java
	id("org.springframework.boot") version "4.0.10"
	id("io.spring.dependency-management") version "1.1.7"
}

group = "com.turnaround.epoch"
version = "0.0.1-SNAPSHOT"

java {
	toolchain {
		languageVersion = JavaLanguageVersion.of(25)
	}
}

repositories {
	mavenCentral()
}

dependencies {
	compileOnly ("org.projectlombok:lombok:1.18.48")
	annotationProcessor ("org.projectlombok:lombok:1.18.48")
	implementation("org.springframework.boot:spring-boot-starter-data-jdbc")
	implementation("org.springframework.boot:spring-boot-starter-flyway")
	implementation("org.springframework.boot:spring-boot-starter-kafka")
	implementation("org.springframework.boot:spring-boot-starter-webmvc")
	implementation("org.apache.kafka:kafka-streams")
	implementation("org.flywaydb:flyway-database-postgresql")
	implementation ("org.springframework.boot:spring-boot-starter-actuator")
	implementation ("jakarta.persistence:jakarta.persistence-api:3.2.0")
	implementation ("org.springframework.boot:spring-boot-starter-data-jpa")
	runtimeOnly("org.postgresql:postgresql")
	testImplementation("org.springframework.boot:spring-boot-starter-data-jdbc-test")
	testImplementation("org.springframework.boot:spring-boot-starter-flyway-test")
	testImplementation("org.springframework.boot:spring-boot-starter-kafka-test")
	testImplementation("org.springframework.boot:spring-boot-starter-webmvc-test")
	testRuntimeOnly("org.junit.platform:junit-platform-launcher")
	testImplementation("org.junit.jupiter:junit-jupiter:5.11.3")
	testImplementation("org.mockito:mockito-junit-jupiter:5.14.2")
	testCompileOnly ("org.projectlombok:lombok:1.18.48")
	testAnnotationProcessor ("org.projectlombok:lombok:1.18.48")
}

tasks.withType<Test> {
	useJUnitPlatform()
}
