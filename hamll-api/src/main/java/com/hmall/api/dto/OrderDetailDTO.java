package com.hmall.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
@Schema(name = "订单明细条目")
public class OrderDetailDTO {
    @Schema(title = "商品id")
    private Long itemId;
    @Schema(title = "商品购买数量")
    private Integer num;
}