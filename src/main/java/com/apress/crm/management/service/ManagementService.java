package com.apress.crm.management.service;

import com.apress.crm.management.model.*;
import com.apress.crm.management.repository.AddressRepository;
import com.apress.crm.management.repository.CommunicationRepository;
import com.apress.crm.management.repository.CompanyRepository;
import com.apress.crm.management.repository.CustomerRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.StreamSupport;

@Service
public class ManagementService {

    private final CustomerRepository customerRepository;
    private final AddressRepository addressRepository;
    private final CommunicationRepository communicationRepository;
    private final CompanyRepository companyRepository;

    public ManagementService(CustomerRepository customerRepository,
                             AddressRepository addressRepository,
                             CommunicationRepository communicationRepository,
                             CompanyRepository companyRepository) {
        this.customerRepository = customerRepository;
        this.addressRepository = addressRepository;
        this.communicationRepository = communicationRepository;
        this.companyRepository = companyRepository;
    }


    public CustomerDetailsDTO createCustomerWithDetails(Customer customer,
                                                        Company company,
                                                        Address address,
                                                        Communication communication) {
        return new CustomerDetailsDTO(customer, company, List.of(address), List.of(communication));
    }

    public CustomerDetailsDTO getCustomerDetails(UUID customerId) {
        final Customer customer = this.customerRepository.findById(customerId);
        if (customer == null) {
            return null;
        }
        final Company company = this.companyRepository.findById(customer.companyId());
        final List<Address> addresses = StreamSupport.stream(
                this.addressRepository.findAllByCustomerId(customerId).spliterator(),
                false
        ).toList();
        final List<Communication> communications = StreamSupport.stream(
                this.communicationRepository.findAllByCustomerId(customerId).spliterator(),
                false
        ).toList();
        return new CustomerDetailsDTO(customer, company, addresses, communications);
    }
}
