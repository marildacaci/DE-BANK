package com.luv2code.springboot.bankingapplication;

import io.swagger.v3.oas.annotations.ExternalDocumentation;
import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.info.License;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@OpenAPIDefinition(
        info = @Info(
                title="The Java Academy Bank App",
                description="Backend Rest API for Bank App",
                version="v1.0",
                contact=@Contact(
                        name = "Marilda Caci",
                        email = "marildacaci@gmail.com",
                        url = "https://github.com/marildacaci/Banking-Application"
                ),
                license = @License(
                        name = "The Java Academy",
                        url = "https://github.com/marildacaci/Banking-Application"
                )
        ),
        externalDocs = @ExternalDocumentation(
                description = "The Java Academy Bank App Documentation",
                url = "https://github.com/marildacaci/Banking-Application"
        )
)
public class BankingapplicationApplication {

	public static void main(String[] args) {
		SpringApplication.run(BankingapplicationApplication.class, args);
	}

}
