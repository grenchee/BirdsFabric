package com.Grenche.BirdsFactory.Service;


import com.Grenche.BirdsFactory.DTO.Notification.NotificationEmailMessage;
import com.Grenche.BirdsFactory.DTO.Request.CreateOrder.CreateOrderRequest;
import com.Grenche.BirdsFactory.DTO.Request.OrderOformRequest;
import com.Grenche.BirdsFactory.DTO.Request.OrderUpdateStatusRequest;
import com.Grenche.BirdsFactory.DTO.Respone.OrderListRespone;
import com.Grenche.BirdsFactory.DTO.Respone.OrderOformRespone;
import com.Grenche.BirdsFactory.DTO.Respone.OrderPositionRespone;
import com.Grenche.BirdsFactory.DTO.Respone.OrderPositionWithDiscountResponse;
import com.Grenche.BirdsFactory.Entity.ClassList.OrderPosition;
import com.Grenche.BirdsFactory.Entity.Company;
import com.Grenche.BirdsFactory.Entity.Enum.OrderStatus;
import com.Grenche.BirdsFactory.Entity.Enum.OrderStatusRussianLang;
import com.Grenche.BirdsFactory.Entity.Enum.Role;
import com.Grenche.BirdsFactory.Entity.Order;
import com.Grenche.BirdsFactory.Entity.User;
import com.Grenche.BirdsFactory.Repository.CompanyRepository;
import com.Grenche.BirdsFactory.Repository.OrderPositionRepository;
import com.Grenche.BirdsFactory.Repository.OrderRepository;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;

@Slf4j
@Service
@Data
public class OrderServise {

    @Autowired
    private UserServise userServise;
    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private CompanyRepository companyRepository;

    @Autowired
    private OrderPositionRepository orderPositionRepository;

    @Autowired
    private OrderPositionServise orderPositionServise;

    @Autowired
    private EmailServise emailServise;

    @Autowired
    private MessageFactoryEmailService emailMesage;

    @Autowired
    private DiscountMehanickServise discountMehanickServise;

    //@Autowired
    //private CompanyServise companyServise;




    private float orderSummaEXT;

    

    private String dateDeliveryString;

    private int dateVirable;



    public void putStatusOrder(OrderUpdateStatusRequest orderUpdateStatusRequest) {
        Optional<Order> orderOptional = orderRepository.findById(orderUpdateStatusRequest.getOrderId());
        if(orderOptional.isEmpty()) {
            System.out.println("Нету такого");
        }
        String status = orderUpdateStatusRequest.getStatus();
        Order order = orderOptional.get();
        Set<OrderStatus> orderStatusSet = new HashSet<>();
        try {
            orderStatusSet.add(OrderStatus.valueOf(status));
        } catch (Exception e) {
            System.out.println(e);
        }


        Set<OrderStatus> oldOrderStatus = order.getOrderStatus();
        String oldOrderStatusString = oldOrderStatus.toString();


        order.setOrderStatus(orderStatusSet);
        orderRepository.save(order);

        LocalTime timeUpdateStatus = LocalTime.now();

        NotificationEmailMessage messageOfUpdateStatus = createMessageOfUpdateStatus(timeUpdateStatus, oldOrderStatusString, order);


        emailServise.sendSimpleMail(messageOfUpdateStatus);

    }

    private NotificationEmailMessage createMessageOfUpdateStatus( LocalTime timeUpdateStatus,
                                                                  String oldOrderStatusString, Order order) {
        Company company = order.getCompany();

        User user = userServise.loadUseByCompany(company);

        List<OrderPosition> orderPositionList = orderPositionServise.loadingOrderPositionList(order.getOrderPositions());

        //MessageFactoryEmailMesage emailMesage = new MessageFactoryEmailMesage();

        emailMesage.setOrder(order);
        emailMesage.setUser(user);
        emailMesage.setTimeUpdateStatusOrder(timeUpdateStatus);
        emailMesage.setOldStatusOrder(oldOrderStatusString);
        emailMesage.setOrderPositions(orderPositionList);

        String testMesage = emailMesage.textMessagesAssemblingUpdateStatus();

        String head = emailMesage.headMessagesAssemblingUpdateStatus();

        NotificationEmailMessage notificationEmailMessage = new NotificationEmailMessage();

        notificationEmailMessage.setEmail(user.getUserEmail());
        notificationEmailMessage.setTextMessage(testMesage);
        notificationEmailMessage.setHeaderMessage(head);

        return notificationEmailMessage;

    }

