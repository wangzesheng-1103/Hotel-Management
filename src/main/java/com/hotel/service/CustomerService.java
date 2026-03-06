package com.hotel.service;

import com.hotel.entity.Customer;
import com.hotel.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomerService {
    private final CustomerRepository customerRepository;
    
    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }
    
    public Customer getCustomerById(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("客户不存在"));
    }
    
    public Customer getCustomerByPhone(String phone) {
        return customerRepository.findByPhone(phone).orElse(null);
    }
    
    public Customer getCustomerByIdCard(String idCard) {
        return customerRepository.findByIdCard(idCard).orElse(null);
    }
    
    @Transactional
    public Customer createCustomer(Customer customer) {
        return customerRepository.save(customer);
    }
    
    @Transactional
    public Customer updateCustomer(Long id, Customer customer) {
        Customer existingCustomer = getCustomerById(id);
        existingCustomer.setName(customer.getName());
        existingCustomer.setPhone(customer.getPhone());
        existingCustomer.setIdCard(customer.getIdCard());
        existingCustomer.setEmail(customer.getEmail());
        existingCustomer.setGender(customer.getGender());
        existingCustomer.setAddress(customer.getAddress());
        existingCustomer.setRemarks(customer.getRemarks());
        return customerRepository.save(existingCustomer);
    }
    
    @Transactional
    public void deleteCustomer(Long id) {
        customerRepository.deleteById(id);
    }
}

