package com.appliances.aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;

@Aspect
@Component
@Slf4j
public class BusinessLoggingAspect {
    @Before("execution(* com.appliances.cart.service.CartService.addProductToCart(..))")
    public void logBeforeAddProductToCart(JoinPoint joinPoint) { log.info("BUSINESS: Adding product to cart"); }

    @AfterReturning(
            pointcut = "execution(* com.appliances.cart.service.CartService.addProductToCart(..))",
            returning = "result"
    )
    public void logAfterAddProductToCart(JoinPoint joinPoint, Object result) {
        log.info("BUSINESS: Product added to cart - {}", result);
    }

    @AfterThrowing(pointcut = "execution(* com.appliances.cart.service.CartService.addProductToCart(..))", throwing = "exception")
    public void logAfterFailedAddProductToCart(JoinPoint joinPoint, Exception exception) {
        log.warn("BUSINESS: Failed to add to cart - {}", exception.getMessage());
    }

    @Before("execution(* com.appliances.cart.service.CartService.removeProductFromCart(..))")
    public void logBeforeRemoveProductFromCart(JoinPoint joinPoint) { log.info("BUSINESS: Removing product from cart"); }

    @AfterReturning(
            pointcut = "execution(* com.appliances.cart.service.CartService.removeProductFromCart(..))",
            returning = "result"
    )
    public void logAfterRemoveProductFromCart(JoinPoint joinPoint, Object result) {
        log.info("BUSINESS: Product removed from cart - {}", result);
    }

    @AfterThrowing(pointcut = "execution(* com.appliances.cart.service.CartService.removeProductFromCart(..))", throwing = "exception")
    public void logAfterFailedRemoveProductFromCart(JoinPoint joinPoint, Exception exception) {
        log.warn("BUSINESS: Failed to remove product from cart - {}", exception.getMessage());
    }

    @Before("execution(* com.appliances.cart.service.CartService.updateProductQuantity(..))")
    public void logBeforeUpdateProductQuantity(JoinPoint joinPoint) { log.info("BUSINESS: Updating product quantity in cart"); }

    @AfterReturning(
            pointcut = "execution(* com.appliances.cart.service.CartService.updateProductQuantity(..))",
            returning = "result"
    )
    public void logAfterUpdateProductQuantity(JoinPoint joinPoint, Object result) {
        log.info("BUSINESS: Product quantity updated in cart - {}", result);
    }

    @AfterThrowing(pointcut = "execution(* com.appliances.cart.service.CartService.updateProductQuantity(..))", throwing = "exception")
    public void logAfterFailedUpdateProductQuantity(JoinPoint joinPoint, Exception exception) {
        log.warn("BUSINESS: Failed to update product quantity in cart - {}", exception.getMessage());
    }

    @Before("execution(* com.appliances.cart.service.CartService.getCart(..))")
    public void logBeforeGetCart(JoinPoint joinPoint) { log.info("BUSINESS: Getting cart"); }

    @AfterReturning(
            pointcut = "execution(* com.appliances.cart.service.CartService.getCart(..))",
            returning = "result"
    )
    public void logAfterGetCart(JoinPoint joinPoint, Object result) {
        log.info("BUSINESS: Cart received - {}", result);
    }

    @AfterThrowing(pointcut = "execution(* com.appliances.cart.service.CartService.getCart(..))", throwing = "exception")
    public void logAfterFailedGetCart(JoinPoint joinPoint, Exception exception) {
        log.warn("BUSINESS: Failed to get cart - {}", exception.getMessage());
    }

    @Before("execution(* com.appliances.appliance.service.ApplianceService.createAppliance(..))")
    public void logBeforeCreateAppliance(JoinPoint joinPoint) { log.info("BUSINESS: Creating appliance"); }

    @AfterReturning(
            pointcut = "execution(* com.appliances.appliance.service.ApplianceService.createAppliance(..))",
            returning = "result"
    )
    public void logAfterCreateAppliance(JoinPoint joinPoint, Object result) {
        log.info("BUSINESS: Appliance created - {}", result);
    }