    public List<OrderListRespone> getOrdersListManagerFilter(String filter) {

        List<Order> orderList = orderRepository.findByStatus(filter);

        List<OrderListRespone> orderListRespones = new ArrayList<>();

        for (int i = 0; i < orderList.size(); i++) {
            Order order = orderList.get(i);
            OrderListRespone orderRespone = new OrderListRespone();

            orderRespone.setOrderID(order.getOrderId());

            orderRespone.setNameCompany(order.getCompany().getCompanyName());

            orderRespone.setDateCreate(order.getDateCreate().toString());

            orderRespone.setDateDelivery(order.getDateDelivery().toString());
            String noValidStatus = order.getOrderStatus().toString();
            noValidStatus = noValidStatus.replace("]", "");
            noValidStatus = noValidStatus.replace("[", "");

            switch (noValidStatus) {
                case "PROCESSED":
                    orderRespone.setStatus(OrderStatusRussianLang.В_ОБРАБОТКЕ.toString());
                    break;
                case "ASSEMBLED":
                    orderRespone.setStatus(OrderStatusRussianLang.СОБРАН.toString());
                    break;
                case "BEING_SENT":
                    orderRespone.setStatus(OrderStatusRussianLang.ОТПРАВЛЯЕТСЯ.toString());
                    break;
                case "TOGO":
                    orderRespone.setStatus(OrderStatusRussianLang.В_ПУТИ.toString());
                    break;
                case "DELIVERED":
                    orderRespone.setStatus(OrderStatusRussianLang.ДОСТАВЛЕН.toString());
                    break;
                case "PAIN":
                    orderRespone.setStatus(OrderStatusRussianLang.ОПЛАЧЕН.toString());
                    break;
                case "NOPAIN":
                    orderRespone.setStatus(OrderStatusRussianLang.НЕОПЛАЧЕН.toString());
                    break;
            }

            orderRespone.setAdress(order.getAdress());

            orderRespone.setComment(order.getOrderComment());

            orderRespone.setSumma(order.getOrderSumma());

            orderListRespones.add(orderRespone);
        }
        return orderListRespones;
    }

    public List<OrderListRespone> getOrdersListManager(Long companyId) {
        Optional<Company> company = companyRepository.findByCompanyID(companyId);

        List<Order> orderList = orderRepository.findByCompany(company.get());
        List<OrderListRespone> orderListRespones = new ArrayList<>();

        for (int i = 0; i < orderList.size(); i++) {
            Order order = orderList.get(i);
            OrderListRespone orderRespone = new OrderListRespone();
            orderRespone.setOrderID(order.getOrderId());

            orderRespone.setNameCompany(order.getCompany().getCompanyName());

            orderRespone.setDateCreate(order.getDateCreate().toString());

            orderRespone.setDateDelivery(order.getDateDelivery().toString());
            String noValidStatus = order.getOrderStatus().toString();
            noValidStatus = noValidStatus.replace("]", "");
            noValidStatus = noValidStatus.replace("[", "");

            switch (noValidStatus) {
                case "PROCESSED":
                    orderRespone.setStatus(OrderStatusRussianLang.В_ОБРАБОТКЕ.toString());
                    break;
                case "ASSEMBLED":
                    orderRespone.setStatus(OrderStatusRussianLang.СОБРАН.toString());
                    break;
                case "BEING_SENT":
                    orderRespone.setStatus(OrderStatusRussianLang.ОТПРАВЛЯЕТСЯ.toString());
                    break;
                case "TOGO":
                    orderRespone.setStatus(OrderStatusRussianLang.В_ПУТИ.toString());
                    break;
                case "DELIVERED":
                    orderRespone.setStatus(OrderStatusRussianLang.ДОСТАВЛЕН.toString());
                    break;
                case "PAIN":
                    orderRespone.setStatus(OrderStatusRussianLang.ОПЛАЧЕН.toString());
                    break;
                case "NOPAIN":
                    orderRespone.setStatus(OrderStatusRussianLang.НЕОПЛАЧЕН.toString());
                    break;
            }

            orderRespone.setAdress(order.getAdress());

            orderRespone.setComment(order.getOrderComment());

            orderRespone.setSumma(order.getOrderSumma());

            orderListRespones.add(orderRespone);
        }

        return orderListRespones;

    }


