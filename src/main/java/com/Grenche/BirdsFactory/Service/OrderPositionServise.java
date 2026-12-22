package com.Grenche.BirdsFactory.Service;

import com.Grenche.BirdsFactory.DTO.Excentiones.ValidOrderPositionQuantityRespone;
import com.Grenche.BirdsFactory.DTO.Respone.OrderPositionRespone;
import com.Grenche.BirdsFactory.Entity.ClassList.OrderPosition;
import com.Grenche.BirdsFactory.Entity.User;
import com.Grenche.BirdsFactory.Repository.OrderPositionRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
public class OrderPositionServise {

    @Autowired
    private OrderPositionRepository orderPositionRepository;

    @Autowired
    private UserServise userServise;

    private float price;

    private float quantity;

    private float orderPositionSumma;


    public List<OrderPosition> loadingOrderPositionList(List<Integer> orderPositionIdList) {
        List<Long> orderPositionLongIdList = new ArrayList<>();
        for (int i = 0; i < orderPositionIdList.size(); i++) {
            int orderPositionId = orderPositionIdList.get(i);
            Long orderPosLong = (long) orderPositionId;
            orderPositionLongIdList.add(orderPosLong);
        }
        List<OrderPosition> orderPositionList = orderPositionRepository.findAllById(orderPositionLongIdList);

        return orderPositionList;
    }


    public List<OrderPositionRespone> loadingOrderPositionList() {
        List<OrderPosition> orderPositionList = orderPositionRepository.findAll();
        if (orderPositionList.isEmpty()) {
            List<OrderPositionRespone> orderPositionResponeList = new ArrayList<>();
            return orderPositionResponeList;
        }
        List<OrderPositionRespone> orderPositionRespones = new ArrayList<>();

        for (int i = 0; i < orderPositionList.size(); i++) {
            OrderPosition orderPosition = orderPositionList.get(i);
            OrderPositionRespone orderPositionRespone = new OrderPositionRespone();
            orderPositionRespone.setOrderPositionId(orderPosition.getOrderPositionId());
            orderPositionRespone.setProduct(orderPosition.getProduct());
            orderPositionRespone.setOrderPositionName(orderPosition.getOrderPositionName());
            orderPositionRespone.setOrderPositionPrice(orderPosition.getOrderPositionPrice());
            orderPositionRespone.setOrderPositionQuantity(orderPosition.getOrderPositionQuantity());
            orderPositionRespone.setOrderPositionId(orderPositionRespone.getOrderPositionId());
            orderPositionRespones.add(orderPositionRespone);
        }
        return orderPositionRespones;

    }

    public List<OrderPositionRespone> loadingOrderPositionResponeList(List<Integer> orderPositionIdList) {
        List<Long> orderPositionLongIdList = new ArrayList<>();
        for (int i = 0; i < orderPositionIdList.size(); i++) {
            int orderPositionId = orderPositionIdList.get(i);
            Long orderPosLong = (long) orderPositionId;
            orderPositionLongIdList.add(orderPosLong);
        }
        List<OrderPosition> orderPositionList = orderPositionRepository.findAllById(orderPositionLongIdList);
        if (orderPositionList.isEmpty()) {
            List<OrderPositionRespone> orderPositionResponeList = new ArrayList<>();
            return orderPositionResponeList;
        }
        List<OrderPositionRespone> orderPositionRespones = new ArrayList<>();

        for (int i = 0; i < orderPositionList.size(); i++) {
            OrderPosition orderPosition = orderPositionList.get(i);
            OrderPositionRespone orderPositionRespone = new OrderPositionRespone();
            orderPositionRespone.setOrderPositionId(orderPosition.getOrderPositionId());
            orderPositionRespone.setProduct(orderPosition.getProduct());
            orderPositionRespone.setOrderPositionName(orderPosition.getOrderPositionName());
            orderPositionRespone.setOrderPositionPrice(orderPosition.getOrderPositionPrice());
            orderPositionRespone.setOrderPositionQuantity(orderPosition.getOrderPositionQuantity());
            orderPositionRespone.setOrderPositionId(orderPositionRespone.getOrderPositionId());
            orderPositionRespones.add(orderPositionRespone);
        }
        return orderPositionRespones;

    }


    public Object createOrderPosition(OrderPositionRespone orderPositionRespone) {

        try {
            quantity = Float.parseFloat(orderPositionRespone.getOrderPositionQuantity());

        } catch (Exception e) {
            System.out.println(e);

            List<OrderPositionRespone> orderPositionRespones = loadingOrderPositionList();

            ValidOrderPositionQuantityRespone orderPositionQuantityRespone = new ValidOrderPositionQuantityRespone();
            orderPositionQuantityRespone.setOrderPositionResponeList(orderPositionRespones);
            orderPositionQuantityRespone.setLogBager("В поле \"количество\" должно быть число");
            return orderPositionQuantityRespone;
        }
        if (orderPositionRespone.getOrderPositionPrice() <= 0.0 || quantity <= 0.0) {
            List<OrderPositionRespone> orderPositionRespones = loadingOrderPositionList();

            ValidOrderPositionQuantityRespone orderPositionQuantityRespone = new ValidOrderPositionQuantityRespone();
            orderPositionQuantityRespone.setOrderPositionResponeList(orderPositionRespones);
            orderPositionQuantityRespone.setLogBager("Поля \" количество \" и \" цена \" должны быть больше нуля");
            return orderPositionQuantityRespone;
        }

        price = orderPositionRespone.getOrderPositionPrice();
        orderPositionSumma = price * quantity;

        OrderPosition orderPosition = new OrderPosition();
        orderPosition.setOrderPositionName(orderPositionRespone.getOrderPositionName());
        orderPosition.setOrderPositionQuantity(orderPositionRespone.getOrderPositionQuantity());
        orderPosition.setOrderPositionPrice(orderPositionRespone.getOrderPositionPrice());
        orderPosition.setProduct(orderPositionRespone.getProduct());


        orderPosition.setOrderPositionSumma(orderPositionSumma);


        orderPositionRepository.save(orderPosition);

        List<OrderPositionRespone> orderPositionRespones = loadingOrderPositionList();

        return orderPositionRespones;


    }
}
