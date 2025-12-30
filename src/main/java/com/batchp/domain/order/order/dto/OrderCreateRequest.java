package com.batchp.domain.order.order.dto;

import com.batchp.domain.order.orderItem.dto.OrderItemRequest;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

@Getter
@NoArgsConstructor
public class OrderCreateRequest {

    @NotEmpty
    private List<OrderItemRequest> orderItems;

}
