package com.devSuperior.DSCommerci.services;


import com.devSuperior.DSCommerci.dto.UserDTO;
import com.devSuperior.DSCommerci.entities.User;
import com.devSuperior.DSCommerci.projections.UserDetailsProjection;
import com.devSuperior.DSCommerci.repositories.UserRepository;
import com.devSuperior.DSCommerci.tests.UserDetailsFactory;
import com.devSuperior.DSCommerci.tests.UserFectory;
import com.devSuperior.DSCommerci.util.CustomUserUtil;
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
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class UserServiceTests {

    @InjectMocks
    private UserService service;

    @Mock
    private UserRepository repository;

    @Mock
    private CustomUserUtil userUtil;

    private String existingUsername, nonexistingUsername;
    private User user;

    private List<UserDetailsProjection> userDetails;


    @BeforeEach
    void setUp() throws  Exception {
        existingUsername = "maria@gmail.com";
        nonexistingUsername = "user@gmail.com";

        user = UserFectory.createCustomClientUser(1l, existingUsername);
        userDetails = UserDetailsFactory.createCustomAdminUser(existingUsername);

        Mockito.when(repository.searchUserAndRolesByEmail(existingUsername)).thenReturn(userDetails);
        Mockito.when(repository.searchUserAndRolesByEmail(nonexistingUsername)).thenReturn(new ArrayList<>());

        Mockito.when(repository.findByEmail(existingUsername)).thenReturn(Optional.of(user));
        Mockito.when(repository.findByEmail(nonexistingUsername)).thenReturn(Optional.empty());

    }

    //Retorna usuario existente.
    @Test
    public void loadUserBynameShouldReturnUserDetailsWhenUserExistis(){
        UserDetails result = service.loadUserByUsername(existingUsername);

        Assertions.assertNotNull(result);
        Assertions.assertEquals(result.getUsername(), existingUsername);
    }

    //retorna usuario inexistente.
    @Test
    public void loadUserByUsernameShouldThrowUsernameNotFoundExceptionWhenUserDoesNotExistis(){
        Assertions.assertThrows(UsernameNotFoundException.class, () ->{
            service.loadUserByUsername(nonexistingUsername);
        });
    }

    //Pegando usuario logado
    @Test
    public void authenticatedShouldReturnUserWhenUserExists(){

        Mockito.when(userUtil.getLoggedUserName()).thenReturn(existingUsername);

        User result = service.authenticated();

        Assertions.assertNotNull(result);
        Assertions.assertEquals(result.getUsername(), existingUsername);

    }

    //Usuario inexistente na Authentication.
    @Test
    public void authenticatedShouldThrowUsernameNotFoundExceptionWhenUserDoesNotExist(){

        Mockito.doThrow(ClassCastException.class).when(userUtil).getLoggedUserName();

        Assertions.assertThrows(UsernameNotFoundException.class, () ->{
            service.authenticated();
        });
    }

    //GetMe deve retornar usuario logado, quando estiver autenticado.
    @Test
    public void getMeShouldReturnUserDTOWhenUserAuthenticated(){

        UserService spyUserService = Mockito.spy(service);
        Mockito.doReturn(user).when(spyUserService).authenticated();

        UserDTO result = spyUserService.getMe();

        Assertions.assertNotNull(result);
        Assertions.assertEquals(result.getEmail(), existingUsername);
    }

    //GetMe retorna erro quando o usuario nao estiver autenticado.
    @Test
    public void getMeShouldThrowUsernameNotFoundExceptionWhenUserDoesNotExist(){

        UserService spyUserService = Mockito.spy(service);

        Mockito.doThrow(UsernameNotFoundException.class).when(spyUserService).authenticated();

        Assertions.assertThrows(UsernameNotFoundException.class, () ->{
            UserDTO result = spyUserService.getMe();
        });
    }
}
