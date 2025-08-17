package ru.itmentor.spring.boot_security.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.awt.Desktop;
import java.net.URI;

@SpringBootApplication
public class SpringBootSecurityDemoApplication extends SpringBootServletInitializer {

	public static void main(String[] args) {
		BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
		String rawPassword = "admin";
		String encodedPassword = encoder.encode(rawPassword);
		System.out.println("New hash for 'admin': " + encodedPassword);

		// Проверить соответствие
		//System.out.println("Matches?: " +
				//encoder.matches(rawPassword, encodedPassword));

		SpringApplication.run(SpringBootSecurityDemoApplication.class, args);
		openBrowser();
	}

	private static void openBrowser() {
		try {
			String url = "http://localhost:8080";
			String os = System.getProperty("os.name").toLowerCase();

			if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
				Desktop.getDesktop().browse(new URI(url));
			} else {
				Runtime runtime = Runtime.getRuntime();
				if (os.contains("win")) {
					runtime.exec("rundll32 url.dll,FileProtocolHandler " + url);
				} else if (os.contains("mac")) {
					runtime.exec("open " + url);
				} else if (os.contains("nix") || os.contains("nux")) {
					try {
						runtime.exec("xdg-open " + url);
					} catch (Exception e) {
						System.out.println("Не удалось открыть браузер автоматически. Перейдите по ссылке вручную: " + url);
					}
				}
			}
		} catch (Exception e) {
			System.out.println("Не удалось открыть браузер автоматически. Перейдите по ссылке вручную: http://localhost:8080");
		}
	}
}