    @AfterThrowing(pointcut = "execution(* com.appliances.appliance.service.ApplianceService.createAppliance(..))", throwing = "exception")
    public void logAfterFailedCreateAppliance(JoinPoint joinPoint, Exception exception) {
        log.warn("BUSINESS: Failed to create appliance - {}", exception.getMessage());
    }

    @Before("execution(* com.appliances.appliance.service.ApplianceService.updateApplianceById(..))")
    public void logBeforeUpdateAppliance(JoinPoint joinPoint) { log.info("BUSINESS: Updating appliance"); }

    @AfterReturning(
            pointcut = "execution(* com.appliances.appliance.service.ApplianceService.updateApplianceById(..))",
            returning = "result"
    )
    public void logAfterUpdateAppliance(JoinPoint joinPoint, Object result) {
        log.info("BUSINESS: Appliance updated - {}", result);
    }

    @AfterThrowing(pointcut = "execution(* com.appliances.appliance.service.ApplianceService.updateApplianceById(..))", throwing = "exception")
    public void logAfterFailedUpdateAppliance(JoinPoint joinPoint, Exception exception) {
        log.warn("BUSINESS: Failed to update appliance - {}", exception.getMessage());
    }

    @Before("execution(* com.appliances.appliance.service.ApplianceService.deleteApplianceById(..))")
    public void logBeforeDeleteAppliance(JoinPoint joinPoint) { log.info("BUSINESS: Deleting appliance"); }

    @AfterReturning(
            pointcut = "execution(* com.appliances.appliance.service.ApplianceService.deleteApplianceById(..))"
    )
    public void logAfterDeleteAppliance(JoinPoint joinPoint) {
        log.info("BUSINESS: Appliance deleted");
    }

    @AfterThrowing(pointcut = "execution(* com.appliances.appliance.service.ApplianceService.deleteApplianceById(..))", throwing = "exception")
    public void logAfterFailedDeleteAppliance(JoinPoint joinPoint, Exception exception) {
        log.warn("BUSINESS: Failed to delete appliance - {}", exception.getMessage());
    }

    @Before("execution(* com.appliances.appliance.service.ApplianceService.getApplianceById(..))")
    public void logBeforeGetAppliance(JoinPoint joinPoint) { log.info("BUSINESS: Getting appliance"); }

    @AfterReturning(
            pointcut = "execution(* com.appliances.appliance.service.ApplianceService.getApplianceById(..))",
            returning = "result"
    )
    public void logAfterGetAppliance(JoinPoint joinPoint, Object result) {
        log.info("BUSINESS: Appliance received - {}", result);
    }

    @AfterThrowing(pointcut = "execution(* com.appliances.appliance.service.ApplianceService.getApplianceById(..))", throwing = "exception")
    public void logAfterFailedGetAppliance(JoinPoint joinPoint, Exception exception) {
        log.warn("BUSINESS: Failed to get appliance - {}", exception.getMessage());
    }

    @Before("execution(* com.appliances.appliance.service.ApplianceService.getAllAppliances(..))")
    public void logBeforeGetAppliances(JoinPoint joinPoint) { log.info("BUSINESS: Getting appliances"); }

    @AfterReturning(
            pointcut = "execution(* com.appliances.appliance.service.ApplianceService.getAllAppliances(..))",
            returning = "result"
    )
    public void logAfterGetAppliances(JoinPoint joinPoint, Object result) {
        log.info("BUSINESS: Appliances received - {}", result);
    }

    @AfterThrowing(pointcut = "execution(* com.appliances.appliance.service.ApplianceService.getAllAppliances(..))", throwing = "exception")
    public void logAfterFailedGetAppliances(JoinPoint joinPoint, Exception exception) {
        log.warn("BUSINESS: Failed to get appliances - {}", exception.getMessage());
    }

