package com.appliances.services;

import com.appliances.appliance.model.Appliance;
import com.appliances.appliance.model.Category;
import com.appliances.appliance.model.PowerType;
import com.appliances.appliance.repository.ApplianceRepository;
import com.appliances.cart.dto.CartDto;
import com.appliances.cart.dto.CartRowDto;
import com.appliances.cart.model.Cart;
import com.appliances.cart.model.CartRow;
import com.appliances.cart.repository.CartRepository;
import com.appliances.cart.service.CartServiceImpl;
import com.appliances.config.MainConfig;
import com.appliances.exception.not_found.ApplianceNotFoundException;
import com.appliances.exception.not_found.UserNotFoundException;
import com.appliances.exception.validation.CartValidationException;
import com.appliances.exception.validation.ValidationException;
import com.appliances.manufacturer.model.Manufacturer;
import com.appliances.user.model.User;
import com.appliances.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.test.context.ContextConfiguration;

import java.math.BigDecimal;
import java.util.LinkedHashSet;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@ContextConfiguration(classes = MainConfig.class)
class CartServiceTest {

    @Mock
    private CartRepository cartRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ApplianceRepository applianceRepository;

    private ModelMapper modelMapper;

    private CartServiceImpl cartService;

    private User user;
    private Appliance appliance;
    private Cart cart;

    @BeforeEach
    void setup() {
        modelMapper = new MainConfig().modelMapper();
        cartService = new CartServiceImpl(cartRepository, userRepository, applianceRepository, modelMapper);
        user = new User();
        user.setId(1L);

        appliance = new Appliance();
        appliance.setId(10L);
        appliance.setQuantityAvailable(5);
        appliance.setManufacturer(new Manufacturer(1L, "LG"));
        appliance.setName("Smart Fridge");
        appliance.setCategory(Category.BIG);
        appliance.setModelCode("FRIDGE2026");
        appliance.setPowerType(PowerType.AC220);
        appliance.setCharacteristic("Energy efficient");
        appliance.setDescription("A modern smart fridge with WiFi connectivity and large capacity.");
        appliance.setPower(500);
        appliance.setPrice(BigDecimal.valueOf(1200.50));

        cart = new Cart();
        cart.setUser(user);
        cart.setCartRowSet(new LinkedHashSet<>());
        cart.setId(1L);
    }

    @Test
    void addProductToCart_newProduct_added() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(applianceRepository.findById(10L)).thenReturn(Optional.of(appliance));
        when(cartRepository.findByUser(user)).thenReturn(Optional.of(cart));
        when(cartRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        CartDto dto = cartService.addProductToCart(1L, 10L);

        assertEquals(1, dto.getCartRowSet().size());
        CartRowDto row = dto.getCartRowSet().iterator().next();
        assertEquals(1, row.getQuantity());
        assertEquals(appliance.getId(), row.getApplianceId());
    }

    @Test
    void addProductToCart_existingProduct_quantityIncreased() {
        CartRow row = new CartRow();
        row.setAppliance(appliance);
        row.setQuantity(2);
        row.setCart(cart);
        cart.getCartRowSet().add(row);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(applianceRepository.findById(10L)).thenReturn(Optional.of(appliance));
        when(cartRepository.findByUser(user)).thenReturn(Optional.of(cart));
        when(cartRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        cartService.addProductToCart(1L, 10L);

        assertEquals(3, row.getQuantity());
    }

    @Test
    void addProductToCart_quantityCappedAtStock() {
        CartRow row = new CartRow();
        row.setAppliance(appliance);
        row.setQuantity(5);
        row.setCart(cart);
        cart.getCartRowSet().add(row);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(applianceRepository.findById(10L)).thenReturn(Optional.of(appliance));
        when(cartRepository.findByUser(user)).thenReturn(Optional.of(cart));
        when(cartRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        cartService.addProductToCart(1L, 10L);

        assertEquals(5, row.getQuantity());
    }

    @Test
    void addProductToCart_outOfStock_throwsException() {
        appliance.setQuantityAvailable(0);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(applianceRepository.findById(10L)).thenReturn(Optional.of(appliance));

        assertThrows(CartValidationException.class,
                () -> cartService.addProductToCart(1L, 10L));
    }

    @Test
    void addProductToCart_applianceNotFound_throwsException() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(applianceRepository.findById(10L)).thenReturn(Optional.empty()); // appliance not found

        ApplianceNotFoundException exception = assertThrows(
                ApplianceNotFoundException.class,
                () -> cartService.addProductToCart(1L, 10L)
        );

        assertEquals("Appliance not found", exception.getMessage());

        verify(cartRepository, never()).save(any());
    }

    @Test
    void removeProductFromCart_removesRow() {
        CartRow row = new CartRow();
        row.setAppliance(appliance);
        row.setQuantity(1);
        row.setCart(cart);
        cart.getCartRowSet().add(row);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(cartRepository.findByUser(user)).thenReturn(Optional.of(cart));
        when(cartRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        cartService.removeProductFromCart(1L, 10L);

        assertTrue(cart.getCartRowSet().isEmpty());
    }

    @Test
    void updateProductQuantity_success() {
        CartRow row = new CartRow();
        row.setAppliance(appliance);
        row.setQuantity(1);
        row.setCart(cart);
        cart.getCartRowSet().add(row);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(cartRepository.findByUser(user)).thenReturn(Optional.of(cart));
        when(cartRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        cartService.updateProductQuantity(1L, 10L, 3);

        assertEquals(3, row.getQuantity());
    }

    @Test
    void updateProductQuantity_lessThanOne_throwsException() {
        assertThrows(ValidationException.class,
                () -> cartService.updateProductQuantity(1L, 10L, 0));
    }

    @Test
    void updateProductQuantity_notInCart_throwsException() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(cartRepository.findByUser(user)).thenReturn(Optional.of(cart));

        assertThrows(CartValidationException.class,
                () -> cartService.updateProductQuantity(1L, 10L, 2));
    }

    @Test
    void updateProductQuantity_exceedsStock_throwsException() {
        CartRow row = new CartRow();
        row.setAppliance(appliance);
        row.setQuantity(1);
        row.setCart(cart);
        cart.getCartRowSet().add(row);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(cartRepository.findByUser(user)).thenReturn(Optional.of(cart));

        assertThrows(CartValidationException.class,
                () -> cartService.updateProductQuantity(1L, 10L, 10));
    }

    @Test
    void getCart_returnsCart() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(cartRepository.findByUser(user)).thenReturn(Optional.of(cart));

        CartDto dto = cartService.getCart(1L);

        assertNotNull(dto);
    }

    @Test
    void clearCart_clearsRows() {
        CartRow row = new CartRow();
        row.setAppliance(appliance);
        row.setQuantity(2);
        row.setCart(cart);
        cart.getCartRowSet().add(row);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(cartRepository.findByUser(user)).thenReturn(Optional.of(cart));
        when(cartRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        cartService.clearCart(1L);

        assertTrue(cart.getCartRowSet().isEmpty());
    }

    @Test
    void userNotFound_throwsException() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class,
                () -> cartService.getCart(1L));
    }

}

