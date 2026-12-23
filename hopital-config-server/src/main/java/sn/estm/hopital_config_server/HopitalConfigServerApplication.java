package sn.estm.hopital_config_server;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.config.server.EnableConfigServer;

@SpringBootApplication
@EnableConfigServer
public class HopitalConfigServerApplication {

	public static void main(String[] args) {
		SpringApplication.run(HopitalConfigServerApplication.class, args);
	}

}