    @Before("execution(* com.appliances.appliance.service.ApplianceService.getAppliancesRowsCount(..))")
    public void logBeforeGetAppliancesRowsCount(JoinPoint joinPoint) { log.info("BUSINESS: Getting appliances rows count"); }

    @AfterReturning(
            pointcut = "execution(* com.appliances.appliance.service.ApplianceService.getAppliancesRowsCount(..))",
            returning = "result"
    )
    public void logAfterGetAppliancesRowsCount(JoinPoint joinPoint, Object result) {
        log.info("BUSINESS: Appliances rows count received - {}", result);
    }

    @AfterThrowing(pointcut = "execution(* com.appliances.appliance.service.ApplianceService.getAppliancesRowsCount(..))", throwing = "exception")
    public void logAfterFailedGetAppliancesRowsCount(JoinPoint joinPoint, Exception exception) {
        log.warn("BUSINESS: Failed to get appliances rows count - {}", exception.getMessage());
    }

    @Before("execution(* com.appliances.appliance.service.ApplianceService.getCountByManufacturerId(..))")
    public void logBeforeGetCountByManufacturerId(JoinPoint joinPoint) { log.info("BUSINESS: Getting appliances rows count by manufacturer"); }

    @AfterReturning(
            pointcut = "execution(* com.appliances.appliance.service.ApplianceService.getCountByManufacturerId(..))",
            returning = "result"
    )
    public void logAfterGetCountByManufacturerId(JoinPoint joinPoint, Object result) {
        log.info("BUSINESS: Appliances rows count by manufacturer received - {}", result);
    }

    @Before("execution(* com.appliances.manufacturer.service.ManufacturerService.createManufacturer(..))")
    public void logBeforeCreateManufacturer(JoinPoint joinPoint) { log.info("BUSINESS: Creating manufacturer"); }

    @AfterReturning(
            pointcut = "execution(* com.appliances.manufacturer.service.ManufacturerService.createManufacturer(..))",
            returning = "result"
    )
    public void logAfterCreateManufacturer(JoinPoint joinPoint, Object result) {
        log.info("BUSINESS: Manufacturer created - {}", result);
    }

    @AfterThrowing(pointcut = "execution(* com.appliances.manufacturer.service.ManufacturerService.createManufacturer(..))", throwing = "exception")
    public void logAfterFailedCreateManufacturer(JoinPoint joinPoint, Exception exception) {
        log.warn("BUSINESS: Failed to create manufacturer - {}", exception.getMessage());
    }

    @Before("execution(* com.appliances.manufacturer.service.ManufacturerService.updateManufacturerById(..))")
    public void logBeforeUpdateManufacturer(JoinPoint joinPoint) { log.info("BUSINESS: Updating manufacturer"); }

    @AfterReturning(
            pointcut = "execution(* com.appliances.manufacturer.service.ManufacturerService.updateManufacturerById(..))",
            returning = "result"
    )
    public void logAfterUpdateManufacturer(JoinPoint joinPoint, Object result) {
        log.info("BUSINESS: Manufacturer updated - {}", result);
    }

    @AfterThrowing(pointcut = "execution(* com.appliances.manufacturer.service.ManufacturerService.updateManufacturerById(..))", throwing = "exception")
    public void logAfterFailedUpdateManufacturer(JoinPoint joinPoint, Exception exception) {
        log.warn("BUSINESS: Failed to update manufacturer - {}", exception.getMessage());
    }

    @Before("execution(* com.appliances.manufacturer.service.ManufacturerService.deleteManufacturerById(..))")
    public void logBeforeDeleteManufacturer(JoinPoint joinPoint) { log.info("BUSINESS: Deleting manufacturer"); }

    @AfterReturning(
            pointcut = "execution(* com.appliances.manufacturer.service.ManufacturerService.deleteManufacturerById(..))"
    )
    public void logAfterDeleteManufacturer(JoinPoint joinPoint) {
        log.info("BUSINESS: Manufacturer deleted");
    }

