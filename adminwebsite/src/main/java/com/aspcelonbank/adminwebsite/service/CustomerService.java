package com.aspcelonbank.adminwebsite.service;

import com.aspcelonbank.adminwebsite.entity.Customer;
import com.aspcelonbank.adminwebsite.repository.CustomerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class CustomerService {

    private final CustomerRepository repo;

    public CustomerService(CustomerRepository repo) {
        this.repo = repo;
    }

    public Customer create(Customer c) {
        if (repo.existsByNationalId(c.getNationalId())) {
            throw new IllegalArgumentException("National ID already exists");
        }
        if (repo.existsByEmail(c.getEmail())) {
            throw new IllegalArgumentException("Email already exists");
        }
        return repo.save(c);
    }

    public Customer update(Long id, Customer c) {
        Customer existing = repo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Customer not found: id=" + id));

        if (!existing.getNationalId().equals(c.getNationalId())
                && repo.existsByNationalId(c.getNationalId())) {
            throw new IllegalArgumentException("National ID already exists");
        }
        if (!existing.getEmail().equals(c.getEmail())
                && repo.existsByEmail(c.getEmail())) {
            throw new IllegalArgumentException("Email already exists");
        }

        existing.setFullName(c.getFullName());
        existing.setDateOfBirth(c.getDateOfBirth());
        existing.setGender(c.getGender());
        existing.setNationalId(c.getNationalId());
        existing.setContactNumber(c.getContactNumber());
        existing.setEmail(c.getEmail());
        existing.setAddress(c.getAddress());
        existing.setCustomerImageDataUrl(c.getCustomerImageDataUrl());

        return repo.save(existing);
    }

    public void delete(Long id) {
        if (!repo.existsById(id)) {
            throw new IllegalArgumentException("Customer not found: id=" + id);
        }
        repo.deleteById(id);
    }

    @Transactional(readOnly = true)
    public Optional<Customer> getById(Long id) {
        return repo.findById(id);
    }

    @Transactional(readOnly = true)
    public List<Customer> getAll() {
        return repo.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<Customer> getByNationalId(String nationalId) {
        return repo.findByNationalId(nationalId);
    }
}
