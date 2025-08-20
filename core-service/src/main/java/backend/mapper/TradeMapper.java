package backend.mapper;

import backend.dto.response.TradeResponse;
import backend.model.Trade;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.List;

/**
 * MapStruct mapper for Trade-related DTOs and entities
 */
@Mapper(
    componentModel = "spring",
    unmappedTargetPolicy = ReportingPolicy.ERROR
)
public interface TradeMapper {
    
    /**
     * Convert Trade entity to TradeResponse DTO
     * 
     * @param trade The trade entity
     * @return TradeResponse DTO
     */
    @Mapping(target = "tradeId", source = "id")
    @Mapping(target = "totalValue", expression = "java(trade.getTotalValue())")
    TradeResponse toTradeResponse(Trade trade);
    
    /**
     * Convert list of Trade entities to list of TradeResponse DTOs
     * 
     * @param trades List of trade entities
     * @return List of TradeResponse DTOs
     */
    List<TradeResponse> toTradeResponseList(List<Trade> trades);
}
