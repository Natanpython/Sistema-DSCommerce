package com.devSuperior.DSCommerci.services;

import com.devSuperior.DSCommerci.entities.User;
import com.devSuperior.DSCommerci.services.exceptions.ForbiddenException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    @Autowired
    private UserService userService;

    public void validateSelfOrAdmin(Long userId) {
        User me = userService.authenticated();
       // if ( !me.hasRole("ROLE_ADMIN") && !me.getId().equals(userId)) {
            //throw new ForbiddenException("Access denied");

        //facilitando a logica para os testes.
        if (me.hasRole("ROLE_ADMIN")) {
            return;
        }
        if (!me.getId().equals(userId)) {
            throw new ForbiddenException("Access denied, Should be self admin");
       }


    }
}
