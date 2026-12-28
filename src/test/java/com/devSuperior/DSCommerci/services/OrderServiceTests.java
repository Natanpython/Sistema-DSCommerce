package com.devSuperior.DSCommerci.services;

import com.devSuperior.DSCommerci.dto.OrderDTO;
import com.devSuperior.DSCommerci.entities.Order;
import com.devSuperior.DSCommerci.entities.OrderItem;
import com.devSuperior.DSCommerci.entities.Product;
import com.devSuperior.DSCommerci.entities.User;
import com.devSuperior.DSCommerci.repositories.OrderItemRepository;
import com.devSuperior.DSCommerci.repositories.OrderRepository;
import com.devSuperior.DSCommerci.repositories.ProductRepository;
import com.devSuperior.DSCommerci.services.exceptions.ForbiddenException;
import com.devSuperior.DSCommerci.services.exceptions.ResourceNotFoundException;
import com.devSuperior.DSCommerci.tests.OrderFactory;
import com.devSuperior.DSCommerci.tests.ProductFactory;
import com.devSuperior.DSCommerci.tests.UserFectory;
import jakarta.persistence.EntityNotFoundException;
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
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.ArrayList;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class OrderServiceTests {

    @InjectMocks
    private OrderService service;

    @Mock
    private OrderRepository repository;

    @Mock
    private AuthService authService;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private OrderItemRepository orderItemRepository;

    @Mock
    private UserService userService;

    private Long existingOrderId, nonExistingOrderId;
    private Long existingProductId, nonExistingProductId;
    private Order order;
    private Product product;
    private OrderDTO orderDTO;
    private User admin, client;


    @BeforeEach
    void setUp() throws Exception {

        existingOrderId = 1L;
        nonExistingOrderId = 2L;

        existingProductId = 1L;
        nonExistingProductId = 2L;

        admin = UserFectory.createCustomAdminUser(1L, "Jef");
        client = UserFectory.createCustomClientUser(2L, "Marcos");

        order = OrderFactory.createOrder(client);

        orderDTO = new OrderDTO(order);

        product = ProductFactory.createProduct();

        Mockito.when(repository.findById(existingOrderId)).thenReturn(Optional.of(order));
        Mockito.when(repository.findById(nonExistingOrderId)).thenReturn(Optional.empty());

        Mockito.when(productRepository.getReferenceById(existingProductId)).thenReturn(product);
        Mockito.when(productRepository.getReferenceById(nonExistingProductId)).thenThrow(EntityNotFoundException.class);

        Mockito.when(repository.save(any())).thenReturn(order);

        Mockito.when(orderItemRepository.saveAll(any())).thenReturn(new ArrayList<>(order.getItems()));

    }

    //deve retornar um pedido existente quando o admin estiver logado.
    @Test
    public void findByIdShouldReturnOrderDTOWhenIdExistsAndAdminLogged(){

        Mockito.doNothing().when(authService).validateSelfOrAdmin(any());

        OrderDTO result = service.findById(existingOrderId);

        Assertions.assertNotNull(result);
        Assertions.assertEquals(result.getId(), existingOrderId);

    }

    // deve retornar sucesso para o Client acessando os seus próprios pedidos
    @Test
    public void findByIdShouldReturnOrderDTOWhenIdExistsAndClientLogged(){

        Mockito.doNothing().when(authService).validateSelfOrAdmin(any());

        OrderDTO result = service.findById(existingOrderId);

        Assertions.assertNotNull(result);
        Assertions.assertEquals(result.getId(), existingOrderId);

    }

    //Lança exerção quando um Client tenta acessar pedidos de outro Client.
    @Test
    public void findByIdShouldThrowsForbiddenExceptionWhenIdExistsAndOtherClientLogged(){

        Mockito.doThrow(ForbiddenException.class).when(authService).validateSelfOrAdmin(any());

        Assertions.assertThrows(ForbiddenException.class, () ->{
            OrderDTO result = service.findById(existingOrderId);
        });
    }

    //Retorna exerção quando o id do pedido não existe.
    @Test
    public void findByIdShouldThrowsResourceNotFoundExceptionWhenIdDoesNotExist(){

        Mockito.doNothing().when(authService).validateSelfOrAdmin(any());

        Assertions.assertThrows(ResourceNotFoundException.class, () ->{
            OrderDTO result = service.findById(nonExistingOrderId);
        });

    }

    // salvar novo pedido com o usuário ADMIN logado.
    @Test
    public void insertShouldReturnOrderDTOWhenAdminLogged(){

        Mockito.when(userService.authenticated()).thenReturn(admin);

        OrderDTO result = service.insert(orderDTO);

        Assertions.assertNotNull(result);
    }

    // salvar novo pedido com o usuário CLIENT logado.
    @Test
    public void insertShouldReturnOrderDTOWhenClientLogged(){

        Mockito.when(userService.authenticated()).thenReturn(client);

        OrderDTO result = service.insert(orderDTO);

        Assertions.assertNotNull(result);
    }

    //retorna erro quando o usuário tenta salva novo pedido não estando logado.
    @Test
    public void insertShouldThrowsUsernameNotFoundExceptionWhenUserNotLogged(){

        Mockito.doThrow(UsernameNotFoundException.class).when(userService).authenticated();

        order.setClient(new User());
        orderDTO = new OrderDTO(order);

        Assertions.assertThrows(UsernameNotFoundException.class, () ->{
            OrderDTO result = service.insert(orderDTO);
        });
    }

    //retorna exerção quando o Id do produto nao existir.
    @Test
    public void insertShouldThrowsEntityNotFoundExceptionWhenOrderProductIdDoesNotExist(){

        Mockito.when(userService.authenticated()).thenReturn(client);

        product.setId(nonExistingProductId);
        OrderItem orderItem = new OrderItem(order, product, 2, 10.0);
        order.getItems().add(orderItem);

        orderDTO = new OrderDTO(order);

        Assertions.assertThrows(EntityNotFoundException.class, () -> {
            OrderDTO result = service.insert(orderDTO);
        });
    }

}
