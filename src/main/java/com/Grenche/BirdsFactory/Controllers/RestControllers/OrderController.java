package com.Grenche.BirdsFactory.Controllers.RestControllers;


import com.Grenche.BirdsFactory.DTO.Request.CompanyIdReuest;
import com.Grenche.BirdsFactory.DTO.Request.CreateOrder.CreateOrderRequest;
import com.Grenche.BirdsFactory.DTO.Request.OrderFilterRequest;
import com.Grenche.BirdsFactory.DTO.Request.OrderOformRequest;
import com.Grenche.BirdsFactory.DTO.Request.OrderUpdateStatusRequest;
import com.Grenche.BirdsFactory.DTO.Respone.OrderListRespone;
import com.Grenche.BirdsFactory.DTO.Respone.OrderOformRespone;
import com.Grenche.BirdsFactory.Service.OrderServise;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class OrderController {


    @Autowired
    private OrderServise orderServise;

    @GetMapping("/orders")
    public ResponseEntity<List<OrderListRespone>> loadingOrders(Authentication authentication) {

        if (authentication == null) {
            System.out.println("Нет аунтификацыи");
            return ResponseEntity.status(401).build();
        }

        String email = authentication.getName();
        List<OrderListRespone> ordersList = orderServise.getOrdersList(email);
        return ResponseEntity.ok(ordersList);
    }

    @GetMapping("/manager/orders")
    public ResponseEntity<List<OrderListRespone>> loadingManagerOrderList(Authentication authentication) {
        if (authentication == null) {
            System.out.println("Нет аунтификацыи");
            return ResponseEntity.status(401).build();
        }

        List<OrderListRespone> ordersListManager = orderServise.getOrdersListManager();

        return ResponseEntity.ok(ordersListManager);
    }




    @PostMapping("/orders/create")
    public Object createNewOrders(Authentication authentication, @RequestBody CreateOrderRequest createOrderRequest) {
        if (authentication == null) {
            return ResponseEntity.status(401).build();
        }

        String email = authentication.getName();
        Object orderListRespones = orderServise.oformingOrderPosition( createOrderRequest);

        return ResponseEntity.ok(orderListRespones);

    }

    @PostMapping("/orders/confirm")
    public Object oformingOrderClient(Authentication authentication, @RequestBody OrderOformRequest orderOformRequest) {
        if (authentication.getName() == null) {
            return ResponseEntity.status(401).build();
        }

        String email = authentication.getName();
        Object response = orderServise.addNewOrder(email, orderOformRequest);

        return ResponseEntity.ok(response);
    }



    @PostMapping("/manager/companies/orders")
    public ResponseEntity<List<OrderListRespone>> loadingOrderManager(@RequestBody CompanyIdReuest companyIdReuest) {

        Long companyId = companyIdReuest.getCompanyId();
        List<OrderListRespone> ordersListManager = orderServise.getOrdersListManager(companyId);

        return ResponseEntity.ok(ordersListManager);

    }

    @PutMapping("/manager/orders/status")
    public ResponseEntity<?> updateOrderStatus(@RequestBody OrderUpdateStatusRequest orderUpdateStatusRequest) {
        orderServise.putStatusOrder(orderUpdateStatusRequest);

        return ResponseEntity.status(200).build();

    }

    @PostMapping("/manager/orders/filter")
    public ResponseEntity<List<OrderListRespone>> loadingOrderManagerFitler(@RequestBody OrderFilterRequest orderFilterRequest, Authentication authentication) {

        if (orderFilterRequest.getStatus() == null) {
            if (authentication == null) {
                System.out.println("Нет аунтификацыи");
                return ResponseEntity.status(401).build();
            }

            List<OrderListRespone> ordersListManager = orderServise.getOrdersListManager();

            return ResponseEntity.ok(ordersListManager);
        }

        String filter = orderFilterRequest.getStatus();
        filter = filter.replace("]", "");
        filter = filter.replace("[", "");

        List<OrderListRespone> ordersListManagerFilter = orderServise.getOrdersListManagerFilter(filter);

        return ResponseEntity.ok(ordersListManagerFilter);
    }
}
