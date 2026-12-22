package com.Grenche.BirdsFactory.Controllers.RestControllers;


import com.Grenche.BirdsFactory.DTO.Request.DiscountOrderPositionRequestId;
import com.Grenche.BirdsFactory.DTO.Respone.OrderPositionRespone;
import com.Grenche.BirdsFactory.Entity.Discount;
import com.Grenche.BirdsFactory.Service.DiscountServise;
import com.Grenche.BirdsFactory.Service.OrderPositionServise;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class OrderPositionController {


    @Autowired
    private OrderPositionServise positionServise;

    @Autowired
    private DiscountServise discountServise;

    @GetMapping("/order-positions")
    public ResponseEntity<List<OrderPositionRespone>> loadOrderPosition() {

        List<OrderPositionRespone> orderPositionRespones = positionServise.loadingOrderPositionList();

        return ResponseEntity.ok(orderPositionRespones);
    }


    @PostMapping("/manager/discounts/positions")
    public ResponseEntity<List<OrderPositionRespone>> loadingOrderPositionDiscount(@RequestBody DiscountOrderPositionRequestId discountOrderPositionRequestId) {

        if (discountOrderPositionRequestId.getDiscountId() == null) {
            System.out.println(discountOrderPositionRequestId.getDiscountId());
            return ResponseEntity.status(405).build();
        }
        Discount discount = discountServise.giveDiscountByIDLoading(discountOrderPositionRequestId.getDiscountId());

        List<OrderPositionRespone> orderPositionRespones = positionServise.loadingOrderPositionResponeList(discount.getDiscountOrderPositionList());

        return ResponseEntity.ok(orderPositionRespones);
    }


    @GetMapping("/manager/positions")
    public ResponseEntity<List<OrderPositionRespone>> loadOrderPositions(Authentication authentication) {

        List<OrderPositionRespone> orderPositionRespones = positionServise.loadingOrderPositionList();

        return ResponseEntity.ok(orderPositionRespones);
    }

    @PostMapping("/manager/positions")
    public Object createOrderPositions(@RequestBody OrderPositionRespone orderPositionRespone) {

        System.out.println(orderPositionRespone);
        Object orderPosition = positionServise.createOrderPosition(orderPositionRespone);

        return ResponseEntity.ok(orderPosition);
    }

}
