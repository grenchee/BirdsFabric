package com.Grenche.BirdsFactory.Controllers.RestControllers;


import com.Grenche.BirdsFactory.DTO.Request.DiscountCreateRequest;
import com.Grenche.BirdsFactory.DTO.Respone.DiscountListRespone;
import com.Grenche.BirdsFactory.Service.DiscountServise;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class DiscountController {


    @Autowired
    private DiscountServise discountServise;

    @GetMapping("/manager/discounts")
    public ResponseEntity<List<DiscountListRespone>> loadDiscountList() {

        List<DiscountListRespone> discountResponeList = discountServise.getDiscountResponeList();

        return ResponseEntity.ok(discountResponeList);
    }

    @PostMapping("/manager/discounts")
    public ResponseEntity<List<DiscountListRespone>> createNewDiscount(@RequestBody DiscountCreateRequest discountCreateRequest) {

        List<DiscountListRespone> discountListRespones = discountServise.addNewDiscount(discountCreateRequest);

        return ResponseEntity.ok(discountListRespones);
    }
}
