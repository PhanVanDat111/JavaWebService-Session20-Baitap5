package com.example.bt5.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import lombok.RequiredArgsConstructor;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.example.bt5.client.QrGeneratorClient;
import com.example.bt5.dto.BookingResult;
import com.example.bt5.dto.CheckoutItemRequest;
import com.example.bt5.dto.CheckoutRequest;
import com.example.bt5.dto.QrCodeRequest;
import com.example.bt5.dto.QrCodeResponse;
import com.example.bt5.entity.BookingItem;
import com.example.bt5.entity.BookingOrder;
import com.example.bt5.entity.BookingStatus;
import com.example.bt5.entity.FanAccount;
import com.example.bt5.entity.TicketCategory;
import com.example.bt5.repository.BookingOrderRepository;
import com.example.bt5.repository.FanAccountRepository;
import com.example.bt5.repository.TicketCategoryRepository;

@Service
@RequiredArgsConstructor
public class BookingService {
    private final FanAccountRepository fanAccountRepository;
    private final TicketCategoryRepository ticketCategoryRepository;
    private final BookingOrderRepository bookingOrderRepository;
    private final QrGeneratorClient qrGeneratorClient;

    public BookingResult checkout(CheckoutRequest request) {
        FanAccount fanAccount = currentFan();
        Map<Long, Integer> quantityMap = request.items().stream()
                .collect(Collectors.toMap(CheckoutItemRequest::ticketCategoryId, CheckoutItemRequest::quantity, Integer::sum));

        List<TicketCategory> categories = ticketCategoryRepository.findAllById(quantityMap.keySet());
        if (categories.size() != quantityMap.size()) {
            throw new IllegalArgumentException("Có hạng vé không tồn tại");
        }

        boolean invalidQuantity = categories.stream()
                .anyMatch(category -> quantityMap.get(category.getId()) > category.getRemainingQuantity());
        if (invalidQuantity) {
            throw new IllegalArgumentException("Số lượng vé vượt quá tồn kho");
        }

        BigDecimal totalAmount = categories.stream()
                .map(category -> category.getPrice().multiply(BigDecimal.valueOf(quantityMap.get(category.getId()))))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BookingOrder order = bookingOrderRepository.save(BookingOrder.builder()
                .fan(fanAccount)
                .totalAmount(totalAmount)
                .status(BookingStatus.PENDING_QR)
                .build());

        List<BookingItem> bookingItems = categories.stream()
                .map(category -> {
                    int quantity = quantityMap.get(category.getId());
                    category.setRemainingQuantity(category.getRemainingQuantity() - quantity);
                    return BookingItem.builder()
                            .order(order)
                            .ticketCategory(category)
                            .quantity(quantity)
                            .subTotal(category.getPrice().multiply(BigDecimal.valueOf(quantity)))
                            .build();
                })
                .toList();

        order.setItems(bookingItems);

        try {
            QrCodeResponse qrCodeResponse = qrGeneratorClient.generate(new QrCodeRequest(order.getId(), fanAccount.getEmail()));
            order.setQrCodeUrl(qrCodeResponse.qrCodeUrl());
            order.setStatus(BookingStatus.SUCCESS);
        } catch (Exception ex) {
            order.setQrCodeUrl(null);
            order.setStatus(BookingStatus.PENDING_QR);
        }

        ticketCategoryRepository.saveAll(categories);
        bookingOrderRepository.save(order);
        return new BookingResult(order.getId(), order.getTotalAmount(), order.getQrCodeUrl(), order.getStatus().name());
    }

    private FanAccount currentFan() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return fanAccountRepository.findByEmail(email).orElseThrow();
    }
}
