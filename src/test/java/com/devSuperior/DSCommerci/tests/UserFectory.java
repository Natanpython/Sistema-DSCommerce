package com.devSuperior.DSCommerci.tests;

import com.devSuperior.DSCommerci.entities.Role;
import com.devSuperior.DSCommerci.entities.User;

import java.time.LocalDate;

public class UserFectory {

    public static User createClientUser(){
        User user = new User(1L, "Maria Brown", "maria@gmail.com", "988888888", LocalDate.parse("2001-07-25"), "$2a$10$/Ypkx3AmZ2JtPoZD8IYS4uJiLvodKODddKymL99I/FE.kbzWbhNRG");
        user.addRole(new Role(1L, "ROLE_CLIENT"));
        return user;
    }

    public static User createAdminUser(){
        User user = new User(2L, "Alex Green", "alex@gmail.com", "988888888", LocalDate.parse("2001-07-25"), "$2a$10$/Ypkx3AmZ2JtPoZD8IYS4uJiLvodKODddKymL99I/FE.kbzWbhNRG");
        user.addRole(new Role(2L, "ROLE_ADMIN"));
        return user;
    }

    //usuaris customizados
    public static User createCustomClientUser(Long id, String name){
        User user = new User(id, name, "maria@gmail.com", "988888888", LocalDate.parse("2001-07-25"), "$2a$10$/Ypkx3AmZ2JtPoZD8IYS4uJiLvodKODddKymL99I/FE.kbzWbhNRG");
        user.addRole(new Role(1L, "ROLE_CLIENT"));
        return user;
    }

    public static User createCustomAdminUser(Long id, String name){
        User user = new User(id, name, "alex@gmail.com", "988888888", LocalDate.parse("2001-07-25"), "$2a$10$/Ypkx3AmZ2JtPoZD8IYS4uJiLvodKODddKymL99I/FE.kbzWbhNRG");
        user.addRole(new Role(2L, "ROLE_ADMIN"));
        return user;

    }
}