    @AfterThrowing(pointcut = "execution(* com.appliances.manufacturer.service.ManufacturerService.deleteManufacturerById(..))", throwing = "exception")
    public void logAfterFailedDeleteManufacturer(JoinPoint joinPoint, Exception exception) {
        log.warn("BUSINESS: Failed to delete manufacturer - {}", exception.getMessage());
    }

    @Before("execution(* com.appliances.manufacturer.service.ManufacturerService.getManufacturerDtoById(..))")
    public void logBeforeGetManufacturer(JoinPoint joinPoint) { log.info("BUSINESS: Getting manufacturer"); }

    @AfterReturning(
            pointcut = "execution(* com.appliances.manufacturer.service.ManufacturerService.getManufacturerDtoById(..))",
            returning = "result"
    )
    public void logAfterGetManufacturer(JoinPoint joinPoint, Object result) {
        log.info("BUSINESS: Manufacturer received - {}", result);
    }

    @AfterThrowing(pointcut = "execution(* com.appliances.manufacturer.service.ManufacturerService.getManufacturerDtoById(..))", throwing = "exception")
    public void logAfterFailedGetManufacturer(JoinPoint joinPoint, Exception exception) {
        log.warn("BUSINESS: Failed to get manufacturer - {}", exception.getMessage());
    }

    @Before("execution(* com.appliances.manufacturer.service.ManufacturerService.getManufacturersWithPagination(..))")
    public void logBeforeGetManufacturers(JoinPoint joinPoint) { log.info("BUSINESS: Getting manufacturers"); }

    @AfterReturning(
            pointcut = "execution(* com.appliances.manufacturer.service.ManufacturerService.getManufacturersWithPagination(..))",
            returning = "result"
    )
    public void logAfterGetManufacturers(JoinPoint joinPoint, Object result) {
        log.info("BUSINESS: Manufacturers received - {}", result);
    }

    @AfterThrowing(pointcut = "execution(* com.appliances.manufacturer.service.ManufacturerService.getManufacturersWithPagination(..))", throwing = "exception")
    public void logAfterFailedGetManufacturers(JoinPoint joinPoint, Exception exception) {
        log.warn("BUSINESS: Failed to get manufacturers - {}", exception.getMessage());
    }

    @Before("execution(* com.appliances.manufacturer.service.ManufacturerService.getManufacturersRowsCount(..))")
    public void logBeforeGetManufacturersRowsCount(JoinPoint joinPoint) { log.info("BUSINESS: Getting manufacturers rows count"); }

    @AfterReturning(
            pointcut = "execution(* com.appliances.manufacturer.service.ManufacturerService.getManufacturersRowsCount(..))",
            returning = "result"
    )
    public void logAfterGetManufacturersRowsCount(JoinPoint joinPoint, Object result) {
        log.info("BUSINESS: Manufacturers rows count received - {}", result);
    }

    @AfterThrowing(pointcut = "execution(* com.appliances.manufacturer.service.ManufacturerService.getManufacturersRowsCount(..))", throwing = "exception")
    public void logAfterFailedGetManufacturersRowsCount(JoinPoint joinPoint, Exception exception) {
        log.warn("BUSINESS: Failed to get manufacturers rows count - {}", exception.getMessage());
    }

    @Before("execution(* com.appliances.manufacturer.service.ManufacturerService.getManufacturers(..))")
    public void logBeforeGetAllManufacturers(JoinPoint joinPoint) { log.info("BUSINESS: Getting all manufacturers"); }

    @AfterReturning(
            pointcut = "execution(* com.appliances.manufacturer.service.ManufacturerService.getManufacturers(..))",
            returning = "result"
    )
    public void logAfterGetAllManufacturers(JoinPoint joinPoint, Object result) {
        log.info("BUSINESS: All manufacturers received - {}", result);
    }

