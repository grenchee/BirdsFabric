package com.Grenche.BirdsFactory;


import com.Grenche.BirdsFactory.DTO.Request.ContactDto;
import com.Grenche.BirdsFactory.DTO.Request.UserDataUpdateRequest;
import com.Grenche.BirdsFactory.Service.DiscountMehanickServise;
import com.Grenche.BirdsFactory.Service.OrderServise;
import com.Grenche.BirdsFactory.Service.UserServise;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;






/*стек на следующие задачи
* 5 создание валидации на бэке(потом)
 * командная строка разработчика(управление бд, добавить изменить удалить
 * логика скидок
 * рефакторинг сервис
 * admin роль, управления пользователями
 * продукты0*/


@SpringBootApplication
public class Main {
    public static void main(String[] args) {
        SpringApplication.run(Main.class, args);

    }

    @Autowired
    private UserServise userServise;

    @Autowired
    private OrderServise orderServise;

    @Autowired
    private DiscountMehanickServise discountMehanickServise;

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
                //discountMehanickServise.getDiscountOnOrderPositions();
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