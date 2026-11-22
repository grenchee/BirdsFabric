package com.Grenche.BirdsFactory;


import com.Grenche.BirdsFactory.DTO.Request.ContactDto;
import com.Grenche.BirdsFactory.DTO.Request.UserDataUpdateRequest;
import com.Grenche.BirdsFactory.Service.UserServise;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

@SpringBootApplication
public class Main {
    public static void main(String[] args) {
        SpringApplication.run(Main.class, args);

    }

    @Autowired
    private UserServise userServise;

    @Bean
    public CommandLineRunner commandLineRunner() {
        return args -> {
            new Thread(() -> {
                List<ContactDto> listContact = new ArrayList<>();

                listContact.add(new ContactDto("Артём", "7", "artem@g"));
                listContact.add(new ContactDto("Иван", "8", "ivan@g"));

                UserDataUpdateRequest userDataUpdateRequest = new UserDataUpdateRequest();
                userDataUpdateRequest.setContacts(listContact);

                Scanner scanner = new Scanner(System.in);
                System.out.println("Чтобы начать тест введи y");
                String y = scanner.nextLine();
                String email = "artemdrapoguz5@gmail.com";
                if (y.equals("y")) {
                    System.out.println("начало");
                    userServise.UpdateDataCompany(userDataUpdateRequest, email);
                }
                scanner.close();

            }).start();
        };
    }
}