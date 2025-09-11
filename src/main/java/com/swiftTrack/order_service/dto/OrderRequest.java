package com.swiftTrack.order_service.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OrderRequest {
    private String clientId;
    private double total;
}