    @AfterThrowing(pointcut = "execution(* com.appliances.manufacturer.service.ManufacturerService.getManufacturers(..))", throwing = "exception")
    public void logAfterFailedGetAllManufacturers(JoinPoint joinPoint, Exception exception) {
        log.warn("BUSINESS: Failed to get all manufacturers - {}", exception.getMessage());
    }

    @Before("execution(* com.appliances.order.service.OrderService.createOrder(..))")
    public void logBeforeCreateOrder(JoinPoint joinPoint) { log.info("BUSINESS: Creating order"); }

    @AfterReturning(
            pointcut = "execution(* com.appliances.order.service.OrderService.createOrder(..))",
            returning = "result"
    )
    public void logAfterCreateOrder(JoinPoint joinPoint, Object result) {
        log.info("BUSINESS: Order created - {}", result);
    }

    @AfterThrowing(pointcut = "execution(* com.appliances.order.service.OrderService.createOrder(..))", throwing = "exception")
    public void logAfterFailedCreateOrder(JoinPoint joinPoint, Exception exception) {
        log.warn("BUSINESS: Failed to create order - {}", exception.getMessage());
    }

    @Before("execution(* com.appliances.order.service.OrderService.validateOrderAndGetTotalPrice(..))")
    public void logBeforeValidateOrder(JoinPoint joinPoint) { log.info("BUSINESS: Validating order"); }

    @AfterReturning(
            pointcut = "execution(* com.appliances.order.service.OrderService.validateOrderAndGetTotalPrice(..))",
            returning = "result"
    )
    public void logAfterValidateOrder(JoinPoint joinPoint, Object result) {
        log.info("BUSINESS: Order validated - {}", result);
    }

    @AfterThrowing(pointcut = "execution(* com.appliances.order.service.OrderService.validateOrderAndGetTotalPrice(..))", throwing = "exception")
    public void logAfterFailedValidateOrder(JoinPoint joinPoint, Exception exception) {
        log.warn("BUSINESS: Failed to validate order - {}", exception.getMessage());
    }

    @Before("execution(* com.appliances.order.service.OrderService.deleteOrder(..))")
    public void logBeforeDeleteOrder(JoinPoint joinPoint) { log.info("BUSINESS: Deleting order"); }

    @AfterReturning(
            pointcut = "execution(* com.appliances.order.service.OrderService.deleteOrder(..))"
    )
    public void logAfterValidateOrder(JoinPoint joinPoint) {
        log.info("BUSINESS: Order deleted");
    }

    @AfterThrowing(pointcut = "execution(* com.appliances.order.service.OrderService.deleteOrder(..))", throwing = "exception")
    public void logAfterFailedDeleteOrder(JoinPoint joinPoint, Exception exception) {
        log.warn("BUSINESS: Failed to delete order - {}", exception.getMessage());
    }

    @Before("execution(* com.appliances.order.service.OrderService.updateOrderStatus(..))")
    public void logBeforeUpdateOrder(JoinPoint joinPoint) { log.info("BUSINESS: Updating order"); }

    @AfterReturning(
            pointcut = "execution(* com.appliances.order.service.OrderService.updateOrderStatus(..))",
            returning = "result"
    )
    public void logAfterUpdateOrder(JoinPoint joinPoint, Object result) {
        log.info("BUSINESS: Order updated - {}", result);
    }

    @AfterThrowing(pointcut = "execution(* com.appliances.order.service.OrderService.updateOrderStatus(..))", throwing = "exception")
    public void logAfterFailedUpdateOrder(JoinPoint joinPoint, Exception exception) {
        log.warn("BUSINESS: Failed to update order - {}", exception.getMessage());
    }

    @Before("execution(* com.appliances.order.service.OrderService.getOrderById(..))")
    public void logBeforeGetOrder(JoinPoint joinPoint) { log.info("BUSINESS: Getting order"); }

