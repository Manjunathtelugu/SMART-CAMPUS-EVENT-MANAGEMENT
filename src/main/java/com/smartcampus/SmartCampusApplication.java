package com.smartcampus;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class SmartCampusApplication {

	public static void main(String[] args) {
		SpringApplication.run(SmartCampusApplication.class, args);
	}

	@EventListener({ApplicationReadyEvent.class})
	public void applicationReadyEvent() {
		try {
			String os = System.getProperty("os.name").toLowerCase();
			if (os.contains("win")) {
				Runtime.getRuntime().exec("cmd /c start http://localhost:8081");
			} else if (os.contains("mac")) {
				Runtime.getRuntime().exec("open http://localhost:8081");
			} else {
				Runtime.getRuntime().exec("xdg-open http://localhost:8081");
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

}
