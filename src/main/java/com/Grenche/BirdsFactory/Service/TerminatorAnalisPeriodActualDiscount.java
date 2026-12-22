package com.Grenche.BirdsFactory.Service;


import com.Grenche.BirdsFactory.DTO.Excentiones.ValidOrderPositionQuantityRespone;
import com.Grenche.BirdsFactory.Entity.Discount;
import com.Grenche.BirdsFactory.Entity.Enum.DiscountStatus;
import com.Grenche.BirdsFactory.Repository.DiscountRepository;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@Data
public class TerminatorAnalisPeriodActualDiscount {


    @Autowired
    private DiscountRepository discountRepository;



    public void updateStatusActualDiscount() {
        List<Discount> discountList = discountRepository.findAll();
        LocalDate nowDay = LocalDate.now();

        for (int i = 0; i < discountList.size(); i++) {
            Discount discount = discountList.get(i);
            LocalDate start = discount.getDiscountStartDate();
            LocalDate end = discount.getDiscountEndDate();
            if (nowDay.isAfter(start) && nowDay.isBefore(end)) {
                Set<DiscountStatus> discountStatusSet = new HashSet<>();
                discountStatusSet.add(DiscountStatus.ACTIVE);
                discount.setDiscountStatus(discountStatusSet);
                discountList.add(i, discount);
            }
            Set<DiscountStatus> discountStatusSet = new HashSet<>();
            discountStatusSet.add(DiscountStatus.INACTIVE);
            discount.setDiscountStatus(discountStatusSet);
            discountList.add(i, discount);
        }
        discountRepository.saveAll(discountList);
    }


    public Discount installStatusActualDiscount(Discount discount) {
        LocalDate nowDay = LocalDate.now();
        LocalDate start = discount.getDiscountStartDate();
        LocalDate end = discount.getDiscountEndDate();
        if (nowDay.isAfter(start) && nowDay.isBefore(end)) {
            Set<DiscountStatus> discountStatusSet = new HashSet<>();
            discountStatusSet.add(DiscountStatus.ACTIVE);
            discount.setDiscountStatus(discountStatusSet);
            return discount;
        }
        Set<DiscountStatus> discountStatusSet = new HashSet<>();
        discountStatusSet.add(DiscountStatus.INACTIVE);
        discount.setDiscountStatus(discountStatusSet);
        return discount;
    }

}
