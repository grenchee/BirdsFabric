package com.Grenche.BirdsFactory.Service;


import com.Grenche.BirdsFactory.DTO.Request.ContactDto;
import com.Grenche.BirdsFactory.DTO.Request.UserDataUpdateRequest;
import com.Grenche.BirdsFactory.DTO.Request.UserRegisterRequest;
import com.Grenche.BirdsFactory.DTO.Respone.ContactCompanyRespone;
import com.Grenche.BirdsFactory.DTO.Respone.DataUserResponseClient;
import com.Grenche.BirdsFactory.Entity.ClassList.CompanyContactPerson;
import com.Grenche.BirdsFactory.Entity.Company;
import com.Grenche.BirdsFactory.Entity.Enum.Role;
import com.Grenche.BirdsFactory.Entity.Enum.Status;
import com.Grenche.BirdsFactory.Entity.User;
import com.Grenche.BirdsFactory.Repository.CompanyRepository;
import com.Grenche.BirdsFactory.Repository.ContactPersonRepository;
import com.Grenche.BirdsFactory.Repository.UserRepository;
import com.Grenche.BirdsFactory.Service.ErrorHandler.AuthError;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@AllArgsConstructor
public class UserServise implements UserDetailsService {


    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private CompanyRepository companyRepository;

    @Autowired
    private ContactPersonRepository contactPersonRepository;





    public User loadUseByRole(Set<Role> userRole) {
        String role = userRole.toString();
        role = role.replace("]", "");
        role = role.replace("[", "");
        Optional<User> userOptional = userRepository.findByRole(role);
        if (userOptional.isEmpty()) {
            User user = new User();
            return user;
        }
        User user = userOptional.get();
        return user;
    }

    public User loadUseByEmail(String email) throws UsernameNotFoundException{
        User user = userRepository.findByUserEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Нету пользователей"));

        System.out.println("активирован user" + user.getUserID());
        return user;
    }


    public User loadUseByCompany(Company company) throws UsernameNotFoundException{
        Optional<User> userOptional = userRepository.findByCompany(company);
        if (userOptional.isEmpty()) {
            User user = new User();
            return user;
        }
        User user = userOptional.get();
        return user;
    }