    @AfterReturning(
            pointcut = "execution(* com.appliances.order.service.OrderService.getOrderById(..))",
            returning = "result"
    )
    public void logAfterGetOrder(JoinPoint joinPoint, Object result) {
        log.info("BUSINESS: Order received - {}", result);
    }

    @AfterThrowing(pointcut = "execution(* com.appliances.order.service.OrderService.getOrderById(..))", throwing = "exception")
    public void logAfterFailedGetOrder(JoinPoint joinPoint, Exception exception) {
        log.warn("BUSINESS: Failed to get order - {}", exception.getMessage());
    }

    @Before("execution(* com.appliances.order.service.OrderService.getAllOrders(..))")
    public void logBeforeGetAllOrders(JoinPoint joinPoint) { log.info("BUSINESS: Getting orders"); }

    @AfterReturning(
            pointcut = "execution(* com.appliances.order.service.OrderService.getAllOrders(..))",
            returning = "result"
    )
    public void logAfterGetAllOrders(JoinPoint joinPoint, Object result) {
        log.info("BUSINESS: Orders received - {}", result);
    }

    @AfterThrowing(pointcut = "execution(* com.appliances.order.service.OrderService.getAllOrders(..))", throwing = "exception")
    public void logAfterFailedGetAllOrders(JoinPoint joinPoint, Exception exception) {
        log.warn("BUSINESS: Failed to get orders - {}", exception.getMessage());
    }

    @Before("execution(* com.appliances.order.service.OrderService.getAllOrdersByUserId(..))")
    public void logBeforeGetAllOrdersByUser(JoinPoint joinPoint) { log.info("BUSINESS: Getting orders by user"); }

    @AfterReturning(
            pointcut = "execution(* com.appliances.order.service.OrderService.getAllOrdersByUserId(..))",
            returning = "result"
    )
    public void logAfterGetAllOrdersByUser(JoinPoint joinPoint, Object result) {
        log.info("BUSINESS: Orders by user received - {}", result);
    }

    @AfterThrowing(pointcut = "execution(* com.appliances.order.service.OrderService.getAllOrdersByUserId(..))", throwing = "exception")
    public void logAfterFailedGetAllOrdersByUser(JoinPoint joinPoint, Exception exception) {
        log.warn("BUSINESS: Failed to get orders by user - {}", exception.getMessage());
    }

    @Before("execution(* com.appliances.order.service.OrderService.getAllOrdersRowsCount(..))")
    public void logBeforeGetAllOrdersRowsCount(JoinPoint joinPoint) { log.info("BUSINESS: Getting orders rows count"); }

    @AfterReturning(
            pointcut = "execution(* com.appliances.order.service.OrderService.getAllOrdersRowsCount(..))",
            returning = "result"
    )
    public void logAfterGetAllOrdersRowsCount(JoinPoint joinPoint, Object result) {
        log.info("BUSINESS: Orders rows count received - {}", result);
    }

    @AfterThrowing(pointcut = "execution(* com.appliances.order.service.OrderService.getAllOrdersRowsCount(..))", throwing = "exception")
    public void logAfterFailedGetAllOrdersRowsCount(JoinPoint joinPoint, Exception exception) {
        log.warn("BUSINESS: Failed to get orders rows count - {}", exception.getMessage());
    }

    @Before("execution(* com.appliances.order.service.OrderService.getAllOrdersCountByUserId(..))")
    public void logBeforeGetAllOrdersRowsCountByUser(JoinPoint joinPoint) { log.info("BUSINESS: Getting orders rows count by user"); }

    @AfterReturning(
            pointcut = "execution(* com.appliances.order.service.OrderService.getAllOrdersCountByUserId(..))",
            returning = "result"
    )
    public void logAfterGetAllOrdersRowsCountByUser(JoinPoint joinPoint, Object result) {
        log.info("BUSINESS: Orders rows count by user received - {}", result);
    }

