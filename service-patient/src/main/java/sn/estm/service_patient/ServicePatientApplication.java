package sn.estm.service_patient;

import java.security.SecureRandom;
import java.util.HexFormat;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.security.crypto.keygen.KeyGenerators;

@SpringBootApplication
public class ServicePatientApplication {

	public static void main(String[] args) {

        // Génération du SALT
       // String salt = KeyGenerators.string().generateKey();

        // Génération du mot de passe cryptographique
       // byte[] passwordBytes = new byte[32];
       // new SecureRandom().nextBytes(passwordBytes);

        //String password = HexFormat.of().formatHex(passwordBytes);

       // System.out.println("SALT PATIENT : " + salt);
        //System.out.println("PASSWORD PATIENT : " + password);

         
		SpringApplication.run(ServicePatientApplication.class, args);
		
	}

}
