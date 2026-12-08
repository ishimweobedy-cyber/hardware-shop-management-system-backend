package com.hardwareshop.hardware_shop_management_system.config;

import com.hardwareshop.hardware_shop_management_system.entity.*;
import com.hardwareshop.hardware_shop_management_system.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Component
public class DataSeeder implements CommandLineRunner {

    private final ProductGroupRepository productGroupRepository;
    private final CounterRepository counterRepository;
    private final SalespersonRepository salespersonRepository;
    private final CustomerRepository customerRepository;
    private final SalesOrderRepository salesOrderRepository;
    private final SoldItemRepository soldItemRepository;

    public DataSeeder(ProductGroupRepository productGroupRepository,
                      CounterRepository counterRepository,
                      SalespersonRepository salespersonRepository,
                      CustomerRepository customerRepository,
                      SalesOrderRepository salesOrderRepository,
                      SoldItemRepository soldItemRepository) {
        this.productGroupRepository = productGroupRepository;
        this.counterRepository = counterRepository;
        this.salespersonRepository = salespersonRepository;
        this.customerRepository = customerRepository;
        this.salesOrderRepository = salesOrderRepository;
        this.soldItemRepository = soldItemRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        ProductGroup plumbing = ensureProductGroup("Plumbing");
        ProductGroup electrical = ensureProductGroup("Electrical");
        ProductGroup paints = ensureProductGroup("Paints");
        ProductGroup handTools = ensureProductGroup("Hand Tools");

        Counter c1 = ensureCounter(1, "Counter One");
        Counter c2 = ensureCounter(2, "Counter Two");
        Counter c3 = ensureCounter(3, "Counter Three");
        ensureCounter(4, "Counter Four");

        if (salespersonRepository.count() == 0) {
            createSalesperson("Agasaro", "Aline", "0788454675", c1, List.of(plumbing, electrical));
            createSalesperson("Ishimwe", "Obed", "0788377914", c2, List.of(paints));
            createSalesperson("Ishimwe", "Melissa", "0780138022", c3, List.of(handTools));
        } else {
            for (Salesperson sp : salespersonRepository.findAll()) {
                if (sp.getProductGroups() == null || sp.getProductGroups().isEmpty()) {
                    sp.setProductGroups(new ArrayList<>(List.of(handTools)));
                    salespersonRepository.save(sp);
                }
            }
        }

        if (customerRepository.count() == 0) {
            createCustomer("Jean", "Ishimwe", "0783214567", "jean@gmail.com");
            createCustomer("Marie", "Ishimwe", "0783214568", "marie@gmail.com");
            createCustomer("Peter", "Mugisha", "0783214569", "peter@gmail.com");
            createCustomer("Grace", "Uwera", "0783214570", "grace@gmail.com");
            createCustomer("David", "Nkusi", "0783214571", "david@gmail.com");
        } else if (customerRepository.findAll().stream().noneMatch(c -> "0783214567".equals(c.getPhone()))) {
            createCustomer("Eric", "Ishimwe", "0783214567", "eric@gmail.com");
        }

        List<Customer> customers = customerRepository.findAll();
        List<Salesperson> salespersons = salespersonRepository.findAll();

        if (!customers.isEmpty() && !salespersons.isEmpty()) {
            Customer cust1 = customers.get(0);
            Customer cust2 = customers.size() > 1 ? customers.get(1) : cust1;
            Customer cust3 = customers.size() > 2 ? customers.get(2) : cust1;
            Customer cust4 = customers.size() > 3 ? customers.get(3) : cust1;
            Customer cust5 = customers.size() > 4 ? customers.get(4) : cust1;

            Salesperson sp1 = salespersons.get(0);
            Salesperson sp2 = salespersons.size() > 1 ? salespersons.get(1) : sp1;
            Salesperson sp3 = salespersons.size() > 2 ? salespersons.get(2) : sp1;

            LocalDate today = LocalDate.now();

            if (salesOrderRepository.count() == 0) {
                SalesOrder deliveredOrder = createOrder("REF-001", today.minusDays(2), SalesOrderStatus.DELIVERED, 160.0, cust1, sp1);
                createOrder("REF-002", today.minusDays(1), SalesOrderStatus.DELIVERED, 200.0, cust2, sp2);
                createOrder("REF-003", today, SalesOrderStatus.REJECTED, 120.0, cust3, sp3);
                createOrder("REF-004", today.plusDays(1), SalesOrderStatus.PACKED, 250.0, cust4, sp1);
                createOrder("REF-005", today.plusDays(2), SalesOrderStatus.PLACED, 180.0, cust5, sp2);
                createOrder("REF-006", today.plusDays(3), SalesOrderStatus.PLACED, 310.0, cust1, sp3);

                if (soldItemRepository.count() == 0) {
                    SoldItem item = new SoldItem();
                    item.setItemName("Cement 50kg");
                    item.setRemarks("Delivered to site");
                    item.setQuantity(20);
                    item.setSoldDate(today.minusDays(2));
                    item.setSalesOrder(deliveredOrder);
                    soldItemRepository.save(item);
                }
            } else {
                List<SalesOrder> existing = salesOrderRepository.findAll();
                long futureCount = existing.stream()
                        .filter(o -> o.getOrderDate() != null && o.getOrderDate().isAfter(today))
                        .count();
                if (futureCount < 2) {
                    ensureOrder("REF-FUTURE-1", today.plusDays(2), SalesOrderStatus.PLACED, 190.0, cust1, sp1);
                    ensureOrder("REF-FUTURE-2", today.plusDays(4), SalesOrderStatus.PACKED, 240.0, cust2, sp2);
                }
                if (existing.stream().noneMatch(o -> o.getStatus() == SalesOrderStatus.DELIVERED)) {
                    ensureOrder("REF-DEL-1", today.minusDays(1), SalesOrderStatus.DELIVERED, 210.0, cust1, sp1);
                }
                if (existing.stream().noneMatch(o -> o.getStatus() == SalesOrderStatus.PACKED)) {
                    ensureOrder("REF-PACK-1", today.plusDays(3), SalesOrderStatus.PACKED, 220.0, cust2, sp2);
                }
                if (existing.stream().noneMatch(o -> o.getStatus() == SalesOrderStatus.REJECTED)) {
                    ensureOrder("REF-REJ-1", today, SalesOrderStatus.REJECTED, 130.0, cust3, sp3);
                }
            }
        }
    }