    @AfterThrowing(pointcut = "execution(* com.appliances.order.service.OrderService.getAllOrdersCountByUserId(..))", throwing = "exception")
    public void logAfterFailedGetAllOrdersRowsCountByUser(JoinPoint joinPoint, Exception exception) {
        log.warn("BUSINESS: Failed to get orders rows count by user - {}", exception.getMessage());
    }

    @Before("execution(* com.appliances.shipment_details.service.ShipmentDetailsService.getLastShipmentDetails(..))")
    public void logBeforeGetLastShipmentDetails(JoinPoint joinPoint) { log.info("BUSINESS: Getting last shipment details"); }

    @AfterReturning(
            pointcut = "execution(* com.appliances.shipment_details.service.ShipmentDetailsService.getLastShipmentDetails(..))",
            returning = "result"
    )
    public void logAfterGetLastShipmentDetails(JoinPoint joinPoint, Object result) {
        log.info("BUSINESS: Last shipment details received - {}", result);
    }

    @AfterThrowing(pointcut = "execution(* com.appliances.shipment_details.service.ShipmentDetailsService.getLastShipmentDetails(..))", throwing = "exception")
    public void logAfterFailedGetLastShipmentDetails(JoinPoint joinPoint, Exception exception) {
        log.warn("BUSINESS: Failed to get last shipment details - {}", exception.getMessage());
    }

    @Before("execution(* com.appliances.shipment_details.service.ShipmentDetailsService.addShipmentDetails(..))")
    public void logBeforeAddShipmentDetails(JoinPoint joinPoint) { log.info("BUSINESS: Adding shipment details"); }

    @AfterReturning(
            pointcut = "execution(* com.appliances.shipment_details.service.ShipmentDetailsService.addShipmentDetails(..))",
            returning = "result"
    )
    public void logAfterAddShipmentDetails(JoinPoint joinPoint, Object result) {
        log.info("BUSINESS: Added shipment details - {}", result);
    }

    @AfterThrowing(pointcut = "execution(* com.appliances.shipment_details.service.ShipmentDetailsService.addShipmentDetails(..))", throwing = "exception")
    public void logAfterFailedAddShipmentDetails(JoinPoint joinPoint, Exception exception) {
        log.warn("BUSINESS: Failed to add shipment details - {}", exception.getMessage());
    }

    @Before("execution(* com.appliances.user.service.UserService.createEmployee(..))")
    public void logBeforeCreateUser(JoinPoint joinPoint) { log.info("BUSINESS: Creating employee"); }

    @AfterReturning(
            pointcut = "execution(* com.appliances.user.service.UserService.createEmployee(..))",
            returning = "result"
    )
    public void logAfterCreateUser(JoinPoint joinPoint, Object result) {
        log.info("BUSINESS: Employee created - {}", result);
    }

    @AfterThrowing(pointcut = "execution(* com.appliances.user.service.UserService.createEmployee(..))", throwing = "exception")
    public void logAfterFailedCreateUser(JoinPoint joinPoint, Exception exception) {
        log.warn("BUSINESS: Failed to create employee - {}", exception.getMessage());
    }

    @Before("execution(* com.appliances.user.service.UserService.updateUserById(..))")
    public void logBeforeUpdateUser(JoinPoint joinPoint) { log.info("BUSINESS: Updating user"); }

    @AfterReturning(
            pointcut = "execution(* com.appliances.user.service.UserService.updateUserById(..))",
            returning = "result"
    )
    public void logAfterUpdateUser(JoinPoint joinPoint, Object result) {
        log.info("BUSINESS: User updated - {}", result);
    }

    @AfterThrowing(pointcut = "execution(* com.appliances.user.service.UserService.updateUserById(..))", throwing = "exception")
    public void logAfterFailedUpdateUser(JoinPoint joinPoint, Exception exception) {
        log.warn("BUSINESS: Failed to update user - {}", exception.getMessage());
    }

    @Before("execution(* com.appliances.user.service.UserService.deleteUserById(..))")
    public void logBeforeDeleteUser(JoinPoint joinPoint) { log.info("BUSINESS: Deleting user"); }