    public List<OrderListRespone> getOrdersListManager() {
        List<Order> orderListAll = orderRepository.findAll();
        List<OrderListRespone> orderListRespones = new ArrayList<>();

        for (int i = 0; i < orderListAll.size(); i++) {
            Order order = orderListAll.get(i);
            OrderListRespone orderRespone = new OrderListRespone();

            orderRespone.setOrderID(order.getOrderId());

            orderRespone.setNameCompany(order.getCompany().getCompanyName());

            orderRespone.setDateCreate(order.getDateCreate().toString());

            orderRespone.setDateDelivery(order.getDateDelivery().toString());
            String noValidStatus = order.getOrderStatus().toString();
            noValidStatus = noValidStatus.replace("]", "");
            noValidStatus = noValidStatus.replace("[", "");

            switch (noValidStatus) {
                case "PROCESSED":
                    orderRespone.setStatus(OrderStatusRussianLang.В_ОБРАБОТКЕ.toString());
                    break;
                case "ASSEMBLED":
                    orderRespone.setStatus(OrderStatusRussianLang.СОБРАН.toString());
                    break;
                case "BEING_SENT":
                    orderRespone.setStatus(OrderStatusRussianLang.ОТПРАВЛЯЕТСЯ.toString());
                    break;
                case "TOGO":
                    orderRespone.setStatus(OrderStatusRussianLang.В_ПУТИ.toString());
                    break;
                case "DELIVERED":
                    orderRespone.setStatus(OrderStatusRussianLang.ДОСТАВЛЕН.toString());
                    break;
                case "PAIN":
                    orderRespone.setStatus(OrderStatusRussianLang.ОПЛАЧЕН.toString());
                    break;
                case "NOPAIN":
                    orderRespone.setStatus(OrderStatusRussianLang.НЕОПЛАЧЕН.toString());
                    break;
            }

            orderRespone.setAdress(order.getAdress());

            orderRespone.setComment(order.getOrderComment());

            orderRespone.setSumma(order.getOrderSumma());

            orderListRespones.add(orderRespone);
        }
        return orderListRespones;
    }


    public List<OrderListRespone> getOrdersList(String userEmail) {
        User user = userServise.loadUseByEmail(userEmail);
        if(user.getCompany() == null) {
          List<OrderListRespone> orderListRespone = new ArrayList<>();
            System.out.println(orderListRespone);
            return orderListRespone;
        }
        List<Order> listOrder = orderRepository.findByCompany(user.getCompany());
        if (listOrder.isEmpty()) {
           List<OrderListRespone> orderListRespone = new ArrayList<>();
            return  orderListRespone;
        }

        String nameCompany = user.getCompany().getCompanyName();
        List<OrderListRespone> orderListRespones = new ArrayList<>();

        for (int i = 0; i < listOrder.size(); i++) {
            Order order = listOrder.get(i);
            OrderListRespone orderRespone = new OrderListRespone();

            orderRespone.setOrderID(orderRespone.getOrderID());

            orderRespone.setNameCompany(nameCompany);

            orderRespone.setDateCreate(order.getDateCreate().toString());

            orderRespone.setDateDelivery(order.getDateDelivery().toString());
            String noValidStatus = order.getOrderStatus().toString();
            noValidStatus = noValidStatus.replace("]", "");
            noValidStatus = noValidStatus.replace("[", "");

            switch (noValidStatus) {
                case "PROCESSED":
                    orderRespone.setStatus(OrderStatusRussianLang.В_ОБРАБОТКЕ.toString());
                    break;
                case "ASSEMBLED":
                    orderRespone.setStatus(OrderStatusRussianLang.СОБРАН.toString());
                    break;
                case "BEING_SENT":
                    orderRespone.setStatus(OrderStatusRussianLang.ОТПРАВЛЯЕТСЯ.toString());
                    break;
                case "TOGO":
                    orderRespone.setStatus(OrderStatusRussianLang.В_ПУТИ.toString());
                    break;
                case "DELIVERED":
                    orderRespone.setStatus(OrderStatusRussianLang.ДОСТАВЛЕН.toString());
                    break;
                case "PAIN":
                    orderRespone.setStatus(OrderStatusRussianLang.ОПЛАЧЕН.toString());
                    break;
                case "NOPAIN":
                    orderRespone.setStatus(OrderStatusRussianLang.НЕОПЛАЧЕН.toString());
                    break;
            }

            orderRespone.setAdress(order.getAdress());

            orderRespone.setComment(order.getOrderComment());

            orderRespone.setSumma(order.getOrderSumma());

            orderListRespones.add(orderRespone);
        }
        return orderListRespones;
    }


