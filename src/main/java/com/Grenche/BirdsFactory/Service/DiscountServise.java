package com.Grenche.BirdsFactory.Service;


import com.Grenche.BirdsFactory.DTO.Request.DiscountCreateRequest;
import com.Grenche.BirdsFactory.DTO.Respone.DiscountListRespone;
import com.Grenche.BirdsFactory.Entity.Discount;
import com.Grenche.BirdsFactory.Repository.DiscountRepository;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@Data
public class DiscountServise {



    @Autowired
    private DiscountRepository discountRepository;

    @Autowired
    private TerminatorAnalisPeriodActualDiscount terminatorPeriod;


    public Discount giveDiscountByIDLoading(Long discountId) {
        Optional<Discount> discountOptional = discountRepository.findByDiscountId(discountId);
        if(discountOptional.isEmpty()) {
            Discount discount = new Discount();
            return discount;
        }
        Discount discount = discountOptional.get();
        return discount;
    }

    public List<DiscountListRespone> getDiscountResponeList() {


        List<Discount> discountList = discountRepository.findAll();
        List<DiscountListRespone> discountListRespones = new ArrayList<>();

        for (int i = 0; i < discountList.size(); i++) {
            Discount discount = discountList.get(i);
            DiscountListRespone discountListRespone = new DiscountListRespone();
            discountListRespone.setDiscountId(discount.getDiscountId());
            discountListRespone.setDiscountName(discount.getDiscountName());
            discountListRespone.setDiscountStartDate(discount.getDiscountStartDate().toString());
            discountListRespone.setDiscountEndDate(discount.getDiscountEndDate().toString());
            String statusDiscount = translationDiscountStatus(discount.getDiscountStatus().toString());
            discountListRespone.setDiscountStatus(statusDiscount);

            discountListRespone.setDiscountPercentage(discount.getDiscountPercentage());
            discountListRespones.add(discountListRespone);
        }
        return discountListRespones;
    }


    public List<DiscountListRespone> addNewDiscount(DiscountCreateRequest discountCreateRequest) {
        Discount discount = new Discount();
        LocalDate start = LocalDate.parse(discountCreateRequest.getDiscountStartDate());
        LocalDate end = LocalDate.parse(discountCreateRequest.getDiscountEndDate());

        discount.setDiscountName(discountCreateRequest.getDiscountName());
        discount.setDiscountStartDate(start);
        discount.setDiscountEndDate(end);
        System.out.println(discount.getDiscountPercentage() + "<-скидка");

        System.out.println(discountCreateRequest.getDiscountOrderPositionList() + "<-лист id");
        discount.setDiscountPercentage(discountCreateRequest.getDiscountPercentage());
        discount.setDiscountOrderPositionList(discountCreateRequest.getDiscountOrderPositionList());
        Discount actualDiscount = terminatorPeriod.installStatusActualDiscount(discount);

        discountRepository.save(actualDiscount);

        List<DiscountListRespone> discountResponeList = getDiscountResponeList();

        return discountResponeList;

    }


    public String translationDiscountStatus(String statusNoValid) {
        String statusValid = " ";

        statusNoValid = statusNoValid.replace("[", "");
        statusNoValid = statusNoValid.replace("]", "");

        switch (statusNoValid) {
            case "ACTIVE":
                statusValid = "Активна";
                break;
            case "INACTIVE":
                statusValid = "Не активна";
                break;
            default:
                statusValid = "Статус не определён";
                break;
        }

        return statusValid;

    }
}
