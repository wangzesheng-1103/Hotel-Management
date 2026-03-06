package com.hotel.controller;

import com.hotel.dto.Result;
import com.hotel.entity.Customer;
import com.hotel.service.CustomerService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/customers")
@RequiredArgsConstructor
public class CustomerController {
    private final CustomerService customerService;
    
    @GetMapping
    public Result<List<Customer>> getAllCustomers() {
        return Result.success(customerService.getAllCustomers());
    }
    
    @GetMapping("/{id}")
    public Result<Customer> getCustomerById(@PathVariable Long id) {
        return Result.success(customerService.getCustomerById(id));
    }
    
    @GetMapping("/phone/{phone}")
    public Result<Customer> getCustomerByPhone(@PathVariable String phone) {
        return Result.success(customerService.getCustomerByPhone(phone));
    }
    
    @GetMapping("/idcard/{idCard}")
    public Result<Customer> getCustomerByIdCard(@PathVariable String idCard) {
        return Result.success(customerService.getCustomerByIdCard(idCard));
    }
    
    @PostMapping
    public Result<Customer> createCustomer(@RequestBody Customer customer) {
        return Result.success(customerService.createCustomer(customer));
    }
    
    @PutMapping("/{id}")
    public Result<Customer> updateCustomer(@PathVariable Long id, @RequestBody Customer customer) {
        return Result.success(customerService.updateCustomer(id, customer));
    }
    
    @DeleteMapping("/{id}")
    public Result<Void> deleteCustomer(@PathVariable Long id) {
        customerService.deleteCustomer(id);
        return Result.success(null);
    }
}