    public void UpdateDataCompany(UserDataUpdateRequest userDataUpdateRequest, String email) {
        User user = loadUseByEmail(email);
        if (user.getCompany() != null) {
            System.out.println("прошёл проверку");
            Company company = user.getCompany();



            System.out.println("изначальный company" + company.getCompanyID());

            company.setCompanyAdress(userDataUpdateRequest.getAddress());
            company.setCompanyName(userDataUpdateRequest.getCompanyName());
            company.setCompanyENN(userDataUpdateRequest.getInn());

            companyRepository.save(company);

            List<CompanyContactPerson> oldContactPerson = contactPersonRepository.findByCompany(company);
            System.out.println(oldContactPerson);
            List<ContactDto> contactsRequest = userDataUpdateRequest.getContacts();
            if (!oldContactPerson.isEmpty() && !contactsRequest.isEmpty()) {
                    if (oldContactPerson.size() == contactsRequest.size()) {
                        System.out.println("использую 1 цикл");
                        for (int i = 0; i < oldContactPerson.size(); i++ ) {
                            ContactDto contactDto = contactsRequest.get(i);
                            CompanyContactPerson companyContactPerson = oldContactPerson.get(i);
                            companyContactPerson.setCompanyContactPersonName(contactDto.getName());
                            companyContactPerson.setCompanyContactPersonEmail(contactDto.getEmail());
                            companyContactPerson.setCompanyContactPersonPhone(contactDto.getPhone());
                            contactPersonRepository.save(companyContactPerson);
                        }
                    } else if (oldContactPerson.size() < contactsRequest.size()) {
                        System.out.println("использую 2 цикл");
                        int scr = 0;
                        for (int i = 0; i < oldContactPerson.size(); i++ ) {
                            ContactDto contactDto = contactsRequest.get(i);
                            CompanyContactPerson companyContactPerson = oldContactPerson.get(i);
                            companyContactPerson.setCompanyContactPersonName(contactDto.getName());
                            companyContactPerson.setCompanyContactPersonEmail(contactDto.getEmail());
                            companyContactPerson.setCompanyContactPersonPhone(contactDto.getPhone());
                            companyContactPerson.setCompany(company);
                            contactPersonRepository.save(companyContactPerson);
                            scr++;
                        }

                        for (int i = scr;i < contactsRequest.size(); i++ ){
                            ContactDto contactDto = contactsRequest.get(i);
                            CompanyContactPerson companyContactPerson = new CompanyContactPerson();
                            companyContactPerson.setCompanyContactPersonName(contactDto.getName());
                            companyContactPerson.setCompanyContactPersonEmail(contactDto.getEmail());
                            companyContactPerson.setCompanyContactPersonPhone(contactDto.getPhone());
                            companyContactPerson.setCompany(company);
                            contactPersonRepository.save(companyContactPerson);
                        }
                    } else {
                        System.out.println("использую 3 цикл");
                        int cst = 0;
                        for (int i = 0; i < contactsRequest.size(); i++ ) {
                            ContactDto contactDto = contactsRequest.get(i);
                            CompanyContactPerson companyContactPerson = oldContactPerson.get(i);
                            companyContactPerson.setCompanyContactPersonName(contactDto.getName());
                            companyContactPerson.setCompanyContactPersonEmail(contactDto.getEmail());
                            companyContactPerson.setCompanyContactPersonPhone(contactDto.getPhone());
                            contactPersonRepository.save(companyContactPerson);
                            cst++;
                        }
                        for (int i = cst; i < oldContactPerson.size(); i++) {
                            CompanyContactPerson companyContactPerson = oldContactPerson.get(i);
                            contactPersonRepository.delete(companyContactPerson);
                        }
                    }
            } else if (oldContactPerson.isEmpty() && !contactsRequest.isEmpty()) {
                for (ContactDto person : contactsRequest) {
                    CompanyContactPerson companyContactPerson = new CompanyContactPerson();
                    companyContactPerson.setCompanyContactPersonName(person.getName());
                    companyContactPerson.setCompanyContactPersonPhone(person.getPhone());
                    companyContactPerson.setCompanyContactPersonEmail(person.getEmail());
                    System.out.println(company.getCompanyID());
                    companyContactPerson.setCompany(company);
                    contactPersonRepository.save(companyContactPerson);
                }
            } else if (!oldContactPerson.isEmpty() && contactsRequest.isEmpty()) {
                System.out.println("ничё ни надо");
            } else if (oldContactPerson.isEmpty() && contactsRequest.isEmpty()) {
                System.out.println("Спим");
            }else {
                System.out.println("Не известная фигня");
            }


        } else if (user.getCompany() == null) {
            System.out.println("прошёл проверку");
            Company company = new Company();
            company.setCompanyName(userDataUpdateRequest.getCompanyName());
            company.setCompanyAdress(userDataUpdateRequest.getAddress());
            company.setCompanyENN(userDataUpdateRequest.getInn());
            companyRepository.save(company);
            Company userWithCompany = companyRepository.findByCompanyName(userDataUpdateRequest.getCompanyName()).get();
            user.setCompany(userWithCompany);
            userRepository.save(user);


            List<CompanyContactPerson> oldContactPerson = contactPersonRepository.findByCompany(userWithCompany);
            System.out.println(oldContactPerson);
            List<ContactDto> contactsRequest = userDataUpdateRequest.getContacts();
            if (!oldContactPerson.isEmpty() && !contactsRequest.isEmpty()) {
                if (oldContactPerson.size() == contactsRequest.size()) {
                    for (int i = 0; i < oldContactPerson.size(); i++ ) {
                        ContactDto contactDto = contactsRequest.get(i);
                        CompanyContactPerson companyContactPerson = oldContactPerson.get(i);
                        companyContactPerson.setCompanyContactPersonName(contactDto.getName());
                        companyContactPerson.setCompanyContactPersonEmail(contactDto.getEmail());
                        companyContactPerson.setCompanyContactPersonPhone(contactDto.getPhone());
                        contactPersonRepository.save(companyContactPerson);
                    }
                } else if (oldContactPerson.size() < contactsRequest.size()) {
                    for (int i = 0; i < contactsRequest.size(); i++ ) {
                        ContactDto contactDto = contactsRequest.get(i);
                        CompanyContactPerson companyContactPerson = oldContactPerson.get(i);
                        companyContactPerson.setCompanyContactPersonName(contactDto.getName());
                        companyContactPerson.setCompanyContactPersonEmail(contactDto.getEmail());
                        companyContactPerson.setCompanyContactPersonPhone(contactDto.getPhone());
                        companyContactPerson.setCompany(userWithCompany);
                        contactPersonRepository.save(companyContactPerson);
                    }
                } else {
                    int cst = 0;
                    for (int i = 0; i < contactsRequest.size(); i++ ) {
                        ContactDto contactDto = contactsRequest.get(i);
                        CompanyContactPerson companyContactPerson = oldContactPerson.get(i);
                        companyContactPerson.setCompanyContactPersonName(contactDto.getName());
                        companyContactPerson.setCompanyContactPersonEmail(contactDto.getEmail());
                        companyContactPerson.setCompanyContactPersonPhone(contactDto.getPhone());
                        contactPersonRepository.save(companyContactPerson);
                        cst++;
                    }
                    for (int i = cst; i < oldContactPerson.size(); i++) {
                        CompanyContactPerson companyContactPerson = oldContactPerson.get(i);
                        contactPersonRepository.delete(companyContactPerson);
                    }
                }
            } else if (oldContactPerson.isEmpty() && !contactsRequest.isEmpty()) {
                for (ContactDto person : contactsRequest) {
                    CompanyContactPerson companyContactPerson = new CompanyContactPerson();
                    companyContactPerson.setCompanyContactPersonName(person.getName());
                    companyContactPerson.setCompanyContactPersonPhone(person.getPhone());
                    companyContactPerson.setCompanyContactPersonEmail(person.getEmail());
                    System.out.println(company.getCompanyID());
                    companyContactPerson.setCompany(company);
                    contactPersonRepository.save(companyContactPerson);
                }
            } else if (!oldContactPerson.isEmpty() && contactsRequest.isEmpty()) {
                System.out.println("ничё ни надо");
            } else if (oldContactPerson.isEmpty() && contactsRequest.isEmpty()) {
                System.out.println("Спим");
            }else {
                System.out.println("Не известная фигня");
            }
        }

    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String userEname) throws UsernameNotFoundException {
        User user = userRepository.findByUserEmail(userEname)
                .orElseThrow(() -> new UsernameNotFoundException("Нету пользователей"));

        List<SimpleGrantedAuthority> authorities = user.getUserRole().stream()
                .map(role -> new SimpleGrantedAuthority(role.name())) // role.name() вернет "ROLE_USER"
                .toList();

        return new org.springframework.security.core.userdetails.User(
                user.getUserEmail(),
                user.getPassword(),
                authorities
        );
    }

