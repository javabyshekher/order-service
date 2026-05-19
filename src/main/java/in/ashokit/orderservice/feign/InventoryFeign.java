package in.ashokit.orderservice.feign;

import in.ashokit.orderservice.dto.InventoryResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Component
@FeignClient(name = "INVENTORY-SERVICE")
public interface InventoryFeign {
    @GetMapping(value="/api/inventory")
    List<InventoryResponse> getInventory(@RequestParam List<String> skuCodes);
}
