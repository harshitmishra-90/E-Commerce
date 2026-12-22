package com.harshit.ecommerce.DTO;


import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class OrderRequest {
   private Long productId;
   @NotNull
   @Max(10)
    @Min(1)
    private Integer quantity;
}
