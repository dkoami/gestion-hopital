package sn.estm.service_maternite;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class ServiceMaterniteApplication {

	public static void main(String[] args) {
		SpringApplication.run(ServiceMaterniteApplication.class, args);
	}

}
