package com.Grenche.BirdsFactory.Controllers.RestControllers;


import com.Grenche.BirdsFactory.DTO.Request.UserDataUpdateRequest;
import com.Grenche.BirdsFactory.DTO.Request.UserRegisterRequest;
import com.Grenche.BirdsFactory.DTO.Respone.DataUserResponseClient;
import com.Grenche.BirdsFactory.DTO.Respone.UserInfoRespone;
import com.Grenche.BirdsFactory.Entity.ClassList.CompanyContactPerson;
import com.Grenche.BirdsFactory.Entity.User;
import com.Grenche.BirdsFactory.Service.UserServise;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class UserController {



    @Autowired
    private UserServise userServise;

    @PostMapping("/registry")
    public ResponseEntity<UserDetails> registry(@RequestBody UserRegisterRequest userRegisterRequest) {

        userServise.register(userRegisterRequest);
        return ResponseEntity.ok(userServise.loadUserByUsername(userRegisterRequest.getUserEmail()));
    }



    @GetMapping("/profileLoadDaraUser")
    public ResponseEntity<DataUserResponseClient> loadingDataUser (Authentication authentication){
        String email;
        if (authentication == null) {
            return ResponseEntity.status(401).build();
        }
        email = authentication.getName();

        DataUserResponseClient dataUserResponseClient = userServise.loadingDataUserClient(email);

        return ResponseEntity.ok(dataUserResponseClient);
    }

    @PutMapping("/profilePutDataUser")
    public ResponseEntity<?> profilePutDataUser (@RequestBody UserDataUpdateRequest
                                                         userDataUpdateRequest, Authentication authentication){
        String email = authentication.getName();

        userServise.UpdateDataCompany(userDataUpdateRequest, email);

        return ResponseEntity.ok().build();
    }


    @GetMapping("/manager/info")
    public ResponseEntity<UserInfoRespone> loadUserData(Authentication authentication) {
        if (authentication.getName() == null) {
            UserInfoRespone userInfoRespone = new UserInfoRespone();
            return ResponseEntity.ok(userInfoRespone);
        }

        String email = authentication.getName();

        User user = userServise.loadUseByEmail(email);

        UserInfoRespone userInfoRespone = new UserInfoRespone();
        userInfoRespone.setName(user.getUserName());
        userInfoRespone.setEmail(user.getUserEmail());

        return ResponseEntity.ok(userInfoRespone);

    }
}