    public OrderOformRespone oformingOrderPosition(CreateOrderRequest createOrderRequest) {
        List<Integer> orderPositionIdListRequest = createOrderRequest.getOrderPositionIdListRequest();
        List<OrderPosition> orderPositionRespones = orderPositionServise.loadingOrderPositionList(orderPositionIdListRequest);

        List<OrderPositionWithDiscountResponse> discountOnOrderPositions = discountMehanickServise.getDiscountOnOrderPositions(orderPositionRespones, orderPositionIdListRequest);

        OrderOformRespone orderOformRespone = new OrderOformRespone();
        orderOformRespone.setAdress(createOrderRequest.getAdress());
        orderOformRespone.setDateDelivery(createOrderRequest.getDateDelivery());
        orderOformRespone.setComment(createOrderRequest.getComment());
        orderOformRespone.setOrderPositionWithDiscountResponses(discountOnOrderPositions);

        return orderOformRespone;

    }

    public Object addNewOrder(String email, OrderOformRequest orderOformRequest) {
        User user = userServise.loadUseByEmail(email);
        if (user.getCompany() == null) {
            List<OrderListRespone> orderListRespone = new ArrayList<>();
            return  orderListRespone;
        }

        dateDeliveryString = orderOformRequest.getDateDelivery();
        LocalDate dateDelivery = LocalDate.parse(dateDeliveryString);


        Company company = user.getCompany();
        Set<OrderStatus> orderStatusSet = new HashSet<>();
        orderStatusSet.add(OrderStatus.PROCESSED);
        Order order = new Order();
        order.setCompany(company);
        order.InstallStartData();
        order.setOrderStatus(orderStatusSet);
        System.out.println(dateDelivery + "<-dateDelivery");
        order.setDateDelivery(dateDelivery);

        order.setOrderComment(orderOformRequest.getComment());
        order.setAdress(orderOformRequest.getAdress());
        order.setOrderPositions(orderOformRequest.getOrderPositionWithDiscountResponses());

        order.setOrderSumma(orderOformRequest.getOrderSumma());
        orderRepository.save(order);
        List<OrderListRespone> ordersList = getOrdersList(email);
        NotificationEmailMessage messageNewOrder = createMessageNewOrder(company, order, user);
        System.out.println(messageNewOrder + " общая комба");
        emailServise.sendSimpleMail(messageNewOrder);


        return ordersList;
    }


    private NotificationEmailMessage createMessageNewOrder(Company company, Order order, User user) {
        MessageFactoryEmailService emailMessage = new MessageFactoryEmailService();

        emailMessage.setCompany(company);
        emailMessage.setOrder(order);
        emailMessage.setUser(user);
        emailMessage.setOrderPositions(orderPositionServise.loadingOrderPositionList(order.getOrderPositions()));

        String textM = emailMessage.textMessagesAssemblingCreateNewOrder();
        String headM = emailMessage.headMessagesAssemblingCreateNewOrder();


        NotificationEmailMessage notificationEmailMessage = new NotificationEmailMessage();
        notificationEmailMessage.setHeaderMessage(headM);
        notificationEmailMessage.setTextMessage(textM);
        notificationEmailMessage.setEmail(giveEmailManager());
        return notificationEmailMessage;
    }

    private String giveEmailManager() {
        Set<Role> roleManager = new HashSet<>();
        roleManager.add(Role.ROLE_FABRIC);
        User user = userServise.loadUseByRole(roleManager);
        System.out.println(user.getUserEmail() + "<- почта");
        return user.getUserEmail();
    }
}