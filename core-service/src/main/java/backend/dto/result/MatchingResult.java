package backend.dto.result;

import backend.model.Order;
import backend.model.Trade;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.Set;

@Getter
@Setter
@AllArgsConstructor
public class MatchingResult {
    private final List<Trade> trades;
    private final Set<Order> modifiedOrders;
}
