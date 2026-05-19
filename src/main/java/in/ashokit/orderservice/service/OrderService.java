package in.ashokit.orderservice.service;


import in.ashokit.orderservice.dto.InventoryResponse;
import in.ashokit.orderservice.dto.OrderLineItemsDto;
import in.ashokit.orderservice.dto.OrderRequest;
import in.ashokit.orderservice.feign.InventoryFeign;
import in.ashokit.orderservice.model.Order;
import in.ashokit.orderservice.model.OrderLineItems;
import in.ashokit.orderservice.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderService {
    @Autowired
    private InventoryFeign inventoryFeign;

    private final OrderRepository orderRepository;

    //private final WebClient.Builder webClientBuilder;

    public String placeOrder(OrderRequest orderRequest) {

        Order order = getOrderObject(orderRequest);

        //collecting all skuCodes from the order which user requested
        List<String> skuCodes = order.getOrderLineItemsList().stream()
                .map(OrderLineItems::getSkuCode).toList();

        List<InventoryResponse> inventoryResponseList = inventoryFeign.getInventory(skuCodes);

        boolean allProductsInStock = inventoryResponseList.stream().allMatch(InventoryResponse::getIsInStock);

        List<OrderLineItems> orderLineItemsList = order.getOrderLineItemsList();
        boolean flag = false;
        for(OrderLineItems orderLineItems : orderLineItemsList) {
            long count = inventoryResponseList.stream()
                    .filter(inventory ->orderLineItems.getSkuCode().equals(inventory.getSkuCode()) && orderLineItems.getQuantity()<=inventory.getQuantity())
                    .count();
            if (count > 0)
                flag = true;
            else
                flag = false;
        }

        if (!allProductsInStock || !flag) {
            return "Out of stock. Please try later!";
        } else {
            orderRepository.save(order);
            return "Order placed successfully";
        }

        //check in inventory if that order is available in stock or not
        /*Mono<String> mono = webClientBuilder.build().get()
                .uri("http://INVENTORY-SERVICE/api/inventory",
                        uriBuilder -> uriBuilder.queryParam("skuCode", skuCodes).build())
                .retrieve()
                .bodyToMono(InventoryResponse[].class)
                .map(inventoryResponseArray -> {

                    boolean allProductsInStock =
                            Arrays.stream(inventoryResponseArray)
                                    .allMatch(InventoryResponse::getIsInStock);
                    List<OrderLineItems> orderLineItemsList = order.getOrderLineItemsList();
                    boolean flag = false;
                    for(OrderLineItems orderLineItems : orderLineItemsList) {
                        long count = Arrays.stream(inventoryResponseArray)
                                .filter(inventory ->orderLineItems.getSkuCode().equals(inventory.getSkuCode()) && orderLineItems.getQuantity()<=inventory.getQuantity())
                                .count();
                        if (count > 0)
                            flag = true;
                        else
                            flag = false;
                    }

                    if (!allProductsInStock || !flag) {
                        return "Out of stock, please try again later...";
                    } else {
                        orderRepository.save(order);
                        return "Order Placed Successfully";

                    }
                });
        return mono;*/

    }

    private Order getOrderObject(OrderRequest orderRequest) {
        List<OrderLineItems> orderLineItems = orderRequest.getOrderLineItemsListDto()
                .stream()
                .map(this::mapToOrderLineItem)
                .toList();
        return Order.builder()
                .orderNumber(UUID.randomUUID().toString())
                .orderLineItemsList(orderLineItems)
                .build();
    }

    private OrderLineItems mapToOrderLineItem(OrderLineItemsDto orderLineItemsDto) {
        return OrderLineItems.builder()
                .skuCode(orderLineItemsDto.getSkuCode())
                .price(orderLineItemsDto.getPrice())
                .quantity(orderLineItemsDto.getQuantity())
                .build();
    }

}
