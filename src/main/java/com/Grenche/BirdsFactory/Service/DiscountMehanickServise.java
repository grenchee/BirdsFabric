package com.Grenche.BirdsFactory.Service;

import com.Grenche.BirdsFactory.DTO.Respone.OrderPositionWithDiscountResponse;
import com.Grenche.BirdsFactory.Entity.ClassList.OrderPosition;
import com.Grenche.BirdsFactory.Entity.Discount;
import com.Grenche.BirdsFactory.Repository.DiscountRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class DiscountMehanickServise {


   // public
    @Autowired
    private DiscountRepository discountRepository;

    //private


    public List<OrderPositionWithDiscountResponse> getDiscountOnOrderPositions(List<OrderPosition> orderPositionList, List<Integer> orderPositionsIdList) {


        System.out.println(orderPositionList + "<-orderPositionList");

        int customDiscount = 0;

        float oneProcent = 0.0f;



        List<Discount> activeDiscountList = discountRepository.findByStatus("ACTIVE");

        System.out.println(activeDiscountList + "<-activeDiscountList");

        Set<Discount> discountSet = new HashSet<>();

        for (int i = 0; i < activeDiscountList.size(); i++) {
            Discount discount = activeDiscountList.get(i);
            List<Integer> discountOrderPositionList = discount.getDiscountOrderPositionList();

            for (int j = 0; j < orderPositionList.size(); j++) {
                if (discountOrderPositionList.contains(orderPositionsIdList.get(j))) {
                    discountSet.add(discount);
                    break;
                }
            }
        }

        System.out.println("Используемые скидки SET" + discountSet);

        List<Discount> discountList = discountSet.stream().toList();

        System.out.println(discountList + "<-Используемые скидки");
        List<OrderPositionWithDiscountResponse> orderPositionWithDiscountResponses = new ArrayList<>();

        for (int i = 0; i < orderPositionList.size(); i++) {
            OrderPosition orderPosition = orderPositionList.get(i);
            System.out.println("позиция заказа в цикле равна " + orderPosition);
            Integer orderPositionId = Math.toIntExact(orderPosition.getOrderPositionId());

            System.out.println("его id равен " + orderPositionId);
            float noValidSumma = orderPosition.getOrderPositionSumma();

            OrderPositionWithDiscountResponse withDiscountResponse = new OrderPositionWithDiscountResponse();

            for (int j = 0; j < discountList.size(); j++) {
                Discount discount = discountList.get(j);
                System.out.println("Входящая скидка" + discount);
                List<Integer> discountOrderPositionList = discount.getDiscountOrderPositionList();
                System.out.println("её list " + discountOrderPositionList);

                if (discountOrderPositionList.contains(orderPositionId)) {
                    System.out.println("прошёл проверку");
                    Integer discountPercentage = discount.getDiscountPercentage();
                    customDiscount = customDiscount + discountPercentage;
                }
            }
            System.out.println(customDiscount + "скидка для " + orderPositionId);
            withDiscountResponse.setOrderPositionId(orderPosition.getOrderPositionId());
            withDiscountResponse.setOrderPositionName(orderPosition.getOrderPositionName());
            withDiscountResponse.setOrderPositionQuantity(orderPosition.getOrderPositionQuantity());
            withDiscountResponse.setProduct(orderPosition.getProduct());
            withDiscountResponse.setOrderPositionPrice(orderPosition.getOrderPositionPrice());
            withDiscountResponse.setOrderPositionSumma(orderPosition.getOrderPositionSumma());
            withDiscountResponse.setFullDiscount(customDiscount);
            oneProcent = orderPosition.getOrderPositionSumma() / 100;
            withDiscountResponse.setSummaWithDiscount(noValidSumma - (oneProcent * customDiscount));
            orderPositionWithDiscountResponses.add(withDiscountResponse);

            customDiscount = 0;
            oneProcent = 0.0f;

        }

        return orderPositionWithDiscountResponses;
    }


}
