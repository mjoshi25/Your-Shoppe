package com.asmj.marketplace.controller;

import com.asmj.marketplace.chat.ProductConversationRepository;
import com.asmj.marketplace.model.UserAccount;
import com.asmj.marketplace.order.*;
import com.asmj.marketplace.repository.UserAccountRepository;
import java.math.BigDecimal;
import java.security.Principal;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class CustomerHistoryController {
 private final UserAccountRepository users;
 private final MarketplaceOrderRepository orders;
 private final ProductConversationRepository conversations;
 private static final DateTimeFormatter DATE=DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a",Locale.ENGLISH).withZone(ZoneId.of("Asia/Kolkata"));
 public CustomerHistoryController(UserAccountRepository users,MarketplaceOrderRepository orders,ProductConversationRepository conversations){this.users=users;this.orders=orders;this.conversations=conversations;}
 public record PaymentRow(String orderId,String orderNumber,String vendor,String type,String method,BigDecimal amount,String reference,String status,Instant timestamp,String date) {}
 private static String date(Instant time){return time==null?"Date unavailable":DATE.format(time);}
 @GetMapping("/customer/history") public String index(){return "redirect:/customer/history/orders";}
 @GetMapping("/customer/history/{section}") public String history(@PathVariable String section,Principal principal,Model model){
  if(!Set.of("orders","chats","payments").contains(section))return "redirect:/customer/history/orders";
  UserAccount user=users.findByEmailIgnoreCase(principal.getName()).orElseThrow();
  List<MarketplaceOrder> own=orders.findByCustomerUserIdOrderByCreatedAtDesc(user.getId());
  model.addAttribute("section",section);
  if(section.equals("orders"))model.addAttribute("historyOrders",own);
  if(section.equals("chats")){
   model.addAttribute("historyChats",conversations.findByBuyerUserIdOrderByUpdatedAtDesc(user.getId()));
   model.addAttribute("orderChats",own.stream().filter(o->o.getOrderChatMessages()!=null&&!o.getOrderChatMessages().isEmpty()).sorted(Comparator.comparing(MarketplaceOrder::getUpdatedAt,Comparator.nullsLast(Comparator.reverseOrder()))).toList());
  }
  if(section.equals("payments")){
   List<PaymentRow> rows=new ArrayList<>();
   for(MarketplaceOrder o:own){
    List<PaymentTransaction> txs=o.getPaymentTransactions();
    if(!txs.isEmpty()){
     for(PaymentTransaction tx:txs)rows.add(new PaymentRow(o.getId(),o.getOrderNumber(),o.getVendorName(),tx.getType(),tx.getMethod(),tx.getAmount(),tx.getReference(),o.getPaymentStatus()==null?"":o.getPaymentStatus().name(),tx.getRecordedAt(),date(tx.getRecordedAt())));
    }else if(o.getPaymentStatus()!=null){
     rows.add(new PaymentRow(o.getId(),o.getOrderNumber(),o.getVendorName(),"STATUS",o.getPaymentMethod()==null?"":o.getPaymentMethod().name(),o.getPaymentSubmittedAmount()!=null&&o.getPaymentSubmittedAmount().signum()>0?o.getPaymentSubmittedAmount():o.getTotal(),o.getUpiReference(),o.getPaymentStatus().name(),o.getCreatedAt(),date(o.getCreatedAt())));
    }
   }
   rows.sort(Comparator.comparing(PaymentRow::timestamp,Comparator.nullsLast(Comparator.reverseOrder())));
   model.addAttribute("paymentRows",rows);
  }
  return "customer/history";
 }
}
