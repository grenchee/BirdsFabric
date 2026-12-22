package com.Grenche.BirdsFactory.Controllers;


import com.Grenche.BirdsFactory.Entity.User;
import com.Grenche.BirdsFactory.Service.UserServise;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class LobyControll {

    @Autowired
    private UserServise userServise;

    @GetMapping("/")
    public String OpenProfile(Authentication authentication) {
        if (authentication.getName() == null) {
            System.out.println("выполняется это");
            return "redirect:/login";
        }
        User user = userServise.loadUseByEmail(authentication.getName());
        String userRoleWithSquareBracket = user.getUserRole().toString();

        String userRole = userRoleWithSquareBracket.replace('[', ' ');
        userRole = userRole.replace(']', ' ');

        if (userRole.equals(" ROLE_FABRIC ")) {
            return "redirect:/manager";
        }

        System.out.println("ssssss");
        System.out.println(userRole);
        return "profile";
    }




    @GetMapping("/manager")
    public String managerProf() {
        return "manager";
    }



    @GetMapping("/orderOform")
    public String orderOformPage() {
        return "orderOform";
    }

}
