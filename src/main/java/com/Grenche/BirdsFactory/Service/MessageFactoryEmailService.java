package com.Grenche.BirdsFactory.Service;



import com.Grenche.BirdsFactory.Entity.ClassList.OrderPosition;
import com.Grenche.BirdsFactory.Entity.Company;
import com.Grenche.BirdsFactory.Entity.Enum.OrderStatusRussianLang;
import com.Grenche.BirdsFactory.Entity.Order;
import com.Grenche.BirdsFactory.Entity.User;
import lombok.Data;
import org.springframework.stereotype.Service;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@Data
public class MessageFactoryEmailService /*implements MessageFactoryInterfese */{


    private User user;

    private List<OrderPosition> orderPositions;

    private LocalTime timeUpdateStatusOrder;

    private String oldStatusOrder;

    private Order order;

    private Company company;

    //@Override


    public String headMessagesAssemblingUpdateStatus() {
        String greetingTime = analysisOfTimeGreeting();
        String userName = user.getUserName();
        String headMessage = greetingTime + userName + ".";

        return headMessage;
    }

    public String textMessagesAssemblingUpdateStatus() {
        String greetingTime = analysisOfTimeGreeting();
        String userName = user.getUserName();
        String dateDelivery = order.getDateDelivery().toString();
        String newStatus = order.getOrderStatus().toString();
        String orderInfo = orderDataInfoTable();
        String timeFormat = timeUpdateStatusOrder.format(DateTimeFormatter.ofPattern("HH:mm"));


        String textMassage = greetingTime + userName + "\n"
                + "Статус вашего заказа на дату:" + dateDelivery + " был изменён с " + orderStatusFormat(oldStatusOrder)
                + " на " + orderStatusFormat(newStatus) + "." + "\n" + "Сегодня в " + timeFormat + "." + "\n"
                + "Данные вашего заказа: " + "\n" + orderInfo;


        return textMassage;
    }

    private String orderStatusFormat(String noValidStatus) {

        noValidStatus = noValidStatus.replace("]", "");
        noValidStatus = noValidStatus.replace("[", "");

        String validStatus = "";
        switch (noValidStatus) {
            case "PROCESSED":
                validStatus = (OrderStatusRussianLang.В_ОБРАБОТКЕ.toString());
                break;
            case "ASSEMBLED":
                validStatus = (OrderStatusRussianLang.СОБРАН.toString());
                break;
            case "BEING_SENT":
                validStatus = (OrderStatusRussianLang.ОТПРАВЛЯЕТСЯ.toString());
                break;
            case "TOGO":
                validStatus = (OrderStatusRussianLang.В_ПУТИ.toString());
                break;
            case "DELIVERED":
                validStatus = (OrderStatusRussianLang.ДОСТАВЛЕН.toString());
                break;
            case "PAIN":
                validStatus = (OrderStatusRussianLang.ОПЛАЧЕН.toString());
                break;
            case "NOPAIN":
                validStatus = (OrderStatusRussianLang.НЕОПЛАЧЕН.toString());
                break;
        }
        return validStatus;
    }



    private String analysisOfTimeGreeting() {

        String greeting;

        LocalTime localTime = LocalTime.now();
        int hour = localTime.getHour();
        if (hour >= 20 || (hour >= 0 && hour < 4)) {
            greeting = "Доброй ночи, ";
        } else if (hour >= 5 && hour < 10) {
            greeting = "Доброе утро, ";
        } else if (hour >= 10 && hour < 15) {
            greeting = "Добрый день, ";
        } else if (hour >= 15 && hour < 20) {
            greeting = "Добрый вечер, ";
        } else {
            greeting = "Доброго времени суток, ";
        }

        return greeting;
    }


    private String orderDataInfoTable() {
        String orderInfo = "Код заказа: " + order.getOrderId() + "\n" +
                "Дата создани: " + order.getDateCreate() + "\n" +
                "Дата доставки: " + order.getDateDelivery() + "\n" +
                "Адрес доставки: " + order.getAdress() + "\n" +
                "Статус заказа: " + orderStatusFormat(order.getOrderStatus().toString())  + "\n" +
                "Сумма заказа: " + order.getOrderSumma() + "\n" +
                "Коментарий к заказу: " + order.getOrderComment() + "\n" +
                "Позиции заказа:" + "\n" + orderPositionInfoTable();

        return orderInfo;


    }

    private String orderPositionInfoTable() {
        String orderPositionInfo = "";
        int numberPosition = 1;

        for (int i = 0; i < orderPositions.size(); i++) {
            OrderPosition position = orderPositions.get(i);
            orderPositionInfo = orderPositionInfo +
                    "Позиция номер " + numberPosition + ": " + position.getOrderPositionName() + "\n";
            numberPosition++;
        }

        return orderPositionInfo;
    }

    public String headMessagesAssemblingCreateNewOrder() {
        String headMessage = "СОЗДАН НОВЫЙ ЗАКАЗ НА ИМЯ: " + user.getUserName();

        return headMessage;
    }

    public String textMessagesAssemblingCreateNewOrder() {
        String companyName = company.getCompanyName();
        String dateCreate = order.getDateCreate().toString();
        String dateDelivery = order.getDateDelivery().toString();
        String orderComent = order.getOrderComment();
        String orderPosStr = orderPositionInfoTable();
        String phoneNumber = user.getUserPhone();


        String textMessage = "ВНИМАНИЕ!!!\n Создан новый заказ на имя компании: " + companyName
                + ".\n" + "Дата создания: " + dateCreate + ".\n"
                + "Дата доставки: "  + dateDelivery + ".\n"
                + "Коментарий к заказу: " + orderComent + ".\n"
                + "Состав заказа: " + orderPosStr + ".\n"
                + "Телефон для комуникации:" + phoneNumber;

        return textMessage;
    }
}
