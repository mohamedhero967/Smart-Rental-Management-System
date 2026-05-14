package com.srms.backend.controller;

// تأكد من الـ Imports دي لأنها رايحة للمجلدات اللي في صورتك
import com.srms.backend.patterns.singleton.AppConfig;
import com.srms.backend.patterns.factory.PropertyFactory;
import com.srms.backend.patterns.facade.RentalFacade;
import com.srms.backend.patterns.decorator.FurnishedDecorator;
import com.srms.backend.patterns.decorator.PriceCalculator;
import com.srms.backend.model.*;
import com.srms.backend.repository.*;
import com.srms.backend.strategy.PaymentContext;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "*", allowedHeaders = "*") // ضيف allowedHeaders
public class AdminManagementController {

    private final PropertyRepository propertyRepository;
    private final ContractRepository contractRepository;
    private final PaymentRepository paymentRepository;
    private final UserRepository userRepository;
    private final NotificationRepository notificationRepository;
    private final PaymentContext paymentContext;
    private final RentalFacade rentalFacade;

    // الـ Constructor لربط كل الروابط
    public AdminManagementController(PropertyRepository propertyRepository,
                                     ContractRepository contractRepository,
                                     PaymentRepository paymentRepository,
                                     UserRepository userRepository,
                                     NotificationRepository notificationRepository,
                                     PaymentContext paymentContext,
                                     RentalFacade rentalFacade) {
        this.propertyRepository = propertyRepository;
        this.contractRepository = contractRepository;
        this.paymentRepository = paymentRepository;
        this.userRepository = userRepository;
        this.notificationRepository = notificationRepository;
        this.paymentContext = paymentContext;
        this.rentalFacade = rentalFacade;
    }

    @GetMapping("/properties")
    public List<PropertyEntity> getAllProperties() { return propertyRepository.findAll(); }

    @GetMapping("/contracts")
    public List<ContractEntity> getAllContracts() { return contractRepository.findAll(); }

    @GetMapping("/payments")
    public List<PaymentEntity> getAllPayments() { return paymentRepository.findAll(); }

    @GetMapping("/tenants")
    public List<UserEntity> getAllTenants() {
        return userRepository.findAll().stream().filter(u -> "TENANT".equals(u.getRole())).toList();
    }

    @PostMapping("/properties/add")
    public PropertyEntity addProperty(@RequestBody Map<String, Object> payload) {
        String type = (String) payload.get("type");
        String title = (String) payload.get("title");
        Double price = Double.parseDouble(payload.get("pricePerMonth").toString());

        // بينادي على الـ Factory اللي جوه مجلد patterns.factory
        return propertyRepository.save(PropertyFactory.createProperty(type, title, price));
    }

    @PostMapping("/contracts/create")
    public ResponseEntity<String> createContract(@RequestParam Long tenantId, @RequestParam Long propertyId, @RequestParam int months) {
        // بينادي على الـ Facade اللي جوه مجلد patterns.facade
        rentalFacade.performFullRental(propertyId, tenantId, months);
        return ResponseEntity.ok("Success");
    }

    @PostMapping("/payments/process")
    public ResponseEntity<PaymentEntity> processPayment(@RequestParam Long contractId, @RequestParam String method) {
        ContractEntity contract = contractRepository.findById(contractId).orElseThrow();
        paymentContext.setPaymentStrategy(method);
        paymentContext.executePayment(contract.getTotalAmount(), contractId);

        PaymentEntity payment = new PaymentEntity();
        payment.setContractId(contractId);
        payment.setAmount(contract.getTotalAmount());
        payment.setPaymentMethod(method.toUpperCase());
        payment.setPaymentDate(LocalDateTime.now());
        return ResponseEntity.ok(paymentRepository.save(payment));
    }

    // الميثود دي هتستخدم الـ PriceCalculator والـ FurnishedDecorator
    @GetMapping("/properties/price-check/{id}")
    public ResponseEntity<String> checkFurnishedPrice(@PathVariable Long id) {
        PropertyEntity prop = propertyRepository.findById(id).orElseThrow();
        double basePrice = prop.getPricePerMonth();

        // هنا استخدمنا الـ Decorator فعلياً
        PriceCalculator furnishedCalculator = new FurnishedDecorator();
        double totalWithFurniture = furnishedCalculator.calculate(basePrice);

        return ResponseEntity.ok("السعر العادي: " + basePrice + " | السعر لو مفروشة: " + totalWithFurniture);
    }

    @GetMapping("/info")
    public String getInfo() {
        return AppConfig.getInstance().getSystemName(); // Singleton usage
    }
    // ميثود جلب التنبيهات
    @GetMapping("/notifications")
    public List<NotificationEntity> getAllNotifications() {
        return notificationRepository.findAll();
    }

    @PostMapping("/public/book")
    public ResponseEntity<Void> sendBookingRequest(@RequestBody Map<String, String> requestData) {
        String name = requestData.get("name");
        String phone = requestData.get("phone");
        String property = requestData.get("property");

        NotificationEntity notification = new NotificationEntity();
        notification.setUserRole("ADMIN");
        notification.setMessage("طلب حجز جديد من الويب: [" + name + "] للمكان: [" + property + "]. تليفون: " + phone);
        notification.setCreatedAt(LocalDateTime.now());

        notificationRepository.save(notification);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/tenants/add")
    public UserEntity addTenant(@RequestBody UserEntity tenant) {
        // نضمن إن الدور دائماً TENANT مهما بعت العميل
        tenant.setRole("TENANT");
        return userRepository.save(tenant);
    }



}