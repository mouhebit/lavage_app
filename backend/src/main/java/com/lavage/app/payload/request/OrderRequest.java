package com.lavage.app.payload.request;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class OrderRequest {
    private Long carWashId;
    private String deliveryMode; // PICKUP ou IN_VEHICLE
    private String washSessionId;
    private List<OrderLineRequest> items;

    @Getter
    @Setter
    public static class OrderLineRequest {
        private Long productId;
        private Integer quantity;
    }
}
