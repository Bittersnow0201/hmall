package com.hmall.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;

@Data
@Accessors(chain = true)
@Schema(name = "订单创建消息")
public class OrderCreateMessageDTO {
    @Schema(title = "下单用户id")
    private Long userId;
    @Schema(title = "下单商品明细")
    private List<OrderDetailDTO> details;
}
