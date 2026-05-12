package in.ashokit.orderservice.service;


import in.ashokit.orderservice.dto.InventoryResponse;
import in.ashokit.orderservice.dto.OrderLineItemsDto;
import in.ashokit.orderservice.dto.OrderRequest;
import in.ashokit.orderservice.model.Order;
import in.ashokit.orderservice.model.OrderLineItems;
import in.ashokit.orderservice.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;

    private final WebClient.Builder webClientBuilder;

    public Mono<String> placeOrder(OrderRequest orderRequest) {

        Order order = getOrderObject(orderRequest);

        //collecting all skuCodes from the order which user requested
        List<String> skuCodes = order.getOrderLineItemsList().stream()
                .map(OrderLineItems::getSkuCode).toList();

        //check in inventory if that order is available in stock or not
        Mono<String> mono = webClientBuilder.build().get()
                .uri("http://localhost:9192/api/inventory",
                        uriBuilder -> uriBuilder.queryParam("skuCode", skuCodes).build())
                .retrieve()
                .bodyToMono(InventoryResponse[].class)
                .map(inventoryResponseArray -> {

                    boolean allProductsInStock =
                            Arrays.stream(inventoryResponseArray)
                                    .allMatch(InventoryResponse::getIsInStock);
                    if (!allProductsInStock) {
                        return "Out of stock, please try again later...";
                    } else {
                        orderRepository.save(order);
                        return "Order Placed successfully!!";

                    }
                });
        return mono;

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