    private ProductGroup ensureProductGroup(String name) {
        return productGroupRepository.findAll().stream()
                .filter(pg -> pg.getName() != null && pg.getName().equalsIgnoreCase(name))
                .findFirst()
                .orElseGet(() -> {
                    ProductGroup pg = new ProductGroup();
                    pg.setName(name);
                    return productGroupRepository.save(pg);
                });
    }

    private Counter ensureCounter(int number, String name) {
        return counterRepository.findByCounterNumber(number)
                .orElseGet(() -> {
                    Counter c = new Counter();
                    c.setCounterNumber(number);
                    c.setName(name);
                    return counterRepository.save(c);
                });
    }

    private void createSalesperson(String firstName, String lastName, String phone, Counter counter, List<ProductGroup> groups) {
        Salesperson sp = new Salesperson();
        sp.setFirstName(firstName);
        sp.setLastName(lastName);
        sp.setPhone(phone);
        sp.setCounter(counter);
        sp.setProductGroups(new ArrayList<>(groups));
        salespersonRepository.save(sp);
    }

    private void createCustomer(String firstName, String lastName, String phone, String email) {
        Customer c = new Customer();
        c.setFirstName(firstName);
        c.setLastName(lastName);
        c.setPhone(phone);
        c.setEmail(email);
        customerRepository.save(c);
    }

    private SalesOrder createOrder(String reference, LocalDate date, SalesOrderStatus status, double total, Customer customer, Salesperson salesperson) {
        SalesOrder o = new SalesOrder();
        o.setReference(reference);
        o.setOrderDate(date);
        o.setStatus(status);
        o.setTotalAmount(total);
        o.setCustomer(customer);
        o.setSalesperson(salesperson);
        return salesOrderRepository.save(o);
    }

    private void ensureOrder(String reference, LocalDate date, SalesOrderStatus status, double total, Customer customer, Salesperson salesperson) {
        boolean exists = salesOrderRepository.findAll().stream()
                .anyMatch(o -> reference.equals(o.getReference()));
        if (!exists) {
            createOrder(reference, date, status, total, customer, salesperson);
        }
    }
}
