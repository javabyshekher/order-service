package in.ashokit.orderservice.controller;


import in.ashokit.orderservice.dto.OrderRequest;
import in.ashokit.orderservice.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/order")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService ;

   @PostMapping("/create")
   @ResponseStatus(HttpStatus.CREATED)
   public Mono<String> placeOrder(@RequestBody OrderRequest orderRequest) {
       return orderService.placeOrder(orderRequest) ;
   }

}
