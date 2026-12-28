package com.devSuperior.DSCommerci.services;


import com.devSuperior.DSCommerci.entities.User;
import com.devSuperior.DSCommerci.services.exceptions.ForbiddenException;
import com.devSuperior.DSCommerci.tests.UserFectory;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class AuthServiceTests {

    @InjectMocks
    private AuthService service;

    @Mock
    private UserService userService;

    private User admin, selfClient, otherClient;

    @BeforeEach
    void setUp() throws  Exception {

        admin = UserFectory.createAdminUser();
        selfClient = UserFectory.createCustomClientUser(1L, "Bob");
        otherClient = UserFectory.createCustomClientUser(2L, "Ana");


    }

    //verifca se o usuario logado é admin permitinco acesso total aos pedidos.
    @Test
    public void validateSelfOrAdminShouldDoNothingWhenAdminLogged(){

        Mockito.when(userService.authenticated()).thenReturn(admin);

        Long userId = admin.getId();

        Assertions.assertDoesNotThrow(() ->{
            service.validateSelfOrAdmin(userId);
        });
    }

    //caso onde o usuario Client pode acessar seus proprios pedidos com sucesso.
    @Test
    public void validateSelfOrAdminShouldDoNothingWhenSeldLogged(){

        Mockito.when(userService.authenticated()).thenReturn(selfClient);

        Long userId = selfClient.getId();

        Assertions.assertDoesNotThrow(() ->{
            service.validateSelfOrAdmin(userId);
        });
    }

    // caso onde o usuario Client é bloqueado ao tentar acessar pedidos nao dele.
    @Test
    public void validateSelfOrAdminShouldThrowsForbiddenExceptionWhenClientOtherLogged(){

        Mockito.when(userService.authenticated()).thenReturn(selfClient);

        Long userId = otherClient.getId();

        Assertions.assertThrows(ForbiddenException.class, () ->{
            service.validateSelfOrAdmin(userId);
        });

    }
}
