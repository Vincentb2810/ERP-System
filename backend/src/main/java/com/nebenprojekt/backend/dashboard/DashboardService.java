package com.nebenprojekt.backend.dashboard;

import com.nebenprojekt.backend.bestellung.OrderService;
import com.nebenprojekt.backend.bestellung.OrderStatus;
import com.nebenprojekt.backend.bestellung.OrderSummaryResponse;
import com.nebenprojekt.backend.bestellung.SalesOrderRepository;
import com.nebenprojekt.backend.dashboard.DashboardResponse.*;
import com.nebenprojekt.backend.lager.ProductRepository;
import com.nebenprojekt.backend.lager.ProductResponse;
import com.nebenprojekt.backend.lager.StockStatus;
import com.nebenprojekt.backend.rechnung.InvoiceResponse;
import com.nebenprojekt.backend.rechnung.InvoiceService;
import com.nebenprojekt.backend.rechnung.InvoiceStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class DashboardService {

    static final int REVENUE_MONTHS = 6;
    static final int RECENT_ORDERS = 5;

    private static final Set<OrderStatus> OPEN_ORDER_STATUSES =
            EnumSet.of(OrderStatus.DRAFT, OrderStatus.CONFIRMED, OrderStatus.SHIPPED);

    private final OrderService orderService;
    private final SalesOrderRepository orderRepository;
    private final InvoiceService invoiceService;
    private final ProductRepository productRepository;

    public DashboardService(OrderService orderService, SalesOrderRepository orderRepository,
            InvoiceService invoiceService, ProductRepository productRepository) {
        this.orderService = orderService;
        this.orderRepository = orderRepository;
        this.invoiceService = invoiceService;
        this.productRepository = productRepository;
    }

    public DashboardResponse build(Set<String> authorities) {
        boolean orders = authorities.contains("ORDER_READ");
        List<OrderSummaryResponse> allOrders = orders ? orderService.findAll() : List.of();

        return new DashboardResponse(
                orders ? orderKpis(allOrders) : null,
                authorities.contains("INVOICE_READ") ? invoiceKpis(invoiceService.findAll()) : null,
                authorities.contains("PRODUCT_READ") ? stockKpis() : null,
                orders && authorities.contains("CUSTOMER_READ")
                        ? allOrders.stream().limit(RECENT_ORDERS).toList()
                        : null);
    }

    private OrderKpis orderKpis(List<OrderSummaryResponse> orders) {
        Map<OrderStatus, Long> counts = countBy(orders, OrderSummaryResponse::status, OrderStatus.class);
        long open = OPEN_ORDER_STATUSES.stream().mapToLong(counts::get).sum();
        return new OrderKpis(open, counts.get(OrderStatus.SHIPPED), counts, revenueByMonth());
    }

    /** Umsatz der letzten Monate bis zum jüngsten Monat mit Aufträgen; Lücken sind 0. */
    private List<MonthlyRevenue> revenueByMonth() {
        Map<YearMonth, BigDecimal> perMonth = orderRepository.findBillableAmounts().stream()
                .collect(Collectors.groupingBy(a -> YearMonth.from(a.date()),
                        Collectors.reducing(BigDecimal.ZERO, SalesOrderRepository.DatedAmount::amount,
                                BigDecimal::add)));
        if (perMonth.isEmpty()) {
            return List.of();
        }
        YearMonth last = Collections.max(perMonth.keySet());
        List<MonthlyRevenue> result = new ArrayList<>();
        for (int i = REVENUE_MONTHS - 1; i >= 0; i--) {
            YearMonth month = last.minusMonths(i);
            result.add(new MonthlyRevenue(month.toString(), perMonth.getOrDefault(month, BigDecimal.ZERO)));
        }
        return result;
    }

    private InvoiceKpis invoiceKpis(List<InvoiceResponse> invoices) {
        Map<InvoiceStatus, Long> counts = countBy(invoices, InvoiceResponse::status, InvoiceStatus.class);
        BigDecimal open = invoices.stream().map(InvoiceResponse::openAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        return new InvoiceKpis(open, counts.get(InvoiceStatus.OVERDUE), counts);
    }

    private StockKpis stockKpis() {
        Map<StockStatus, Long> counts = countBy(
                productRepository.findAllWithStock().stream().map(ProductResponse::from).toList(),
                ProductResponse::stockStatus, StockStatus.class);
        return new StockKpis(counts.get(StockStatus.LOW), counts.get(StockStatus.OUT_OF_STOCK));
    }

    /** Zählt je Enum-Wert, auch Werte ohne Treffer (dann 0), in Enum-Reihenfolge. */
    private static <T, E extends Enum<E>> Map<E, Long> countBy(List<T> items, Function<T, E> key, Class<E> type) {
        Map<E, Long> counts = new EnumMap<>(type);
        for (E value : type.getEnumConstants()) {
            counts.put(value, 0L);
        }
        items.forEach(item -> counts.merge(key.apply(item), 1L, Long::sum));
        return counts;
    }
}