    @AfterReturning(
            pointcut = "execution(* com.appliances.user.service.UserService.deleteUserById(..))"
    )
    public void logAfterDeleteUser(JoinPoint joinPoint) {
        log.info("BUSINESS: User deleted");
    }

    @AfterThrowing(pointcut = "execution(* com.appliances.user.service.UserService.deleteUserById(..))", throwing = "exception")
    public void logAfterFailedDeleteUser(JoinPoint joinPoint, Exception exception) {
        log.warn("BUSINESS: Failed to delete user - {}", exception.getMessage());
    }

    @Before("execution(* com.appliances.user.service.UserService.getUserById(..))")
    public void logBeforeGetUser(JoinPoint joinPoint) { log.info("BUSINESS: Getting user"); }

    @AfterReturning(
            pointcut = "execution(* com.appliances.user.service.UserService.getUserById(..))",
            returning = "result"
    )
    public void logAfterGetUser(JoinPoint joinPoint, Object result) {
        log.info("BUSINESS: User received - {}", result);
    }

    @AfterThrowing(pointcut = "execution(* com.appliances.user.service.UserService.getUserById(..))", throwing = "exception")
    public void logAfterFailedGetUser(JoinPoint joinPoint, Exception exception) {
        log.warn("BUSINESS: Failed to get user - {}", exception.getMessage());
    }

    @Before("execution(* com.appliances.user.service.UserService.getUserByEmail(..))")
    public void logBeforeGetUserByEmail(JoinPoint joinPoint) { log.info("BUSINESS: Getting user by email"); }

    @AfterReturning(
            pointcut = "execution(* com.appliances.user.service.UserService.getUserByEmail(..))",
            returning = "result"
    )
    public void logAfterGetUserByEmail(JoinPoint joinPoint, Object result) {
        log.info("BUSINESS: User received by email - {}", result);
    }

    @AfterThrowing(pointcut = "execution(* com.appliances.user.service.UserService.getUserByEmail(..))", throwing = "exception")
    public void logAfterFailedGetUserByEmail(JoinPoint joinPoint, Exception exception) {
        log.warn("BUSINESS: Failed to get user by email - {}", exception.getMessage());
    }

    @Before("execution(* com.appliances.user.service.UserService.getUsersWithPagination(..))")
    public void logBeforeGetAllUsers(JoinPoint joinPoint) { log.info("BUSINESS: Getting users"); }

    @AfterReturning(
            pointcut = "execution(* com.appliances.user.service.UserService.getUsersWithPagination(..))",
            returning = "result"
    )
    public void logAfterGetAllUsers(JoinPoint joinPoint, Object result) {
        log.info("BUSINESS: Users received - {}", result);
    }

    @AfterThrowing(pointcut = "execution(* com.appliances.user.service.UserService.getUsersWithPagination(..))", throwing = "exception")
    public void logAfterFailedGetAllUsers(JoinPoint joinPoint, Exception exception) {
        log.warn("BUSINESS: Failed to get users - {}", exception.getMessage());
    }

    @Before("execution(* com.appliances.user.service.UserService.getUsersRowsCount(..))")
    public void logBeforeGetAllUsersRowsCount(JoinPoint joinPoint) { log.info("BUSINESS: Getting users rows count"); }

    @AfterReturning(
            pointcut = "execution(* com.appliances.user.service.UserService.getUsersRowsCount(..))",
            returning = "result"
    )
    public void logAfterGetAllUsersRowsCount(JoinPoint joinPoint, Object result) {
        log.info("BUSINESS: Users rows count received - {}", result);
    }

    @AfterThrowing(pointcut = "execution(* com.appliances.user.service.UserService.getUsersRowsCount(..))", throwing = "exception")
    public void logAfterFailedGetAllUsersRowsCount(JoinPoint joinPoint, Exception exception) {
        log.warn("BUSINESS: Failed to get users rows count - {}", exception.getMessage());
    }
}