    public List<CompanyContactPerson> giveMeContactList(Company company) {

        List<CompanyContactPerson> listContact = contactPersonRepository.findByCompany(company);

        if (listContact == null){
            return null;
        }
        return listContact;


    }

    public void register(UserRegisterRequest userRegisterRequest) {

        if (checkUserPresence(userRegisterRequest.getUserEmail())){
            System.out.println("вызывается ошибка");
            throw new AuthError("Такой пользователь уже есть",
                    "HAVE EMAIL");
        } else {


            Set<Role> roleBazUser = new HashSet<>();
            if (userRegisterRequest.getUserName().equalsIgnoreCase("менеджер")) {
                roleBazUser.add(Role.ROLE_FABRIC);
            } else {
                roleBazUser.add(Role.ROLE_USER);
            }


            Set<Status> statusBazUser = new HashSet<>();
            statusBazUser.add(Status.WORKS);


            User user = new User();
            user.setUserName(userRegisterRequest.getUserName());
            user.setUserEmail(userRegisterRequest.getUserEmail());
            user.setUserPhone(userRegisterRequest.getUserPhone());
            user.setPassword(passwordEncoder.encode(userRegisterRequest.getPassword()));
            user.setUserRole(roleBazUser);
            user.setUserStatus(statusBazUser);
            userRepository.save(user);
        }
    }


    private boolean checkUserPresence(String email) {

        Optional<User> byUserEmail = userRepository.findByUserEmail(email);
        System.out.println(byUserEmail);

        if (!byUserEmail.isEmpty()) {
            System.out.println("вызывается byUserEmail.isEmpty()");
            return true;
        }
        System.out.println("не вызывается byUserEmail.isEmpty()");
        return false;
    }



    public DataUserResponseClient loadingDataUserClient(String email) {
        User user = loadUseByEmail(email);
        DataUserResponseClient dataUserResponseClient = new DataUserResponseClient();
        List<ContactCompanyRespone> companyRespone = new ArrayList<>();

        dataUserResponseClient.setUserName(user.getUserName());
        dataUserResponseClient.setEmail(user.getUserEmail());
        dataUserResponseClient.setInn(user.getCompany().getCompanyENN());
        dataUserResponseClient.setAddress(user.getCompany().getCompanyAdress());
        dataUserResponseClient.setCompanyName(user.getCompany().getCompanyName());

        List<CompanyContactPerson> companyContactPersonList = user.getCompany().getCompanyContactPersonList();

        for (int i = 0; i < companyContactPersonList.size(); i++) {
            ContactCompanyRespone contactResponse = new ContactCompanyRespone();
            CompanyContactPerson contactPerson = companyContactPersonList.get(i);
            contactResponse.setName(contactPerson.getCompanyContactPersonName());
            contactResponse.setEmail(contactPerson.getCompanyContactPersonEmail());
            contactResponse.setPhone(contactPerson.getCompanyContactPersonPhone());
            companyRespone.add(contactResponse);
        }

        dataUserResponseClient.setContactsResponse(companyRespone);

        return dataUserResponseClient;

    }

}
