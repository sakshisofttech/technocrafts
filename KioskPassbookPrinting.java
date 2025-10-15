package com.example.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@SpringBootApplication
@CrossOrigin("http://62.72.29.223")
@RestController
public class KioskPassbookPrinting extends SpringBootServletInitializer {
	
	@Override
	protected SpringApplicationBuilder configure(SpringApplicationBuilder application) {
		return application.sources(KioskPassbookPrinting.class);
	}
	
	@GetMapping("/home1")
	public String home1() {

		return "HELLO EVERYONE";
	}

	public static void main(String[] args) {
		SpringApplication.run(KioskPassbookPrinting.class, args);
	}

}
