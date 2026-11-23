package com.Grenche.BirdsFactory.Controllers;


import com.Grenche.BirdsFactory.DTO.Request.ContactDto;
import com.Grenche.BirdsFactory.DTO.Request.UserAuthRequest;
import com.Grenche.BirdsFactory.DTO.Request.UserDataUpdateRequest;
import com.Grenche.BirdsFactory.DTO.Request.UserRegisterRequest;
import com.Grenche.BirdsFactory.Module.ClassList.CompanyContactPerson;
import com.Grenche.BirdsFactory.Module.Company;
import com.Grenche.BirdsFactory.Module.User;
import com.Grenche.BirdsFactory.Service.UserServise;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api")
public class RestControl {

    @Autowired
    private UserServise userServise;
    @Autowired
    private AuthenticationManager authenticationManager;
    @Autowired
    private SecurityContextRepository securityContextRepository;

    @PostMapping("/registry")
    public ResponseEntity<UserDetails> registry(@RequestBody UserRegisterRequest userRegisterRequest) {

        userServise.register(userRegisterRequest);
        return ResponseEntity.ok(userServise.loadUserByUsername(userRegisterRequest.getUserEmail()));
    }

    /*@PostMapping("/logining")
    public ResponseEntity<String> login(@RequestBody UserAuthRequest userAuthRequest,
                                        HttpServletRequest request, HttpServletResponse response) {

        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            userAuthRequest.getEmail(),
                            userAuthRequest.getPassword()
                    )
            );

            // 1) Build a fresh SecurityContext
            SecurityContext securityContext = SecurityContextHolder.createEmptyContext();
            securityContext.setAuthentication(authentication);
            SecurityContextHolder.setContext(securityContext);
            System.out.println(securityContext);
            // 2) Explicitly save it to the HttpSession via SecurityContextRepository
            securityContextRepository.saveContext(securityContext, request, response);

            return ResponseEntity.ok().build();

        } catch (AuthenticationException ex) {
            if (ex instanceof BadCredentialsException) {
                System.out.println("ыы");
            } else {
                System.out.println("ff");
            }
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
    }*/

        @GetMapping("/profileLoadDaraUser")
        public ResponseEntity<Map<String, Object>> loadingDataUser (Authentication authentication){
            String email;
            if (authentication == null) {
               return ResponseEntity.status(401).build();
            }
            email = authentication.getName();
            System.out.println(email + "email типа");
            User user = userServise.loadUseByEmail(email);
            System.out.println(user + "user типа");
            System.out.println(user.getCompany() + "company типа");
            Map<String, Object> respone = new HashMap<>();
            respone.put("userName", user.getUserName());
            respone.put("email", user.getUserEmail());

            if (user.getCompany() != null) {
                respone.put("companyName", user.getCompany().getCompanyName());
                respone.put("inn", user.getCompany().getCompanyENN());
                respone.put("address", user.getCompany().getCompanyAdress());
                try {
                    List<CompanyContactPerson> companyContactPeople = userServise.giveMeContactList(user.getCompany());
                    List<Map<String, String>> contactJson = new ArrayList<>();

                    for (CompanyContactPerson person : companyContactPeople) {
                       Map<String, String> contact = new HashMap<>();
                       contact.put("name", person.getCompanyContactPersonName());
                       contact.put("phone", person.getCompanyContactPersonPhone());
                       contact.put("email", person.getCompanyContactPersonEmail());
                       contactJson.add(contact);
                    }

                    respone.put("contacts", contactJson);

                } catch (Exception e ) {
                    System.out.println("Ошибка вывода контактов ->" + e);
                }
            }
            return ResponseEntity.ok(respone);
        }

        @PutMapping("/profilePutDataUser")
        public ResponseEntity<?> profilePutDataUser (@RequestBody UserDataUpdateRequest
        userDataUpdateRequest, Authentication authentication){

            String email = authentication.getName();

            System.out.println(userDataUpdateRequest);
            userServise.UpdateDataCompany(userDataUpdateRequest, email);

            return ResponseEntity.ok().build();
        }


    }